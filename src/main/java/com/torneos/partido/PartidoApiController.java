package com.torneos.partido;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/torneos/{torneoId}/partidos")
@Tag(name = "Partidos")
public class PartidoApiController {

    private final FixtureService fixture;

    public PartidoApiController(FixtureService fixture) {
        this.fixture = fixture;
    }

    @GetMapping
    @Operation(summary = "Listar los partidos de un torneo (público)")
    public List<PartidoResumen> listar(@PathVariable int torneoId) {
        return fixture.listarPartidos(torneoId);
    }

    @PostMapping("/generar")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Generar el fixture de un torneo en curso (organizador)")
    public Map<String, Object> generar(@PathVariable int torneoId) {
        int total = fixture.generarFixture(torneoId);
        return Map.of("torneoId", torneoId, "partidos", total);
    }

    @PostMapping("/{partidoId}/resultado")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Registrar el marcador de un partido (organizador)")
    public Map<String, Object> resultado(@PathVariable int torneoId, @PathVariable int partidoId,
                                         @RequestBody Marcador cuerpo) {
        fixture.registrarResultado(torneoId, partidoId, cuerpo.golesLocal(), cuerpo.golesVisitante());
        return Map.of("partidoId", partidoId, "golesLocal", cuerpo.golesLocal(),
                "golesVisitante", cuerpo.golesVisitante());
    }

    public record Marcador(int golesLocal, int golesVisitante) {}
}
