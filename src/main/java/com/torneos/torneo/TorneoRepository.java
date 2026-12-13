package com.torneos.torneo;

import com.torneos.torneo.modelo.Torneo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * Capa de persistencia del modulo Torneo: todo el SQL de la tabla torneo vive aqui.
 */
@Repository
public class TorneoRepository {

    private static final String SELECT_TORNEOS = "SELECT id, nombre, tipo, estado, max_equipos FROM torneo";
    private static final RowMapper<Torneo> TORNEO_MAPPER = (rs, i) ->
            new Torneo(rs.getInt("id"), rs.getString("nombre"), rs.getString("tipo"),
                    rs.getString("estado"), rs.getInt("max_equipos"));

    private final JdbcTemplate jdbc;

    public TorneoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Torneo> listar() {
        return jdbc.query(SELECT_TORNEOS + " ORDER BY id", TORNEO_MAPPER);
    }

    public Torneo buscar(int id) {
        return jdbc.queryForObject(SELECT_TORNEOS + " WHERE id = ?", TORNEO_MAPPER, id);
    }

    /** Lee el torneo y lo bloquea hasta el fin de la transaccion en curso. */
    public Torneo bloquear(int id) {
        return jdbc.queryForObject(SELECT_TORNEOS + " WHERE id = ? FOR UPDATE", TORNEO_MAPPER, id);
    }

    /** Inserta un torneo en etapa de inscripcion y devuelve su id. */
    public int insertar(String nombre, String tipo, int maxEquipos) {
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
        return claves.getKey().intValue();
    }

    public void actualizarEstado(int id, String estado) {
        jdbc.update("UPDATE torneo SET estado = ? WHERE id = ?", estado, id);
    }
}
