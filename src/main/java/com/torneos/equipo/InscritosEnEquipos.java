package com.torneos.equipo;

import com.torneos.torneo.InscritosPorTorneo;
import org.springframework.stereotype.Component;

/**
 * Implementa el puerto InscritosPorTorneo del modulo Torneo (inversion de dependencias).
 */
@Component
public class InscritosEnEquipos implements InscritosPorTorneo {

    private final EquipoRepository equipos;

    public InscritosEnEquipos(EquipoRepository equipos) {
        this.equipos = equipos;
    }

    @Override
    public int contar(int torneoId) {
        return equipos.contarPorTorneo(torneoId);
    }
}
