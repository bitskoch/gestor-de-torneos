package com.torneos.partido;

import java.util.List;
import java.util.Map;

/**
 * Puerto (DIP) que el modulo Partido necesita para saber quien clasifica a la fase final.
 * Lo implementa el modulo Clasificacion, asi Partido ya no depende de Clasificacion
 * (se elimina la dependencia ciclica partido <-> clasificacion).
 */
public interface ClasificadorLiguilla {

    /** Devuelve los ids de equipo ordenados del primer al ultimo puesto. */
    List<Integer> ordenarEquipos(List<PartidoResumen> partidos, Map<Integer, String> nombres);
}
