package com.torneos.usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Emite tokens JWT firmados con el usuario y sus roles. */
@Service
public class JwtService {

    private static final String EMISOR = "gestor-de-torneos";

    private final JwtEncoder encoder;
    private final long minutosDeVigencia;

    public JwtService(JwtEncoder encoder, @Value("${torneos.jwt.expiracion-minutos:60}") long minutosDeVigencia) {
        this.encoder = encoder;
        this.minutosDeVigencia = minutosDeVigencia;
    }

    public String emitir(UserDetails usuario) {
        Instant ahora = Instant.now();
        List<String> roles = usuario.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutosDeVigencia, ChronoUnit.MINUTES))
                .subject(usuario.getUsername())
                .claim("roles", roles)
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }

    public long segundosDeVigencia() {
        return minutosDeVigencia * 60;
    }
}
