package com.torneos.usuario;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SeguridadConfig {

    /**
     * Cadena para la API REST (/api/**): sin sesion ni cookies, autenticacion por token JWT (Bearer).
     * Las lecturas y la inscripcion de equipos son publicas; crear torneos y gestionar partidos
     * exige rol ORGANIZADOR o ADMIN.
     */
    @Bean
    @Order(1)
    SecurityFilterChain seguridadApi(HttpSecurity http) throws Exception {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("roles");
        autoridades.setAuthorityPrefix("");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(autoridades);
        return http.securityMatcher("/api/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(peticiones -> peticiones
                        .requestMatchers(HttpMethod.POST, "/api/v1/torneos/**")
                        .hasAnyRole("ORGANIZADOR", "ADMIN")
                        .anyRequest().permitAll())
                .oauth2ResourceServer(recurso -> recurso.jwt(jwt -> jwt.jwtAuthenticationConverter(conversor)))
                .build();
    }

    /** Cadena de las pantallas HTML antiguas (Thymeleaf): sesion y CSRF, hasta reemplazarlas por la SPA. */
    @Bean
    @Order(2)
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(peticiones -> peticiones
                        .requestMatchers(HttpMethod.POST, "/partidos/**", "/torneos/**")
                        .hasAnyRole("ORGANIZADOR", "ADMIN")
                        .anyRequest().permitAll())
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/partidos").permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    ApplicationRunner crearOrganizador(
            UsuarioService usuarios,
            @Value("${torneos.organizador.usuario:}") String usuario,
            @Value("${torneos.organizador.clave:}") String clave) {
        return args -> {
            if (usuario.isEmpty() && clave.isEmpty()) {
                return;
            }
            if (usuario.isBlank() || usuario.length() > 50 || clave.length() < 12
                    || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException("Configura un usuario y una clave de 12 caracteres a 72 bytes");
            }
            usuarios.crearOrganizadorSiFalta(usuario, clave);
        };
    }
}
