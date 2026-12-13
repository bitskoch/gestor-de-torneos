package com.torneos.clasificacion;

import com.torneos.clasificacion.modelo.ResultadoPartido;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TablaPosiciones {

    private static final int PUNTOS_VICTORIA = 3;
    private static final int PUNTOS_EMPATE = 1;

    private TablaPosiciones() {}

    public static List<FilaPosicion> ordenar(List<ResultadoPartido> partidos, Map<Integer, String> nombres) {
        Map<Integer, FilaPosicion> tabla = new LinkedHashMap<>();
        nombres.forEach((id, nombre) -> tabla.put(id, new FilaPosicion(id, nombre)));
        for (ResultadoPartido p : partidos) {
            if (!p.jugado()) {
                continue;
            }
            FilaPosicion local = tabla.computeIfAbsent(p.localId(), id -> new FilaPosicion(id, nombres.get(id)));
            FilaPosicion visita = tabla.computeIfAbsent(p.visitanteId(), id -> new FilaPosicion(id, nombres.get(id)));
            int gl = p.golesLocal();
            int gv = p.golesVisitante();
            local.setPj(local.getPj() + 1);
            visita.setPj(visita.getPj() + 1);
            local.setGf(local.getGf() + gl);
            local.setGc(local.getGc() + gv);
            visita.setGf(visita.getGf() + gv);
            visita.setGc(visita.getGc() + gl);
            if (gl > gv) {
                local.setPg(local.getPg() + 1);
                local.setPuntos(local.getPuntos() + PUNTOS_VICTORIA);
                visita.setPp(visita.getPp() + 1);
            } else if (gl < gv) {
                visita.setPg(visita.getPg() + 1);
                visita.setPuntos(visita.getPuntos() + PUNTOS_VICTORIA);
                local.setPp(local.getPp() + 1);
            } else {
                local.setPe(local.getPe() + 1);
                local.setPuntos(local.getPuntos() + PUNTOS_EMPATE);
                visita.setPe(visita.getPe() + 1);
                visita.setPuntos(visita.getPuntos() + PUNTOS_EMPATE);
            }
        }
        List<FilaPosicion> lista = new ArrayList<>(tabla.values());
        lista.sort(Comparator.comparingInt(FilaPosicion::getPuntos).reversed()
                .thenComparing(Comparator.comparingInt(FilaPosicion::getDiferencia).reversed())
                .thenComparing(FilaPosicion::getEquipo, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparingInt(FilaPosicion::getEquipoId));
        return lista;
    }
}
