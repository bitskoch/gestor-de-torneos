package com.torneos.partido;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PartidoController {

    private final FixtureService fixtureService;

    public PartidoController(FixtureService fixtureService) {
        this.fixtureService = fixtureService;
    }

    @GetMapping("/partidos")
    public String listar(@RequestParam(defaultValue = "1") int torneoId, Model model) {
        model.addAttribute("partidos", fixtureService.listarPartidos(torneoId));
        model.addAttribute("torneoId", torneoId);
        return "partidos";
    }

    @PostMapping("/partidos/generar")
    public String generar(@RequestParam int torneoId) {
        fixtureService.generarFixture(torneoId);
        return "redirect:/partidos?torneoId=" + torneoId;
    }

    @PostMapping("/partidos/resultado")
    public String resultado(@RequestParam int partidoId, @RequestParam int torneoId,
                            @RequestParam int golesLocal, @RequestParam int golesVisitante) {
        fixtureService.registrarResultado(torneoId, partidoId, golesLocal, golesVisitante);
        return "redirect:/partidos?torneoId=" + torneoId;
    }
}
