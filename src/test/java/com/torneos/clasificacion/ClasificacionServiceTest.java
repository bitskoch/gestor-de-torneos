package com.torneos.clasificacion;

import com.torneos.partido.Partido;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClasificacionServiceTest {

    private final ClasificacionService service = new ClasificacionService(null, null);
    private final Map<Integer, String> nombres = Map.of(1, "Alianza", 2, "Melgar");

    @Test
    void victoriaLocalDaTresPuntosAlLocal() {
        Partido p = new Partido(1, 1, 1, 2, 2, 1, 1);
        List<FilaPosicion> tabla = service.construirTabla(List.of(p), nombres);
        assertEquals("Alianza", tabla.get(0).getEquipo());
        assertEquals(3, tabla.get(0).getPuntos());
        assertEquals(0, tabla.get(1).getPuntos());
    }

    @Test
    void empateDaUnPuntoACadaEquipo() {
        Partido p = new Partido(1, 1, 1, 2, 1, 1, 1);
        List<FilaPosicion> tabla = service.construirTabla(List.of(p), nombres);
        assertEquals(1, tabla.get(0).getPuntos());
        assertEquals(1, tabla.get(1).getPuntos());
    }
}
