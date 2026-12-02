package com.bancoestudio.infrastructure.security;

import com.bancoestudio.domain.model.TokenGenerado;
import com.bancoestudio.domain.model.Usuario;
import com.bancoestudio.domain.port.out.TokenProviderPort;
import com.bancoestudio.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

/**
 * Adaptador de salida que emite y valida JWT firmados con HMAC-SHA (jjwt 0.12).
 */
@Component
public class JwtTokenProvider implements TokenProviderPort {

    private static final int MINIMO_BYTES_SECRETO = 32;

    private final SecretKey clave;
    private final JwtProperties propiedades;

    public JwtTokenProvider(JwtProperties propiedades) {
        byte[] bytes = propiedades.secret() == null ? new byte[0] : propiedades.secret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < MINIMO_BYTES_SECRETO) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos " + MINIMO_BYTES_SECRETO + " caracteres");
        }
        this.clave = Keys.hmacShaKeyFor(bytes);
        this.propiedades = propiedades;
    }

    @Override
    public TokenGenerado generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        Instant expiracion = ahora.plus(Duration.ofMinutes(propiedades.expirationMinutes()));
        String token = Jwts.builder()
                .issuer(propiedades.issuer())
                .subject(String.valueOf(usuario.getId()))
                .claim("email", usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(expiracion))
                .signWith(clave)
                .compact();
        return new TokenGenerado(token, expiracion);
    }

    /** Devuelve el id del usuario si el token es auténtico, no expiró y fue emitido por esta app. */
    public Optional<Long> validarYObtenerUsuarioId(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(propiedades.issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(Long.valueOf(claims.getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
