package com.torneos.equipo;

/**
 * Vista publica de un equipo para la API REST (DTO). Evita exponer la entidad interna Equipo.
 */
public record EquipoRespuesta(int id, String nombre, String escuela, int torneoId) {}
