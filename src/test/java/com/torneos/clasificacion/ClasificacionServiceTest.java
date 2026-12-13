package com.torneos.clasificacion;

import com.torneos.clasificacion.modelo.ResultadoPartido;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClasificacionServiceTest {

    private final ClasificacionService service = new ClasificacionService(null, null);
    private final Map<Integer, String> nombres = Map.of(1, "Alianza", 2, "Melgar");

    @Test
    void victoriaLocalDaTresPuntosAlLocal() {
        ResultadoPartido p = new ResultadoPartido(1, 2, 2, 1);
        List<FilaPosicion> tabla = service.construirTabla(List.of(p), nombres);
        assertEquals("Alianza", tabla.get(0).getEquipo());
        assertEquals(3, tabla.get(0).getPuntos());
        assertEquals(0, tabla.get(1).getPuntos());
    }

    @Test
    void empateDaUnPuntoACadaEquipo() {
        ResultadoPartido p = new ResultadoPartido(1, 2, 1, 1);
        List<FilaPosicion> tabla = service.construirTabla(List.of(p), nombres);
        assertEquals(1, tabla.get(0).getPuntos());
        assertEquals(1, tabla.get(1).getPuntos());
    }

    @Test
    void equiposSinPartidosAparecenConCeros() {
        List<FilaPosicion> tabla = service.construirTabla(List.of(), nombres);
        assertEquals(2, tabla.size());
        assertEquals(0, tabla.get(0).getPj());
        assertEquals(0, tabla.get(0).getPuntos());
    }

    @Test
    void equipoSinPartidosApareceDebajoDeLosQueJugaron() {
        Map<Integer, String> tres = Map.of(1, "Alianza", 2, "Melgar", 3, "Cienciano");
        ResultadoPartido p = new ResultadoPartido(1, 2, 2, 1);
        List<FilaPosicion> tabla = service.construirTabla(List.of(p), tres);
        assertEquals(3, tabla.size());
        assertEquals("Alianza", tabla.get(0).getEquipo());
        assertEquals("Cienciano", tabla.get(1).getEquipo());
        assertEquals("Melgar", tabla.get(2).getEquipo());
    }
}