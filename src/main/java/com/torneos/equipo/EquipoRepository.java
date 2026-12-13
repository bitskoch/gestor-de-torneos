package com.torneos.equipo;

import com.torneos.equipo.modelo.Equipo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Capa de persistencia del modulo Equipo: todo el SQL de las tablas equipo y jugador vive aqui.
 */
@Repository
public class EquipoRepository {

    private static final String SELECT_EQUIPOS = "SELECT id, nombre, ciudad, torneo_id FROM equipo";
    private static final RowMapper<Equipo> EQUIPO_MAPPER = (rs, i) ->
            new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), rs.getInt("torneo_id"));

    private final JdbcTemplate jdbc;

    public EquipoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Equipo> listar() {
        return jdbc.query(SELECT_EQUIPOS + " ORDER BY id", EQUIPO_MAPPER);
    }

    public List<Equipo> buscarPorNombre(String fragmento) {
        return jdbc.query(SELECT_EQUIPOS + " WHERE LOWER(nombre) LIKE LOWER(?)", EQUIPO_MAPPER, "%" + fragmento + "%");
    }

    public Optional<Equipo> buscarPorId(int id) {
        return jdbc.query(SELECT_EQUIPOS + " WHERE id = ?", EQUIPO_MAPPER, id).stream().findFirst();
    }

    public Map<Integer, List<Jugador>> jugadoresPorEquipo(List<Equipo> equipos) {
        if (equipos.isEmpty()) {
            return Map.of();
        }
        return JdbcClient.create(jdbc)
                .sql("SELECT equipo_id, nombre, dorsal FROM jugador WHERE equipo_id IN (:ids) "
                        + "ORDER BY equipo_id, dorsal, id")
                .param("ids", equipos.stream().map(Equipo::getId).toList())
                .query((rs, i) -> new Jugador(rs.getInt("equipo_id"), rs.getString("nombre"), rs.getInt("dorsal")))
                .list().stream()
                .collect(Collectors.groupingBy(Jugador::equipoId));
    }

    public Map<Integer, String> nombresPorTorneo(int torneoId) {
        Map<Integer, String> nombres = new LinkedHashMap<>();
        jdbc.query("SELECT id, nombre FROM equipo WHERE torneo_id = ?",
                rs -> { nombres.put(rs.getInt("id"), rs.getString("nombre")); }, torneoId);
        return nombres;
    }

    public int contarPorTorneo(int torneoId) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM equipo WHERE torneo_id = ?", Integer.class, torneoId);
        return total == null ? 0 : total;
    }

    public boolean existeNombre(int torneoId, String nombre) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM equipo WHERE torneo_id = ? AND LOWER(nombre) = LOWER(?)",
                Integer.class, torneoId, nombre);
        return total != null && total > 0;
    }

    /** Inserta el equipo y devuelve su id generado. */
    public int insertar(String nombre, String ciudad, int torneoId) {
        KeyHolder claves = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, nombre);
            ps.setString(2, ciudad);
            ps.setInt(3, torneoId);
            return ps;
        }, claves);
        return claves.getKey().intValue();
    }

    public boolean dorsalEnUso(int equipoId, int dorsal) {
        Integer usado = jdbc.queryForObject(
                "SELECT COUNT(*) FROM jugador WHERE equipo_id = ? AND dorsal = ?", Integer.class, equipoId, dorsal);
        return usado != null && usado > 0;
    }

    public int contarJugadores(int equipoId) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM jugador WHERE equipo_id = ?", Integer.class, equipoId);
        return total == null ? 0 : total;
    }

    public void insertarJugador(String nombre, int dorsal, int equipoId) {
        jdbc.update("INSERT INTO jugador (nombre, dorsal, equipo_id) VALUES (?, ?, ?)", nombre, dorsal, equipoId);
    }
}
