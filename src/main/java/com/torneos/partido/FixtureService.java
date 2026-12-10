package com.torneos.partido;

import com.torneos.equipo.EquipoService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class FixtureService {

    private final JdbcTemplate jdbc;
    private final EquipoService equipos;

    public FixtureService(JdbcTemplate jdbc, EquipoService equipos) {
        this.jdbc = jdbc;
        this.equipos = equipos;
    }

    public List<Partido> listarPartidos(int torneoId) {
        return jdbc.query(
                "SELECT p.id, p.torneo_id, p.local_id, p.visitante_id, p.goles_local, p.goles_visitante, p.jornada, p.fase, "
                        + "l.nombre AS local_nombre, v.nombre AS visitante_nombre "
                        + "FROM partido p JOIN equipo l ON p.local_id = l.id JOIN equipo v ON p.visitante_id = v.id "
                        + "WHERE p.torneo_id = ? ORDER BY p.jornada, p.id",
                (rs, i) -> {
                    Partido p = new Partido(rs.getInt("id"), rs.getInt("torneo_id"), rs.getInt("local_id"),
                            rs.getInt("visitante_id"), rs.getObject("goles_local", Integer.class),
                            rs.getObject("goles_visitante", Integer.class), rs.getInt("jornada"),
                            FasePartido.valueOf(rs.getString("fase")));
                    p.setLocalNombre(rs.getString("local_nombre"));
                    p.setVisitanteNombre(rs.getString("visitante_nombre"));
                    return p;
                }, torneoId);
    }

    @Transactional
    public int generarFixture(int torneoId) {
        FormatoTorneo torneo = bloquearTorneo(torneoId);
        if (!"EN_CURSO".equals(torneo.estado())) {
            throw new IllegalStateException("El torneo debe estar EN_CURSO para generar el fixture");
        }
        Integer existentes = jdbc.queryForObject(
                "SELECT COUNT(*) FROM partido WHERE torneo_id = ?", Integer.class, torneoId);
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

    private record FormatoTorneo(String tipo, String estado) {}

    private FormatoTorneo bloquearTorneo(int torneoId) {
        return jdbc.queryForObject("SELECT tipo, estado FROM torneo WHERE id = ? FOR UPDATE",
                (rs, i) -> new FormatoTorneo(rs.getString("tipo"), rs.getString("estado")), torneoId);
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
        jdbc.update("INSERT INTO partido (torneo_id, local_id, visitante_id, jornada, fase) VALUES (?, ?, ?, ?, ?)",
                torneoId, localId, visitanteId, jornada, fase.name());
    }

    @Transactional
    public void registrarResultado(int torneoId, int partidoId, int golesLocal, int golesVisitante) {
        if (golesLocal < 0 || golesVisitante < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos");
        }
        if (golesLocal > 30 || golesVisitante > 30) {
            throw new IllegalArgumentException("Resultado poco realista (maximo 30 goles)");
        }
        FormatoTorneo torneo = bloquearTorneo(torneoId);
        if (!"EN_CURSO".equals(torneo.estado())) {
            throw new IllegalStateException("El torneo debe estar en curso para guardar resultados");
        }
        List<Partido> partidos = listarPartidos(torneoId);
        Partido partido = partidos.stream().filter(encuentro -> encuentro.getId() == partidoId)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("El partido no pertenece a este torneo"));
        FasePartido fase = partido.getFase();
        if (partidos.get(partidos.size() - 1).getFase() != fase) {
            throw new IllegalStateException("La fase ya se cerró al generar los siguientes cruces");
        }
        if ((fase == FasePartido.SEMIFINAL || fase == FasePartido.FINAL) && golesLocal == golesVisitante) {
            throw new IllegalArgumentException("El marcador de esta fase debe incluir un ganador");
        }
        jdbc.update(
                "UPDATE partido SET goles_local = ?, goles_visitante = ? WHERE id = ? AND torneo_id = ?",
                golesLocal, golesVisitante, partidoId, torneoId);
        if ("LIGA".equals(torneo.tipo())) {
            avanzarLiguilla(torneoId, fase);
        }
    }

    private void avanzarLiguilla(int torneoId, FasePartido fase) {
        List<Partido> actuales = listarPartidos(torneoId).stream()
                .filter(partido -> partido.getFase() == fase)
                .toList();
        if (actuales.stream().anyMatch(partido -> !partido.isJugado())) {
            return;
        }
        if (fase == FasePartido.FINAL) {
            jdbc.update("UPDATE torneo SET estado = 'FINALIZADO' WHERE id = ?", torneoId);
            return;
        }
        List<FasesLiguilla.Cruce> cruces = fase == FasePartido.LIGUILLA
                ? FasesLiguilla.clasificar(actuales, equipos.nombresPorTorneo(torneoId))
                : List.of(FasesLiguilla.finalDe(actuales));
        int jornada = actuales.get(actuales.size() - 1).getJornada() + 1;
        cruces.forEach(cruce -> insertarPartido(torneoId, cruce.local(), cruce.visitante(), jornada, cruce.fase()));
    }
}
