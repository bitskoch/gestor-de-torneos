package com.torneos.torneo;

import java.util.List;

/**
 * Interfaz publica del modulo Torneo (contexto delimitado "Torneos").
 * Es el unico punto por el que otros modulos pueden leer o modificar torneos:
 * ningun otro modulo debe consultar la tabla torneo ni usar TorneoService.
 */
public interface TorneoApi {

    /** Cupo maximo de equipos que admite cualquier torneo. */
    int CUPO_MAXIMO = 8;

    /** Lista los torneos como datos de solo lectura. */
    List<TorneoResumen> consultarTorneos();

    /** Lee un torneo y lo bloquea hasta el fin de la transaccion en curso (concurrencia). */
    TorneoResumen bloquearTorneo(int torneoId);

    /** Pasa el torneo al estado FINALIZADO. */
    void marcarFinalizado(int torneoId);
}
