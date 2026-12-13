package com.torneos.usuario;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

/**
 * Configuracion de tokens JWT sin estado (HS256).
 * La clave se toma de la variable JWT_SECRET (minimo 32 bytes). Si no existe, se genera una
 * clave aleatoria al arrancar: los tokens dejan de valer al reiniciar, pero no hay secretos en el codigo.
 */
@Configuration
public class JwtConfig {

    private static final Logger LOG = LoggerFactory.getLogger(JwtConfig.class);
    private static final int CLAVE_MIN_BYTES = 32;

    @Bean
    SecretKey claveJwt(@Value("${torneos.jwt.secret:}") String secreto) {
        byte[] bytes;
        if (secreto.isBlank()) {
            bytes = new byte[CLAVE_MIN_BYTES];
            new SecureRandom().nextBytes(bytes);
            LOG.warn("JWT_SECRET no esta configurada: se usa una clave aleatoria solo para esta ejecucion");
        } else {
            bytes = secreto.getBytes(StandardCharsets.UTF_8);
            if (bytes.length < CLAVE_MIN_BYTES) {
                throw new IllegalArgumentException("JWT_SECRET debe tener al menos " + CLAVE_MIN_BYTES + " bytes");
            }
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveJwt));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey claveJwt) {
        return NimbusJwtDecoder.withSecretKey(claveJwt).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
