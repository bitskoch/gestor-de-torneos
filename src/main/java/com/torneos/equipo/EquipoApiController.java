package com.torneos.equipo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/equipos")
@Tag(name = "Equipos y jugadores")
public class EquipoApiController {

    private final EquipoService equipos;

    public EquipoApiController(EquipoService equipos) {
        this.equipos = equipos;
    }

    @GetMapping
    @Operation(summary = "Listar equipos o buscar por nombre (público)")
    public List<EquipoRespuesta> listar(@RequestParam(defaultValue = "") String q) {
        return equipos.listarRespuestas(q);
    }

    @PostMapping
    @Operation(summary = "Inscribir un equipo en un torneo (público)")
    public ResponseEntity<EquipoRespuesta> registrar(@RequestBody NuevoEquipo cuerpo) {
        int id = equipos.registrar(cuerpo.nombre(), cuerpo.escuela(), cuerpo.torneoId());
        return ResponseEntity.created(URI.create("/api/v1/equipos/" + id))
                .body(new EquipoRespuesta(id, cuerpo.nombre(), cuerpo.escuela(), cuerpo.torneoId()));
    }

    @GetMapping("/{equipoId}/jugadores")
    @Operation(summary = "Consultar el plantel de un equipo (público)")
    public List<Jugador> jugadores(@PathVariable int equipoId) {
        verificarExiste(equipoId);
        return equipos.plantel(equipoId);
    }

    @PostMapping("/{equipoId}/jugadores")
    @Operation(summary = "Agregar un jugador al plantel (público)")
    public ResponseEntity<Jugador> agregarJugador(@PathVariable int equipoId, @RequestBody NuevoJugador cuerpo) {
        verificarExiste(equipoId);
        equipos.agregarJugador(cuerpo.nombre(), cuerpo.dorsal(), equipoId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new Jugador(equipoId, cuerpo.nombre(), cuerpo.dorsal()));
    }

    private void verificarExiste(int equipoId) {
        if (!equipos.existe(equipoId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado");
        }
    }

    public record NuevoEquipo(String nombre, String escuela, int torneoId) {}

    public record NuevoJugador(String nombre, int dorsal) {}
}
