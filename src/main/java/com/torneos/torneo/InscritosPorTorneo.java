package com.torneos.torneo;

/**
 * Puerto (DIP) que el modulo Torneo necesita para armar su resumen.
 * Lo implementa el modulo Equipo, de modo que Torneo no depende de Equipo.
 */
public interface InscritosPorTorneo {

    int contar(int torneoId);
}
