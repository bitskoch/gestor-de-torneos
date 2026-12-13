package com.torneos.clasificacion;

import com.torneos.equipo.EquipoApi;
import com.torneos.partido.FasePartido;
import com.torneos.partido.Partido;
import com.torneos.partido.PartidoApi;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ClasificacionService {

    private final EquipoApi equipos;
    private final PartidoApi partidos;

    public ClasificacionService(EquipoApi equipos, PartidoApi partidos) {
        this.equipos = equipos;
        this.partidos = partidos;
    }

    public List<FilaPosicion> calcular(int torneoId) {
        List<Partido> liga = partidos.listarPartidos(torneoId).stream()
                .filter(partido -> partido.getFase() == FasePartido.LIGUILLA
                        || partido.getFase() == FasePartido.ELIMINATORIA)
                .toList();
        return construirTabla(liga, equipos.nombresPorTorneo(torneoId));
    }

    public List<FilaPosicion> construirTabla(List<Partido> partidos, Map<Integer, String> nombres) {
        return TablaPosiciones.ordenar(partidos, nombres);
    }
}
