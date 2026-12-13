package com.torneos.usuario;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación")
public class AuthApiController {

    private final UsuarioService usuarios;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwt;

    public AuthApiController(UsuarioService usuarios, PasswordEncoder passwordEncoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener un token JWT sin estado")
    public Map<String, Object> login(@RequestBody Credenciales credenciales) {
        UserDetails usuario = buscarUsuario(credenciales.username());
        if (credenciales.password() == null || !passwordEncoder.matches(credenciales.password(), usuario.getPassword())) {
            throw credencialesInvalidas();
        }
        return Map.of(
                "token", jwt.emitir(usuario),
                "tipo", "Bearer",
                "expiraEnSegundos", jwt.segundosDeVigencia());
    }

    private UserDetails buscarUsuario(String username) {
        try {
            return usuarios.loadUserByUsername(username == null ? "" : username);
        } catch (UsernameNotFoundException e) {
            throw credencialesInvalidas();
        }
    }

    private ResponseStatusException credencialesInvalidas() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
    }

    public record Credenciales(String username, String password) {}
}
