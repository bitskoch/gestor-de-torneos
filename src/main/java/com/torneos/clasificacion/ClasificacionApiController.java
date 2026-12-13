package com.torneos.clasificacion;

import com.torneos.partido.FasePartido;
import com.torneos.partido.Partido;
import com.torneos.partido.PartidoApi;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/torneos/{torneoId}/clasificacion")
@Tag(name = "Clasificación")
public class ClasificacionApiController {

    private final ClasificacionService clasificacion;
    private final PartidoApi partidos;

    public ClasificacionApiController(ClasificacionService clasificacion, PartidoApi partidos) {
        this.clasificacion = clasificacion;
        this.partidos = partidos;
    }

    @GetMapping
    @Operation(summary = "Tabla de posiciones y fase final de un torneo (público)")
    public ClasificacionRespuesta ver(@PathVariable int torneoId) {
        List<Partido> todos = partidos.listarPartidos(torneoId);
        return new ClasificacionRespuesta(
                clasificacion.calcular(torneoId),
                todos.stream().filter(p -> p.getFase() == FasePartido.SEMIFINAL).toList(),
                todos.stream().filter(p -> p.getFase() == FasePartido.FINAL).findFirst().orElse(null));
    }

    public record ClasificacionRespuesta(List<FilaPosicion> tabla, List<Partido> semifinales, Partido finalLiguilla) {}
}
