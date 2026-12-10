package com.torneos.partido;

import com.torneos.clasificacion.FilaPosicion;
import com.torneos.clasificacion.TablaPosiciones;

import java.util.List;
import java.util.Map;

final class FasesLiguilla {

    private FasesLiguilla() {}

    record Cruce(FasePartido fase, int local, int visitante) {}

    static List<Cruce> clasificar(List<Partido> liguilla, Map<Integer, String> equipos) {
        List<Integer> puestos = TablaPosiciones.ordenar(liguilla, equipos).stream()
                .map(FilaPosicion::getEquipoId)
                .toList();
        if (puestos.size() < 4) {
            return List.of(new Cruce(FasePartido.FINAL, puestos.get(0), puestos.get(1)));
        }
        return List.of(
                new Cruce(FasePartido.SEMIFINAL, puestos.get(0), puestos.get(3)),
                new Cruce(FasePartido.SEMIFINAL, puestos.get(1), puestos.get(2)));
    }

    static Cruce finalDe(List<Partido> semifinales) {
        return new Cruce(FasePartido.FINAL, ganador(semifinales.get(0)), ganador(semifinales.get(1)));
    }

    private static int ganador(Partido partido) {
        return partido.getGolesLocal() > partido.getGolesVisitante() ? partido.getLocalId() : partido.getVisitanteId();
    }
}
