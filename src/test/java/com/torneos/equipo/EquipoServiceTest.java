package com.torneos.equipo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EquipoServiceTest {

    private final EquipoService service = new EquipoService(null, null);

    @Test
    void datosValidosNoLanzanExcepcion() {
        assertDoesNotThrow(() -> service.validarDatos("Alianza", "Lima"));
    }

    @Test
    void nombreVacioLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos("", "Lima"));
    }

    @Test
    void ciudadNulaLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.validarDatos("Alianza", null));
    }
}
