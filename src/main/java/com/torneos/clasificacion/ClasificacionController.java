package com.torneos.clasificacion;

import com.torneos.partido.FasePartido;
import com.torneos.partido.FixtureService;
import com.torneos.partido.Partido;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ClasificacionController {

    private final ClasificacionService clasificacionService;
    private final FixtureService fixtureService;

    public ClasificacionController(ClasificacionService clasificacionService, FixtureService fixtureService) {
        this.clasificacionService = clasificacionService;
        this.fixtureService = fixtureService;
    }

    @GetMapping("/clasificacion")
    public String ver(@RequestParam(defaultValue = "1") int torneoId, Model model) {
        model.addAttribute("tabla", clasificacionService.calcular(torneoId));
        List<Partido> partidos = fixtureService.listarPartidos(torneoId);
        model.addAttribute("semifinales", partidos.stream()
                .filter(partido -> partido.getFase() == FasePartido.SEMIFINAL).toList());
        model.addAttribute("finalLiguilla", partidos.stream()
                .filter(partido -> partido.getFase() == FasePartido.FINAL).findFirst().orElse(null));
        model.addAttribute("torneoId", torneoId);
        return "clasificacion";
    }
}
