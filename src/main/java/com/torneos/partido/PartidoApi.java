package com.torneos.partido;

import java.util.List;

/**
 * Interfaz publica del modulo Partido (contexto delimitado "Calendario y resultados").
 * Otros modulos (p. ej. Clasificacion) leen partidos solo por aqui.
 */
public interface PartidoApi {

    List<Partido> listarPartidos(int torneoId);
}
