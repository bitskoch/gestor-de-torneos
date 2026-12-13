package com.torneos.common;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Documentacion OpenAPI (enfoque "codigo primero" con springdoc).
 * Swagger UI: /swagger-ui.html  -  Especificacion: /v3/api-docs (JSON) y /v3/api-docs.yaml
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Gestor de Torneos - API REST",
        version = "1.0.0",
        description = "API del monolito modular: torneos, equipos y jugadores, partidos y clasificación. "
                + "Las operaciones de organizador requieren un token JWT obtenido en /api/v1/auth/login."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
