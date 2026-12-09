package com.torneos.partido;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FixtureService {

    private final JdbcTemplate jdbc;

    public FixtureService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Partido> listarPartidos(int torneoId) {
        return jdbc.query(
                "SELECT p.id, p.torneo_id, p.local_id, p.visitante_id, p.goles_local, p.goles_visitante, p.jornada, "
                        + "l.nombre AS local_nombre, v.nombre AS visitante_nombre "
                        + "FROM partido p JOIN equipo l ON p.local_id = l.id JOIN equipo v ON p.visitante_id = v.id "
                        + "WHERE p.torneo_id = ? ORDER BY p.jornada, p.id",
                (rs, i) -> {
                    Partido p = new Partido(rs.getInt("id"), rs.getInt("torneo_id"), rs.getInt("local_id"),
                            rs.getInt("visitante_id"), rs.getObject("goles_local", Integer.class),
                            rs.getObject("goles_visitante", Integer.class), rs.getInt("jornada"));
                    p.setLocalNombre(rs.getString("local_nombre"));
                    p.setVisitanteNombre(rs.getString("visitante_nombre"));
                    return p;
                }, torneoId);
    }

    public int generarFixture(int torneoId) {
        String tipo = jdbc.queryForObject("SELECT tipo FROM torneo WHERE id = ?", String.class, torneoId);
        String estado = jdbc.queryForObject("SELECT estado FROM torneo WHERE id = ?", String.class, torneoId);
        if (!estado.equals("EN_CURSO")) {
            throw new IllegalStateException("El torneo debe estar EN_CURSO para generar el fixture");
        }
        List<Integer> ids = jdbc.queryForList("SELECT id FROM equipo WHERE torneo_id = ? ORDER BY id", Integer.class, torneoId);
        if (ids.size() < 2) {
            throw new IllegalStateException("Se necesitan al menos 2 equipos");
        }
        jdbc.update("DELETE FROM partido WHERE torneo_id = ?", torneoId);
        if (tipo.equals("LIGA")) {
            return generarLiga(torneoId, ids);
        }
        if (tipo.equals("ELIMINATORIA")) {
            return generarEliminatoria(torneoId, ids);
        }
        throw new UnsupportedOperationException("Formato no soportado: " + tipo);
    }

    private int generarLiga(int torneoId, List<Integer> ids) {
        int total = 0;
        int jornada = 1;
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                insertarPartido(torneoId, ids.get(i), ids.get(j), jornada);
                total++;
                if (total % 2 == 0) {
                    jornada++;
                }
                System.out.println("Partido creado " + ids.get(i) + " vs " + ids.get(j));
            }
        }
        return total;
    }

    private int generarEliminatoria(int torneoId, List<Integer> ids) {
        if (ids.size() % 2 != 0) {
            throw new IllegalStateException("La eliminatoria requiere cantidad par de equipos");
        }
        int total = 0;
        for (int i = 0; i < ids.size(); i += 2) {
            insertarPartido(torneoId, ids.get(i), ids.get(i + 1), 1);
            total++;
            System.out.println("Partido creado " + ids.get(i) + " vs " + ids.get(i + 1));
        }
        return total;
    }

    private void insertarPartido(int torneoId, int localId, int visitanteId, int jornada) {
        jdbc.update("INSERT INTO partido (torneo_id, local_id, visitante_id, jornada) VALUES (?, ?, ?, ?)",
                torneoId, localId, visitanteId, jornada);
    }

    public void registrarResultado(int partidoId, int golesLocal, int golesVisitante) {
        if (golesLocal < 0 || golesVisitante < 0) {
            throw new IllegalArgumentException("Los goles no pueden ser negativos");
        }
        if (golesLocal > 30 || golesVisitante > 30) {
            throw new IllegalArgumentException("Resultado poco realista (maximo 30 goles)");
        }
        jdbc.update("UPDATE partido SET goles_local = ?, goles_visitante = ? WHERE id = ?",
                golesLocal, golesVisitante, partidoId);
    }
}
