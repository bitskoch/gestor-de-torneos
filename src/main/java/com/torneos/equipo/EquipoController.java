package com.torneos.equipo;

import com.torneos.torneo.TorneoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EquipoController {

    private final EquipoService equipoService;
    private final TorneoService torneoService;

    public EquipoController(EquipoService equipoService, TorneoService torneoService) {
        this.equipoService = equipoService;
        this.torneoService = torneoService;
    }

    @GetMapping("/equipos")
    public String listar(Model model) {
        model.addAttribute("equipos", equipoService.listar());
        model.addAttribute("torneos", torneoService.listar());
        return "equipos";
    }

    @GetMapping("/equipos/buscar")
    public String buscar(@RequestParam String q, Model model) {
        model.addAttribute("equipos", equipoService.buscarPorNombre(q));
        model.addAttribute("torneos", torneoService.listar());
        model.addAttribute("q", q);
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
