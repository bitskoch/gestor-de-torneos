package com.torneos.equipo;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class EquipoService {

    private static final String SELECT_EQUIPOS = "SELECT id, nombre, ciudad, torneo_id FROM equipo";
    private static final RowMapper<Equipo> EQUIPO_MAPPER = (rs, i) ->
            new Equipo(rs.getInt("id"), rs.getString("nombre"), rs.getString("ciudad"), rs.getInt("torneo_id"));

    private static final int NOMBRE_MIN = 3;
    private static final int NOMBRE_MAX = 30;
    private static final int CIUDAD_MAX = 40;
    private static final int DORSAL_MIN = 1;
    private static final int DORSAL_MAX = 99;
    private static final int PLANTEL_MAX = 25;
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[\\p{L}\\p{M}0-9 ]+");

    private final JdbcTemplate jdbc;
    private final InscripcionPolicy inscripcionPolicy;

    public EquipoService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.inscripcionPolicy = new InscripcionPolicy(jdbc);
    }

    public List<Equipo> listar() {
        return jdbc.query(SELECT_EQUIPOS + " ORDER BY id", EQUIPO_MAPPER);
    }

    public List<Equipo> buscarPorNombre(String q) {
        return jdbc.query(SELECT_EQUIPOS + " WHERE LOWER(nombre) LIKE LOWER(?)", EQUIPO_MAPPER, "%" + q + "%");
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

    public void validarDatos(String nombre, String ciudad) {
        validarNombre(nombre);
        validarCiudad(ciudad);
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo es obligatorio");
        }
        if (nombre.length() < NOMBRE_MIN) {
            throw new IllegalArgumentException("El nombre debe tener al menos " + NOMBRE_MIN + " caracteres");
        }
        if (nombre.length() > NOMBRE_MAX) {
            throw new IllegalArgumentException("El nombre no puede superar " + NOMBRE_MAX + " caracteres");
        }
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new IllegalArgumentException("El nombre solo admite letras, numeros y espacios");
        }
    }

    private void validarCiudad(String ciudad) {
        if (ciudad == null || ciudad.trim().isEmpty()) {
            throw new IllegalArgumentException("La escuela es obligatoria");
        }
        if (ciudad.length() > CIUDAD_MAX) {
            throw new IllegalArgumentException("La escuela no puede superar " + CIUDAD_MAX + " caracteres");
        }
    }

    @Transactional
    public void registrar(String nombre, String ciudad, int torneoId) {
        validarDatos(nombre, ciudad);
        inscripcionPolicy.verificarPuedeInscribir(nombre, torneoId);
        jdbc.update("INSERT INTO equipo (nombre, ciudad, torneo_id) VALUES (?, ?, ?)", nombre, ciudad, torneoId);
    }

    public void agregarJugador(String nombre, int dorsal, int equipoId) {
        if (equipoId < 1) {
            throw new IllegalArgumentException("El ID del equipo debe ser mayor que cero");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio");
        }
        if (dorsal < DORSAL_MIN || dorsal > DORSAL_MAX) {
            throw new IllegalArgumentException("El número de camiseta debe estar entre " + DORSAL_MIN + " y " + DORSAL_MAX);
        }
        Integer usado = jdbc.queryForObject(
                "SELECT COUNT(*) FROM jugador WHERE equipo_id = ? AND dorsal = ?", Integer.class, equipoId, dorsal);
        if (usado > 0) {
            throw new IllegalArgumentException("El número de camiseta ya está en uso en el equipo");
        }
        Integer plantel = jdbc.queryForObject("SELECT COUNT(*) FROM jugador WHERE equipo_id = ?", Integer.class, equipoId);
        if (plantel >= PLANTEL_MAX) {
            throw new IllegalStateException("El plantel ya tiene " + PLANTEL_MAX + " jugadores");
        }
        jdbc.update("INSERT INTO jugador (nombre, dorsal, equipo_id) VALUES (?, ?, ?)", nombre, dorsal, equipoId);
    }
}
