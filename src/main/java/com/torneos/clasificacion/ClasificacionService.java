package com.torneos.clasificacion;

import com.torneos.partido.FixtureService;
import com.torneos.partido.Partido;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClasificacionService {

    private static final int PUNTOS_VICTORIA = 3;
    private static final int PUNTOS_EMPATE = 1;

    private final JdbcTemplate jdbc;
    private final FixtureService fixtureService;

    public ClasificacionService(JdbcTemplate jdbc, FixtureService fixtureService) {
        this.jdbc = jdbc;
        this.fixtureService = fixtureService;
    }

    public List<FilaPosicion> calcular(int torneoId) {
        Map<Integer, String> nombres = new HashMap<>();
        List<Map<String, Object>> filas = jdbc.queryForList("SELECT id, nombre FROM equipo WHERE torneo_id = ?", torneoId);
        for (Map<String, Object> f : filas) {
            nombres.put(((Number) f.get("ID")).intValue(), (String) f.get("NOMBRE"));
        }
        return construirTabla(fixtureService.listarPartidos(torneoId), nombres);
    }

    public List<FilaPosicion> construirTabla(List<Partido> partidos, Map<Integer, String> nombres) {
        Map<Integer, FilaPosicion> tabla = new LinkedHashMap<>();
        nombres.forEach((id, nombre) -> tabla.put(id, new FilaPosicion(nombre)));
        for (Partido p : partidos) {
            if (p.getGolesLocal() == null || p.getGolesVisitante() == null) {
                continue;
            }
            FilaPosicion local = tabla.computeIfAbsent(p.getLocalId(), id -> new FilaPosicion(nombres.get(id)));
            FilaPosicion visita = tabla.computeIfAbsent(p.getVisitanteId(), id -> new FilaPosicion(nombres.get(id)));
            int gl = p.getGolesLocal();
            int gv = p.getGolesVisitante();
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
                .thenComparing(FilaPosicion::getEquipo, Comparator.nullsLast(Comparator.naturalOrder())));
        return lista;
    }
}