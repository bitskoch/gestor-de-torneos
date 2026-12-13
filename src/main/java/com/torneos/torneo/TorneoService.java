package com.torneos.torneo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Set;

@Service
public class TorneoService implements TorneoApi {

    private static final Logger LOG = LoggerFactory.getLogger(TorneoService.class);
    private static final String SELECT_TORNEOS = "SELECT id, nombre, tipo, estado, max_equipos FROM torneo";
    private static final Set<String> TIPOS_VALIDOS = Set.of("LIGA", "ELIMINATORIA", "GRUPOS");
    private static final RowMapper<Torneo> TORNEO_MAPPER = (rs, i) ->
            new Torneo(rs.getInt("id"), rs.getString("nombre"), rs.getString("tipo"),
                    rs.getString("estado"), rs.getInt("max_equipos"));

    private final JdbcTemplate jdbc;
    private final InscritosPorTorneo inscritos;

    public TorneoService(JdbcTemplate jdbc, InscritosPorTorneo inscritos) {
        this.jdbc = jdbc;
        this.inscritos = inscritos;
    }

    public List<Torneo> listar() {
        return jdbc.query(SELECT_TORNEOS + " ORDER BY id", TORNEO_MAPPER);
    }

    public Torneo buscar(int id) {
        return jdbc.queryForObject(SELECT_TORNEOS + " WHERE id = ?", TORNEO_MAPPER, id);
    }

    // ---------- Interfaz publica del modulo (TorneoApi) ----------

    @Override
    public List<TorneoResumen> consultarTorneos() {
        return listar().stream().map(TorneoService::aResumen).toList();
    }

    @Override
    public TorneoResumen bloquearTorneo(int torneoId) {
        return aResumen(jdbc.queryForObject(SELECT_TORNEOS + " WHERE id = ? FOR UPDATE", TORNEO_MAPPER, torneoId));
    }

    @Override
    public void marcarFinalizado(int torneoId) {
        jdbc.update("UPDATE torneo SET estado = 'FINALIZADO' WHERE id = ?", torneoId);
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
        KeyHolder claves = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO torneo (nombre, tipo, estado, max_equipos) VALUES (?, ?, 'INSCRIPCION', ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setString(2, tipo);
            ps.setInt(3, maxEquipos);
            return ps;
        }, claves);
        LOG.info("Torneo creado: {}", nombre);
        return claves.getKey().intValue();
    }

    public void cambiarEstado(int id, String nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }
        Torneo t = buscar(id);
        if (t.getEstado().equals("INSCRIPCION")) {
            if (nuevoEstado.equals("EN_CURSO")) {
                jdbc.update("UPDATE torneo SET estado = ? WHERE id = ?", nuevoEstado, id);
            } else {
                throw new IllegalStateException("Desde INSCRIPCION solo se puede pasar a EN_CURSO");
            }
        } else {
            if (t.getEstado().equals("EN_CURSO")) {
                if (nuevoEstado.equals("FINALIZADO")) {
                    if ("LIGA".equals(t.getTipo())) {
                        throw new IllegalStateException("La liguilla finaliza al registrar el resultado de la final");
                    }
                    jdbc.update("UPDATE torneo SET estado = ? WHERE id = ?", nuevoEstado, id);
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
