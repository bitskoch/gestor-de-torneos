package com.torneos.clasificacion;

import com.torneos.clasificacion.modelo.ResultadoPartido;
import com.torneos.equipo.EquipoApi;
import com.torneos.partido.FasePartido;
import com.torneos.partido.PartidoApi;
import com.torneos.partido.PartidoResumen;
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
        List<ResultadoPartido> liga = partidos.listarPartidos(torneoId).stream()
                .filter(partido -> partido.getFase() == FasePartido.LIGUILLA
                        || partido.getFase() == FasePartido.ELIMINATORIA)
                .map(TraductorDePartidos::aResultado)
                .toList();
        return construirTabla(liga, equipos.nombresPorTorneo(torneoId));
    }

    public List<FilaPosicion> construirTabla(List<ResultadoPartido> resultados, Map<Integer, String> nombres) {
        return TablaPosiciones.ordenar(resultados, nombres);
    }

    /** Semifinales y final de la liguilla, para que los controladores no tengan que conocer a Partido. */
    public FaseFinal faseFinal(int torneoId) {
        List<PartidoResumen> todos = partidos.listarPartidos(torneoId);
        return new FaseFinal(
                todos.stream().filter(p -> p.getFase() == FasePartido.SEMIFINAL).toList(),
                todos.stream().filter(p -> p.getFase() == FasePartido.FINAL).findFirst().orElse(null));
    }
}
