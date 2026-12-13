package com.torneos.clasificacion;

import com.torneos.partido.ClasificadorLiguilla;
import com.torneos.partido.Partido;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Implementacion del puerto ClasificadorLiguilla del modulo Partido:
 * ordena a los equipos por la tabla de posiciones (puntos, diferencia de goles, nombre).
 */
@Component
public class ClasificadorPorPuntos implements ClasificadorLiguilla {

    @Override
    public List<Integer> ordenarEquipos(List<Partido> partidos, Map<Integer, String> nombres) {
        return TablaPosiciones.ordenar(partidos, nombres).stream()
                .map(FilaPosicion::getEquipoId)
                .toList();
    }
}
