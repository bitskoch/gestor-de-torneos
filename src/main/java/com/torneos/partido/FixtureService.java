package com.torneos.partido;

import com.torneos.equipo.EquipoApi;
import com.torneos.partido.modelo.Partido;
import com.torneos.torneo.TorneoApi;
import com.torneos.torneo.TorneoResumen;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class FixtureService implements PartidoApi {

    private final PartidoRepository repositorio;
    private final TorneoApi torneos;
    private final EquipoApi equipos;
    private final ClasificadorLiguilla clasificador;

    public FixtureService(PartidoRepository repositorio, TorneoApi torneos, EquipoApi equipos,
                          ClasificadorLiguilla clasificador) {
        this.repositorio = repositorio;
        this.torneos = torneos;
        this.equipos = equipos;
        this.clasificador = clasificador;
    }

    /** Interfaz publica del modulo: expone solo la vista PartidoResumen, nunca la entidad. */
    @Override
    public List<PartidoResumen> listarPartidos(int torneoId) {
        return cargarPartidos(torneoId).stream().map(PartidoResumen::de).toList();
    }

    private List<Partido> cargarPartidos(int torneoId) {
        Map<Integer, String> nombres = equipos.nombresPorTorneo(torneoId);
        List<Partido> partidos = repositorio.listarPorTorneo(torneoId);
        partidos.forEach(p -> {
            p.setLocalNombre(nombres.get(p.getLocalId()));
            p.setVisitanteNombre(nombres.get(p.getVisitanteId()));
        });
        return partidos;
    }

    @Transactional
    public int generarFixture(int torneoId) {
        TorneoResumen torneo = torneos.bloquearTorneo(torneoId);
        if (!"EN_CURSO".equals(torneo.estado())) {
            throw new IllegalStateException("El torneo debe estar EN_CURSO para generar el fixture");
        }
        int existentes = repositorio.contarPorTorneo(torneoId);
        if (existentes > 0) {
            return existentes;
        }
        List<Integer> ids = new ArrayList<>(equipos.nombresPorTorneo(torneoId).keySet());
        if (ids.size() < 2) {
            throw new IllegalStateException("Se necesitan al menos 2 equipos");
        }
        Collections.shuffle(ids);
        if (torneo.tipo().equals("LIGA")) {
            return generarLiga(torneoId, ids);
        }
        if (torneo.tipo().equals("ELIMINATORIA")) {
            return generarEliminatoria(torneoId, ids);
        }
        throw new UnsupportedOperationException("Formato no soportado: " + torneo.tipo());
    }

    private int generarLiga(int torneoId, List<Integer> ids) {
        if (ids.size() % 2 != 0) {
            ids.add(null);
        }
        int total = 0;
        int ultimo = ids.size() - 1;
        for (int jornada = 1; jornada <= ultimo; jornada++) {
            for (int i = 0; i < ids.size() / 2; i++) {
                Integer local = ids.get(i);
                Integer visitante = ids.get(ultimo - i);
                if (local == null || visitante == null) {
                    continue;
                }
                if ((jornada + i) % 2 == 0) {
                    insertarPartido(torneoId, visitante, local, jornada, FasePartido.LIGUILLA);
                } else {
                    insertarPartido(torneoId, local, visitante, jornada, FasePartido.LIGUILLA);
                }
                total++;
            }
            ids.add(1, ids.remove(ultimo));
        }
        return total;
    }

    private int generarEliminatoria(int torneoId, List<Integer> ids) {
        if (ids.size() % 2 != 0) {
            throw new IllegalStateException("La eliminatoria requiere cantidad par de equipos");
        }
        int total = 0;
        for (int i = 0; i < ids.size(); i += 2) {
            insertarPartido(torneoId, ids.get(i), ids.get(i + 1), 1, FasePartido.ELIMINATORIA);
            total++;
        }
        return total;
    }

    private void insertarPartido(int torneoId, int localId, int visitanteId, int jornada, FasePartido fase) {
        repositorio.insertar(torneoId, localId, visitanteId, jornada, fase);
    }

    @Transactional
    public void registrarResultado(int torneoId, int partidoId, int golesLocal, int golesVisitante) {
        if (golesLocal < 0 || golesVisitante < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos");
        }
        if (golesLocal > 30 || golesVisitante > 30) {
            throw new IllegalArgumentException("Resultado poco realista (maximo 30 goles)");
        }
        TorneoResumen torneo = torneos.bloquearTorneo(torneoId);
        if (!"EN_CURSO".equals(torneo.estado())) {
            throw new IllegalStateException("El torneo debe estar en curso para guardar resultados");
        }
        List<Partido> partidos = cargarPartidos(torneoId);
        Partido partido = partidos.stream().filter(encuentro -> encuentro.getId() == partidoId)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("El partido no pertenece a este torneo"));
        FasePartido fase = partido.getFase();
        if (partidos.get(partidos.size() - 1).getFase() != fase) {
            throw new IllegalStateException("La fase ya se cerro al generar los siguientes cruces");
        }
        if ((fase == FasePartido.SEMIFINAL || fase == FasePartido.FINAL) && golesLocal == golesVisitante) {
            throw new IllegalArgumentException("El marcador de esta fase debe incluir un ganador");
        }
        repositorio.actualizarResultado(torneoId, partidoId, golesLocal, golesVisitante);
        if ("LIGA".equals(torneo.tipo())) {
            avanzarLiguilla(torneoId, fase);
        }
    }

    private void avanzarLiguilla(int torneoId, FasePartido fase) {
        List<Partido> actuales = cargarPartidos(torneoId).stream()
                .filter(partido -> partido.getFase() == fase)
                .toList();
        if (actuales.stream().anyMatch(partido -> !partido.isJugado())) {
            return;
        }
        if (fase == FasePartido.FINAL) {
            torneos.marcarFinalizado(torneoId);
            return;
        }
        List<FasesLiguilla.Cruce> cruces = fase == FasePartido.LIGUILLA
                ? FasesLiguilla.clasificar(actuales, equipos.nombresPorTorneo(torneoId), clasificador)
                : List.of(FasesLiguilla.finalDe(actuales));
        int jornada = actuales.get(actuales.size() - 1).getJornada() + 1;
        cruces.forEach(cruce -> insertarPartido(torneoId, cruce.local(), cruce.visitante(), jornada, cruce.fase()));
    }
}
