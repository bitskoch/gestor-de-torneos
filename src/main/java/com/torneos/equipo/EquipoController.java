package com.torneos.equipo;

import com.torneos.equipo.modelo.Equipo;
import com.torneos.torneo.TorneoApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class EquipoController {

    private final EquipoService equipoService;
    private final TorneoApi torneos;

    public EquipoController(EquipoService equipoService, TorneoApi torneos) {
        this.equipoService = equipoService;
        this.torneos = torneos;
    }

    @GetMapping("/equipos")
    public String listar(Model model) {
        return mostrarEquipos(equipoService.listar(), model);
    }

    @GetMapping("/equipos/buscar")
    public String buscar(@RequestParam String q, Model model) {
        model.addAttribute("q", q);
        return mostrarEquipos(equipoService.buscarPorNombre(q), model);
    }

    private String mostrarEquipos(List<Equipo> equipos, Model model) {
        model.addAttribute("equipos", equipos);
        model.addAttribute("jugadoresPorEquipo", equipoService.jugadoresPorEquipo(equipos));
        model.addAttribute("torneos", torneos.consultarTorneos());
        return "equipos";
    }

    @PostMapping("/equipos")
    public String registrar(@RequestParam String nombre, @RequestParam String ciudad, @RequestParam int torneoId) {
        equipoService.registrar(nombre, ciudad, torneoId);
        return "redirect:/equipos";
    }

    @PostMapping("/equipos/jugadores")
    public String agregarJugador(@RequestParam String nombre, @RequestParam int dorsal, @RequestParam int equipoId) {
        equipoService.agregarJugador(nombre, dorsal, equipoId);
        return "redirect:/equipos";
    }
}
