package com.torneos.equipo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipoService {

    private final JdbcTemplate jdbc;

    public EquipoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Equipo> listar() {
        return jdbc.query("SELECT id, nombre, ciudad, torneo_id FROM equipo ORDER BY id",
                (rs, i) -> new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), rs.getInt("torneo_id")));
    }

    // VULNERABILIDAD (CWE-89): consulta concatenada -> SQL Injection
    public List<Equipo> buscarPorNombre(String q) {
        String sql = "SELECT id, nombre, ciudad, torneo_id FROM equipo WHERE nombre LIKE '%" + q + "%'";
        return jdbc.query(sql,
                (rs, i) -> new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), rs.getInt("torneo_id")));
    }

    public void validarDatos(String nombre, String ciudad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo es obligatorio");
        }
        if (nombre.length() < 3) {
            throw new IllegalArgumentException("El nombre debe tener al menos 3 caracteres");
        }
        if (nombre.length() > 30) {
            throw new IllegalArgumentException("El nombre no puede superar 30 caracteres");
        }
        if (!nombre.matches("[A-Za-z0-9 ]+")) {
            throw new IllegalArgumentException("El nombre solo admite letras, numeros y espacios");
        }
        if (ciudad == null || ciudad.trim().isEmpty()) {
            throw new IllegalArgumentException("La ciudad es obligatoria");
        }
        if (ciudad.length() > 40) {
            throw new IllegalArgumentException("La ciudad no puede superar 40 caracteres");
        }
    }

    public void registrar(String nombre, String ciudad, int torneoId) {
        validarDatos(nombre, ciudad);
        Integer max = jdbc.queryForObject("SELECT max_equipos FROM torneo WHERE id = ?", Integer.class, torneoId);
        String estado = jdbc.queryForObject("SELECT estado FROM torneo WHERE id = ?", String.class, torneoId);
        if (!estado.equals("INSCRIPCION")) {
            throw new IllegalStateException("El torneo no esta en etapa de inscripcion");
        }
        Integer inscritos = jdbc.queryForObject("SELECT COUNT(*) FROM equipo WHERE torneo_id = ?", Integer.class, torneoId);
        if (inscritos >= max) {
            throw new IllegalStateException("El torneo alcanzo el maximo de equipos");
        }
        Integer repetido = jdbc.queryForObject(
                "SELECT COUNT(*) FROM equipo WHERE torneo_id = ? AND LOWER(nombre) = LOWER(?)", Integer.class, torneoId, nombre);
        if (repetido > 0) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre en el torneo");
        }
        jdbc.update("INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES (?, ?, ?)", nombre, ciudad, torneoId);
    }

    public void agregarJugador(String nombre, int dorsal, int equipoId) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio");
        }
        if (dorsal < 1 || dorsal > 99) {
            throw new IllegalArgumentException("El dorsal debe estar entre 1 y 99");
        }
        Integer usado = jdbc.queryForObject(
                "SELECT COUNT(*) FROM jugador WHERE equipo_id = ? AND dorsal = ?", Integer.class, equipoId, dorsal);
        if (usado > 0) {
            throw new IllegalArgumentException("El dorsal ya esta usado en el equipo");
        }
        Integer plantel = jdbc.queryForObject("SELECT COUNT(*) FROM jugador WHERE equipo_id = ?", Integer.class, equipoId);
        if (plantel >= 25) {
            throw new IllegalStateException("El plantel ya tiene 25 jugadores");
        }
        jdbc.update("INSERT INTO jugador (nombre, dorsal, equipo_id) VALUES (?, ?, ?)", nombre, dorsal, equipoId);
    }
}
