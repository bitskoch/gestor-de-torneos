package com.torneos.clasificacion;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ClasificacionController {

    private final ClasificacionService clasificacionService;

    public ClasificacionController(ClasificacionService clasificacionService) {
        this.clasificacionService = clasificacionService;
    }

    @GetMapping("/clasificacion")
    public String ver(@RequestParam(defaultValue = "1") int torneoId, Model model) {
        FaseFinal fase = clasificacionService.faseFinal(torneoId);
        model.addAttribute("tabla", clasificacionService.calcular(torneoId));
        model.addAttribute("semifinales", fase.semifinales());
        model.addAttribute("finalLiguilla", fase.finalLiguilla());
        model.addAttribute("torneoId", torneoId);
        return "clasificacion";
    }
}
