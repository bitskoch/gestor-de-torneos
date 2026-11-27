package com.torneos.usuario;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/login")
    public String formulario() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password, Model model) {
        if (usuarioService.login(username, password)) {
            model.addAttribute("mensaje", "Bienvenido " + username);
        } else {
            model.addAttribute("mensaje", "Credenciales invalidas");
        }
        return "error-msg";
    }

    @PostMapping("/registro")
    public String registro(@RequestParam String username, @RequestParam String password,
                           @RequestParam(defaultValue = "ORGANIZADOR") String rol, Model model) {
        usuarioService.registrar(username, password, rol);
        model.addAttribute("mensaje", "Usuario registrado: " + username);
        return "error-msg";
    }
}
