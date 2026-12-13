package com.torneos.torneo;

/**
 * Vista publica e inmutable de un torneo para otros modulos (objeto de valor / DTO).
 * Evita exponer la entidad interna Torneo.
 */
public record TorneoResumen(int id, String nombre, String tipo, String estado, int maxEquipos) { }
