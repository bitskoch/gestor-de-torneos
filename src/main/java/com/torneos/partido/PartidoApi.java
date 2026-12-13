package com.torneos.partido;

import java.util.List;

/**
 * Interfaz publica del modulo Partido (contexto delimitado "Calendario y resultados").
 * Otros modulos (p. ej. Clasificacion) leen partidos solo por aqui y solo como PartidoResumen:
 * la entidad interna Partido no sale del modulo.
 */
public interface PartidoApi {

    List<PartidoResumen> listarPartidos(int torneoId);
}
