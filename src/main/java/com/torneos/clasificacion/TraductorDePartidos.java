package com.torneos.clasificacion;

import com.torneos.clasificacion.modelo.ResultadoPartido;
import com.torneos.partido.PartidoResumen;

/**
 * Capa anticorrupcion: traduce el PartidoResumen publicado por el modulo Partido al modelo
 * propio de Clasificacion. Es el unico lugar donde Clasificacion conoce la forma de un partido ajeno.
 */
final class TraductorDePartidos {

    private TraductorDePartidos() {}

    static ResultadoPartido aResultado(PartidoResumen partido) {
        return new ResultadoPartido(partido.getLocalId(), partido.getVisitanteId(),
                partido.getGolesLocal(), partido.getGolesVisitante());
    }
}
