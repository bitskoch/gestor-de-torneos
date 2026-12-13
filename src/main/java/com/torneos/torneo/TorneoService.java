package com.torneos.torneo;

import com.torneos.torneo.modelo.Torneo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class TorneoService implements TorneoApi {

    private static final Logger LOG = LoggerFactory.getLogger(TorneoService.class);
    private static final Set<String> TIPOS_VALIDOS = Set.of("LIGA", "ELIMINATORIA", "GRUPOS");

    private final TorneoRepository repositorio;
    private final InscritosPorTorneo inscritos;

    public TorneoService(TorneoRepository repositorio, InscritosPorTorneo inscritos) {
        this.repositorio = repositorio;
        this.inscritos = inscritos;
    }

    public List<Torneo> listar() {
        return repositorio.listar();
    }

    public Torneo buscar(int id) {
        return repositorio.buscar(id);
    }

    // ---------- Interfaz publica del modulo (TorneoApi) ----------

    @Override
    public List<TorneoResumen> consultarTorneos() {
        return listar().stream().map(TorneoService::aResumen).toList();
    }

    @Override
    public TorneoResumen bloquearTorneo(int torneoId) {
        return aResumen(repositorio.bloquear(torneoId));
    }

    @Override
    public void marcarFinalizado(int torneoId) {
        repositorio.actualizarEstado(torneoId, "FINALIZADO");
    }

    private static TorneoResumen aResumen(Torneo t) {
        return new TorneoResumen(t.getId(), t.getNombre(), t.getTipo(), t.getEstado(), t.getMaxEquipos());
    }

    // ---------- Casos de uso del modulo ----------

    /** Crea un torneo en etapa de inscripcion y devuelve su identificador. */
    public int crear(String nombre, String tipo, int maxEquipos) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (tipo == null || !TIPOS_VALIDOS.contains(tipo)) {
            throw new IllegalArgumentException("Tipo de torneo invalido");
        }
        if (maxEquipos < 2 || maxEquipos > Torneo.MAX_EQUIPOS) {
            throw new IllegalArgumentException("El cupo debe ser de 2 a " + Torneo.MAX_EQUIPOS + " equipos");
        }
        int id = repositorio.insertar(nombre, tipo, maxEquipos);
        LOG.info("Torneo creado: {}", nombre);
        return id;
    }

    public void cambiarEstado(int id, String nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        Torneo t = buscar(id);
        if (t.getEstado().equals("INSCRIPCION")) {
            if (nuevoEstado.equals("EN_CURSO")) {
                repositorio.actualizarEstado(id, nuevoEstado);
            } else {
                throw new IllegalStateException("Desde INSCRIPCION solo se puede pasar a EN_CURSO");
            }
        } else {
            if (t.getEstado().equals("EN_CURSO")) {
                if (nuevoEstado.equals("FINALIZADO")) {
                    if ("LIGA".equals(t.getTipo())) {
                        throw new IllegalStateException("La liguilla finaliza al registrar el resultado de la final");
                    }
                    repositorio.actualizarEstado(id, nuevoEstado);
                } else {
                    throw new IllegalStateException("Desde EN_CURSO solo se puede pasar a FINALIZADO");
                }
            } else {
                throw new IllegalStateException("El torneo ya finalizo");
            }
        }
    }

    // SMELL (OCP): cada formato nuevo obliga a modificar este metodo
    public int calcularNumeroPartidos(String tipo, int equipos) {
        if (tipo.equals("LIGA")) {
            return equipos * (equipos - 1) / 2;
        } else if (tipo.equals("ELIMINATORIA")) {
            return equipos - 1;
        } else if (tipo.equals("GRUPOS")) {
            int grupos = equipos / 4;
            return grupos * 6 + (grupos > 1 ? grupos * 2 - 1 : 0);
        } else {
            throw new IllegalArgumentException("Tipo de torneo invalido");
        }
    }

    // SMELL (SRP): el servicio tambien arma reportes de texto
    public String generarResumen(int id) {
        Torneo t = buscar(id);
        int inscritosActuales = inscritos.contar(id);
        String etiquetaPartidos = "LIGA".equals(t.getTipo()) ? "Partidos de liguilla: " : "Partidos esperados: ";
        return new StringBuilder()
                .append("Torneo: ").append(t.getNombre()).append(" | ")
                .append("Tipo: ").append(t.getTipo()).append(" | ")
                .append("Estado: ").append(t.getEstado()).append(" | ")
                .append("Equipos inscritos: ").append(inscritosActuales).append("/").append(t.getMaxEquipos()).append(" | ")
                .append(etiquetaPartidos).append(calcularNumeroPartidos(t.getTipo(), inscritosActuales))
                .toString();
    }
}
