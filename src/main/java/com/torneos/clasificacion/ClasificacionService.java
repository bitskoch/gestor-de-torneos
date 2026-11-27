package com.torneos.clasificacion;

import com.torneos.partido.FixtureService;
import com.torneos.partido.Partido;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClasificacionService {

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
        Map<Integer, FilaPosicion> tabla = new HashMap<>();
        for (Partido p : partidos) {
            if (p.getGolesLocal() == null || p.getGolesVisitante() == null) {
                continue;
            }
            FilaPosicion local = tabla.get(p.getLocalId());
            if (local == null) {
                local = new FilaPosicion(nombres.get(p.getLocalId()));
                tabla.put(p.getLocalId(), local);
            }
            FilaPosicion visita = tabla.get(p.getVisitanteId());
            if (visita == null) {
                visita = new FilaPosicion(nombres.get(p.getVisitanteId()));
                tabla.put(p.getVisitanteId(), visita);
            }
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
                local.setPuntos(local.getPuntos() + 3);
                visita.setPp(visita.getPp() + 1);
            } else if (gl < gv) {
                visita.setPg(visita.getPg() + 1);
                visita.setPuntos(visita.getPuntos() + 3);
                local.setPp(local.getPp() + 1);
            } else {
                local.setPe(local.getPe() + 1);
                local.setPuntos(local.getPuntos() + 1);
                visita.setPe(visita.getPe() + 1);
                visita.setPuntos(visita.getPuntos() + 1);
            }
        }
        List<FilaPosicion> lista = new ArrayList<>(tabla.values());
        lista.sort((a, b) -> {
            if (b.getPuntos() != a.getPuntos()) {
                return b.getPuntos() - a.getPuntos();
            }
            return b.getDiferencia() - a.getDiferencia();
        });
        return lista;
    }
}
