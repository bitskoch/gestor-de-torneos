package com.torneos.clasificacion;

import com.torneos.partido.PartidoResumen;

import java.util.List;

/**
 * Resultado de lectura: cruces de la fase final de una liguilla: semifinales (si las hay) y final (null si aun no existe).
 */
public record FaseFinal(List<PartidoResumen> semifinales, PartidoResumen finalLiguilla) {
}
