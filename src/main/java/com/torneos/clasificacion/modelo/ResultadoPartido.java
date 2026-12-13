package com.torneos.clasificacion.modelo;

/**
 * Modelo propio del contexto "Clasificacion": un resultado visto solo como lo necesita la tabla
 * de posiciones (quien jugo contra quien y con que marcador). No es el Partido del modulo Partido.
 */
public record ResultadoPartido(int localId, int visitanteId, Integer golesLocal, Integer golesVisitante) {

    public boolean jugado() {
        return golesLocal != null && golesVisitante != null;
    }
}
