package com.torneos.equipo;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/equipos")
public class EquipoApiController {

    private final EquipoService equipos;

    public EquipoApiController(EquipoService equipos) {
        this.equipos = equipos;
    }

    @GetMapping
    public List<EquipoRespuesta> listar(@RequestParam(defaultValue = "") String q) {
        List<Equipo> resultados = q.isBlank() ? equipos.listar() : equipos.buscarPorNombre(q.trim());
        return resultados.stream()
                .map(equipo -> new EquipoRespuesta(equipo.getId(), equipo.getNombre(),
                        equipo.getCiudad(), equipo.getTorneoId()))
                .toList();
    }

    @GetMapping("/{equipoId}/jugadores")
    public List<Jugador> jugadores(@PathVariable int equipoId) {
        Equipo equipo = equipos.buscarPorId(equipoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
        return equipos.jugadoresPorEquipo(List.of(equipo)).getOrDefault(equipoId, List.of());
    }

    public record EquipoRespuesta(int id, String nombre, String escuela, int torneoId) {}
}
