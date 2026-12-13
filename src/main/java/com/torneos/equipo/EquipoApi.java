package com.torneos.equipo;

import java.util.Map;

/**
 * Interfaz publica del modulo Equipo (contexto delimitado "Equipos y jugadores").
 * Los demas modulos solo conocen equipos por su id y su nombre; nunca la entidad
 * Equipo ni las tablas equipo / jugador.
 */
public interface EquipoApi {

    /** Devuelve id -> nombre de los equipos inscritos en un torneo. */
    Map<Integer, String> nombresPorTorneo(int torneoId);
}
