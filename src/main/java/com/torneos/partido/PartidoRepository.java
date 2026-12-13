package com.torneos.partido;

import com.torneos.partido.modelo.Partido;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Capa de persistencia del modulo Partido: todo el SQL de la tabla partido vive aqui.
 */
@Repository
public class PartidoRepository {

    private final JdbcTemplate jdbc;

    public PartidoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Partido> listarPorTorneo(int torneoId) {
        return jdbc.query(
                "SELECT id, torneo_id, local_id, visitante_id, goles_local, goles_visitante, jornada, fase "
                        + "FROM partido WHERE torneo_id = ? ORDER BY jornada, id",
                (rs, i) -> new Partido(rs.getInt("id"), rs.getInt("torneo_id"), rs.getInt("local_id"),
                        rs.getInt("visitante_id"), rs.getObject("goles_local", Integer.class),
                        rs.getObject("goles_visitante", Integer.class), rs.getInt("jornada"),
                        FasePartido.valueOf(rs.getString("fase"))),
                torneoId);
    }

    public int contarPorTorneo(int torneoId) {
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM partido WHERE torneo_id = ?", Integer.class, torneoId);
        return total == null ? 0 : total;
    }

    public void insertar(int torneoId, int localId, int visitanteId, int jornada, FasePartido fase) {
        jdbc.update("INSERT INTO partido (torneo_id, local_id, visitante_id, jornada, fase) VALUES (?, ?, ?, ?, ?)",
                torneoId, localId, visitanteId, jornada, fase.name());
    }

    public void actualizarResultado(int torneoId, int partidoId, int golesLocal, int golesVisitante) {
        jdbc.update("UPDATE partido SET goles_local = ?, goles_visitante = ? WHERE id = ? AND torneo_id = ?",
                golesLocal, golesVisitante, partidoId, torneoId);
    }
}
