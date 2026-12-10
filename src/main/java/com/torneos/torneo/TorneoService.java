package com.torneos.torneo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TorneoService {

    private final JdbcTemplate jdbc;

    public TorneoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Torneo> listar() {
        return jdbc.query("SELECT id, nombre, tipo, estado, max_equipos FROM torneo ORDER BY id",
                (rs, i) -> new Torneo(rs.getInt("id"), rs.getString("nombre"), rs.getString("tipo"),
                        rs.getString("estado"), rs.getInt("max_equipos")));
    }

    public Torneo buscar(int id) {
        return jdbc.queryForObject("SELECT id, nombre, tipo, estado, max_equipos FROM torneo WHERE id = ?",
                (rs, i) -> new Torneo(rs.getInt("id"), rs.getString("nombre"), rs.getString("tipo"),
                        rs.getString("estado"), rs.getInt("max_equipos")), id);
    }

    public void crear(String nombre, String tipo, int maxEquipos) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        if (!tipo.equals("LIGA") && !tipo.equals("ELIMINATORIA") && !tipo.equals("GRUPOS")) {
            throw new IllegalArgumentException("Tipo de torneo invalido");
        }
        if (maxEquipos < 2 || maxEquipos > Torneo.MAX_EQUIPOS) {
            throw new IllegalArgumentException("El cupo debe ser de 2 a " + Torneo.MAX_EQUIPOS + " equipos");
        }
        jdbc.update("INSERT INTO torneo (nombre, tipo, estado, max_equipos) VALUES (?, ?, 'INSCRIPCION', ?)",
                nombre, tipo, maxEquipos);
        System.out.println("Torneo creado: " + nombre);
    }

    public void cambiarEstado(int id, String nuevoEstado) {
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
        Integer inscritos = jdbc.queryForObject("SELECT COUNT(*) FROM equipo WHERE torneo_id = ?", Integer.class, id);
        String r = "";
        r = r + "Torneo: " + t.getNombre() + " | ";
        r = r + "Tipo: " + t.getTipo() + " | ";
        r = r + "Estado: " + t.getEstado() + " | ";
        r = r + "Equipos inscritos: " + inscritos + "/" + t.getMaxEquipos() + " | ";
        String etiquetaPartidos = "LIGA".equals(t.getTipo()) ? "Partidos de liguilla: " : "Partidos esperados: ";
        r = r + etiquetaPartidos + calcularNumeroPartidos(t.getTipo(), inscritos);
        return r;
    }
}
