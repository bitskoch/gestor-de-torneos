package com.torneos.torneo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TorneoController {

    private final TorneoService torneoService;

    public TorneoController(TorneoService torneoService) {
        this.torneoService = torneoService;
    }

    @GetMapping("/torneos")
    public String listar(Model model) {
        model.addAttribute("torneos", torneoService.listar());
        return "torneos";
    }

    @PostMapping("/torneos")
    public String crear(@RequestParam String nombre, @RequestParam String tipo, @RequestParam int maxEquipos) {
        torneoService.crear(nombre, tipo, maxEquipos);
        return "redirect:/torneos";
    }

    @PostMapping("/torneos/estado")
    public String cambiarEstado(@RequestParam int id, @RequestParam String estado) {
        torneoService.cambiarEstado(id, estado);
        return "redirect:/torneos";
    }

    @GetMapping("/torneos/resumen")
    public String resumen(@RequestParam int id, Model model) {
        model.addAttribute("mensaje", torneoService.generarResumen(id));
        return "error-msg";
    }
}
