package com.torneos.torneo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TorneoServiceTest {

    private final TorneoService service = new TorneoService(null, null);

    @Test
    void ligaDeCuatroEquiposTieneSeisPartidos() {
        assertEquals(6, service.calcularNumeroPartidos("LIGA", 4));
    }

    @Test
    void eliminatoriaDeOchoEquiposTieneSietePartidos() {
        assertEquals(7, service.calcularNumeroPartidos("ELIMINATORIA", 8));
    }

    @Test
    void tipoInvalidoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> service.calcularNumeroPartidos("XYZ", 4));
    }
}
