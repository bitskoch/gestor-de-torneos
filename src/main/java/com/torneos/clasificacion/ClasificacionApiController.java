package com.torneos.clasificacion;

import com.torneos.partido.PartidoResumen;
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

    public ClasificacionApiController(ClasificacionService clasificacion) {
        this.clasificacion = clasificacion;
    }

    @GetMapping
    @Operation(summary = "Tabla de posiciones y fase final de un torneo (público)")
    public ClasificacionRespuesta ver(@PathVariable int torneoId) {
        FaseFinal fase = clasificacion.faseFinal(torneoId);
        return new ClasificacionRespuesta(clasificacion.calcular(torneoId), fase.semifinales(), fase.finalLiguilla());
    }

    public record ClasificacionRespuesta(List<FilaPosicion> tabla, List<PartidoResumen> semifinales,
                                         PartidoResumen finalLiguilla) {}
}
