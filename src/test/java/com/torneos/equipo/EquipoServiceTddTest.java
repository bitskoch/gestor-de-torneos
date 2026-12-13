package com.torneos.equipo;

import com.torneos.equipo.modelo.Equipo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class EquipoServiceTddTest {

    @Autowired
    private EquipoService service;

    @Autowired
    private JdbcTemplate jdbc;

    // ---------- Utilidades de preparacion (Arrange) ----------

    private int crearTorneo(String estado, int maxEquipos) {
        jdbc.update("INSERT INTO torneo (nombre, tipo, estado, max_equipos) VALUES (?, 'LIGA', ?, ?)",
                "Torneo TDD", estado, maxEquipos);
        return jdbc.queryForObject("SELECT MAX(id) FROM torneo", Integer.class);
    }

    private int idEquipo(int torneoId, String nombre) {
        return jdbc.queryForObject("SELECT id FROM equipo WHERE torneo_id = ? AND nombre = ?",
                Integer.class, torneoId, nombre);
    }

    private int crearEquipoEnTorneoAbierto(String nombre) {
        int torneoId = crearTorneo("INSCRIPCION", 10);
        service.registrar(nombre, "Lima", torneoId);
        return idEquipo(torneoId, nombre);
    }

    // ---------- D1: SQL Injection (DEBE FALLAR antes del refactor) ----------

    @Test
    @DisplayName("D1: buscarPorNombre no debe ser vulnerable a SQL Injection")
    void buscarPorNombreNoEsVulnerableASqlInjection() {
        // Arrange
        int torneoId = crearTorneo("INSCRIPCION", 10);
        service.registrar("Alianza TDD", "Lima", torneoId);
        String payload = "' OR '1'='1";

        // Act
        List<Equipo> resultado = service.buscarPorNombre(payload);

        // Assert
        assertTrue(resultado.isEmpty(), "El payload no debe devolver equipos");
    }

    @Test
    @DisplayName("buscarPorNombre encuentra por coincidencia parcial")
    void buscarPorNombreEncuentraCoincidenciaParcial() {
        // Arrange
        int torneoId = crearTorneo("INSCRIPCION", 10);
        service.registrar("Cristal TDD", "Lima", torneoId);

        // Act
        List<Equipo> resultado = service.buscarPorNombre("Cristal TDD");

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Cristal TDD", resultado.get(0).getNombre());
    }

    // ---------- D7: tildes (DEBE FALLAR antes del refactor) ----------

    @Test
    @DisplayName("D7: nombre con tildes y enie es valido")
    void nombreConTildesEsValido() {
        // Arrange
        String nombre = "Peñarol";

        // Act + Assert
        assertDoesNotThrow(() -> service.validarDatos(nombre, "Montevideo"));
    }

    // ---------- D3 / D5: validarDatos (caracterizacion, deben PASAR) ----------

    @Test
    void nombreDeTresCaracteresEsValido() {
        assertDoesNotThrow(() -> service.validarDatos("ABC", "Lima"));
    }

    @Test
    void nombreDeDosCaracteresLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos("AB", "Lima"));
    }

    @Test
    void nombreDeTreintaCaracteresEsValido() {
        String nombre = "A".repeat(30);
        assertDoesNotThrow(() -> service.validarDatos(nombre, "Lima"));
    }

    @Test
    void nombreDeTreintaYUnCaracteresLanzaExcepcion() {
        String nombre = "A".repeat(31);
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos(nombre, "Lima"));
    }

    @Test
    void nombreConSimbolosLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos("Equipo@#", "Lima"));
    }

    @Test
    void ciudadDeCuarentaYUnCaracteresLanzaExcepcion() {
        String ciudad = "C".repeat(41);
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos("Alianza", ciudad));
    }

    @Test
    void ciudadVaciaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos("Alianza", "  "));
    }

    // ---------- D4 / D6: registrar (caracterizacion, deben PASAR) ----------

    @Test
    void registrarEquipoValidoLoInserta() {
        // Arrange
        int torneoId = crearTorneo("INSCRIPCION", 4);

        // Act
        service.registrar("Equipo Uno", "Lima", torneoId);

        // Assert
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM equipo WHERE torneo_id = ?", Integer.class, torneoId);
        assertEquals(1, total);
    }

    @Test
    void registrarEnTorneoCerradoLanzaExcepcion() {
        int torneoId = crearTorneo("EN_CURSO", 4);
        assertThrows(IllegalStateException.class, () -> service.registrar("Equipo Uno", "Lima", torneoId));
    }

    @Test
    void registrarConCupoLlenoLanzaExcepcion() {
        int torneoId = crearTorneo("INSCRIPCION", 1);
        service.registrar("Equipo Uno", "Lima", torneoId);
        assertThrows(IllegalStateException.class, () -> service.registrar("Equipo Dos", "Cusco", torneoId));
    }

    @Test
    void registrarNombreRepetidoIgnoraMayusculas() {
        int torneoId = crearTorneo("INSCRIPCION", 4);
        service.registrar("Equipo Uno", "Lima", torneoId);
        assertThrows(IllegalArgumentException.class, () -> service.registrar("EQUIPO UNO", "Cusco", torneoId));
    }

    // ---------- agregarJugador (caracterizacion, deben PASAR) ----------

    @Test
    void agregarJugadorValidoLoInserta() {
        int equipoId = crearEquipoEnTorneoAbierto("Equipo Jug");
        service.agregarJugador("Paolo", 9, equipoId);
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM jugador WHERE equipo_id = ?", Integer.class, equipoId);
        assertEquals(1, total);
    }

    @Test
    void agregarJugadorConDorsalFueraDeRangoLanzaExcepcion() {
        int equipoId = crearEquipoEnTorneoAbierto("Equipo Rango");
        assertThrows(IllegalArgumentException.class, () -> service.agregarJugador("Paolo", 0, equipoId));
        assertThrows(IllegalArgumentException.class, () -> service.agregarJugador("Paolo", 100, equipoId));
    }

    @Test
    void agregarJugadorConDorsalRepetidoLanzaExcepcion() {
        int equipoId = crearEquipoEnTorneoAbierto("Equipo Dorsal");
        service.agregarJugador("Paolo", 9, equipoId);
        assertThrows(IllegalArgumentException.class, () -> service.agregarJugador("Andre", 9, equipoId));
    }

    @Test
    void agregarJugadorConNombreVacioLanzaExcepcion() {
        int equipoId = crearEquipoEnTorneoAbierto("Equipo Nombre");
        assertThrows(IllegalArgumentException.class, () -> service.agregarJugador(" ", 5, equipoId));
    }

    @Test
    void agregarJugadorConPlantelLlenoLanzaExcepcion() {
        int equipoId = crearEquipoEnTorneoAbierto("Equipo Lleno");
        for (int dorsal = 1; dorsal <= 25; dorsal++) {
            service.agregarJugador("Jugador " + dorsal, dorsal, equipoId);
        }
        assertThrows(IllegalStateException.class, () -> service.agregarJugador("Extra", 26, equipoId));
    }
}
