package com.torneos.clasificacion;

import com.torneos.partido.FasePartido;
import com.torneos.partido.Partido;
import com.torneos.partido.PartidoApi;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ClasificacionController {

    private final ClasificacionService clasificacionService;
    private final PartidoApi partidoApi;

    public ClasificacionController(ClasificacionService clasificacionService, PartidoApi partidoApi) {
        this.clasificacionService = clasificacionService;
        this.partidoApi = partidoApi;
    }

    @GetMapping("/clasificacion")
    public String ver(@RequestParam(defaultValue = "1") int torneoId, Model model) {
        model.addAttribute("tabla", clasificacionService.calcular(torneoId));
        List<Partido> partidos = partidoApi.listarPartidos(torneoId);
        model.addAttribute("semifinales", partidos.stream()
                .filter(partido -> partido.getFase() == FasePartido.SEMIFINAL).toList());
        model.addAttribute("finalLiguilla", partidos.stream()
                .filter(partido -> partido.getFase() == FasePartido.FINAL).findFirst().orElse(null));
        model.addAttribute("torneoId", torneoId);
        return "clasificacion";
    }
}
