package com.torneos.equipo;

import com.torneos.torneo.TorneoApi;
import com.torneos.torneo.TorneoResumen;
import org.springframework.stereotype.Component;

/**
 * Reglas para inscribir un equipo en un torneo (Extract Class, SRP).
 * Consulta el torneo solo a traves de la interfaz publica TorneoApi.
 */
@Component
public class InscripcionPolicy {

    private static final String ESTADO_INSCRIPCION = "INSCRIPCION";

    private final EquipoRepository equipos;
    private final TorneoApi torneos;

    public InscripcionPolicy(EquipoRepository equipos, TorneoApi torneos) {
        this.equipos = equipos;
        this.torneos = torneos;
    }

    public void verificarPuedeInscribir(String nombre, int torneoId) {
        TorneoResumen torneo = torneos.bloquearTorneo(torneoId);
        if (!ESTADO_INSCRIPCION.equals(torneo.estado())) {
            throw new IllegalStateException("El torneo no esta en etapa de inscripcion");
        }
        if (equipos.contarPorTorneo(torneoId) >= Math.min(torneo.maxEquipos(), TorneoApi.CUPO_MAXIMO)) {
            throw new IllegalStateException("El torneo alcanzo el maximo de equipos");
        }
        if (equipos.existeNombre(torneoId, nombre)) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre en el torneo");
        }
    }
}
