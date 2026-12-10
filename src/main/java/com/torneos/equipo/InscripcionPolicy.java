package com.torneos.equipo;

import com.torneos.torneo.Torneo;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Reglas para inscribir un equipo en un torneo (Extract Class, SRP).
 */
public class InscripcionPolicy {

    private static final String ESTADO_INSCRIPCION = "INSCRIPCION";

    private record DatosTorneo(int maxEquipos, String estado) { }

    private final JdbcTemplate jdbc;

    public InscripcionPolicy(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void verificarPuedeInscribir(String nombre, int torneoId) {
        DatosTorneo torneo = obtenerTorneo(torneoId);
        if (!ESTADO_INSCRIPCION.equals(torneo.estado())) {
            throw new IllegalStateException("El torneo no esta en etapa de inscripcion");
        }
        if (contarInscritos(torneoId) >= Math.min(torneo.maxEquipos(), Torneo.MAX_EQUIPOS)) {
            throw new IllegalStateException("El torneo alcanzo el maximo de equipos");
        }
        if (existeNombre(torneoId, nombre)) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre en el torneo");
        }
    }

    private DatosTorneo obtenerTorneo(int torneoId) {
        return jdbc.queryForObject("SELECT max_equipos, estado FROM torneo WHERE id = ? FOR UPDATE",
                (rs, i) -> new DatosTorneo(rs.getInt("max_equipos"), rs.getString("estado")), torneoId);
    }

    private int contarInscritos(int torneoId) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM equipo WHERE torneo_id = ?", Integer.class, torneoId);
        return total == null ? 0 : total;
    }

    private boolean existeNombre(int torneoId, String nombre) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM equipo WHERE torneo_id = ? AND LOWER(nombre) = LOWER(?)",
                Integer.class, torneoId, nombre);
        return total != null && total > 0;
    }
}
