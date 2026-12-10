package com.torneos.clasificacion;

import com.torneos.partido.FasePartido;
import com.torneos.partido.FixtureService;
import com.torneos.partido.Partido;
import com.torneos.equipo.EquipoService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ClasificacionService {

    private final EquipoService equipos;
    private final FixtureService fixtureService;

    public ClasificacionService(EquipoService equipos, FixtureService fixtureService) {
        this.equipos = equipos;
        this.fixtureService = fixtureService;
    }

    public List<FilaPosicion> calcular(int torneoId) {
        List<Partido> liga = fixtureService.listarPartidos(torneoId).stream()
                .filter(partido -> partido.getFase() == FasePartido.LIGUILLA
                        || partido.getFase() == FasePartido.ELIMINATORIA)
                .toList();
        return construirTabla(liga, equipos.nombresPorTorneo(torneoId));
    }

    public List<FilaPosicion> construirTabla(List<Partido> partidos, Map<Integer, String> nombres) {
        return TablaPosiciones.ordenar(partidos, nombres);
    }
}
