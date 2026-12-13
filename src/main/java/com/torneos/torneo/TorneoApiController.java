package com.torneos.torneo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/torneos")
@Tag(name = "Torneos")
public class TorneoApiController {

    private final TorneoService torneos;

    public TorneoApiController(TorneoService torneos) {
        this.torneos = torneos;
    }

    @GetMapping
    @Operation(summary = "Listar torneos (público)")
    public List<TorneoResumen> listar() {
        return torneos.consultarTorneos();
    }

    @PostMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear un torneo (organizador)")
    public ResponseEntity<Map<String, Object>> crear(@RequestBody NuevoTorneo cuerpo) {
        int id = torneos.crear(cuerpo.nombre(), cuerpo.tipo(), cuerpo.maxEquipos());
        return ResponseEntity.created(URI.create("/api/v1/torneos/" + id))
                .body(Map.of("id", id, "mensaje", "Torneo creado"));
    }

    @PostMapping("/{torneoId}/estado")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cambiar el estado de un torneo (organizador)")
    public Map<String, Object> cambiarEstado(@PathVariable int torneoId, @RequestBody CambioEstado cuerpo) {
        torneos.cambiarEstado(torneoId, cuerpo.estado());
        return Map.of("id", torneoId, "estado", cuerpo.estado());
    }

    @GetMapping("/{torneoId}/resumen")
    @Operation(summary = "Resumen de un torneo (público)")
    public Map<String, Object> resumen(@PathVariable int torneoId) {
        return Map.of("id", torneoId, "resumen", torneos.generarResumen(torneoId));
    }

    public record NuevoTorneo(String nombre, String tipo, int maxEquipos) {}

    public record CambioEstado(String estado) {}
}
