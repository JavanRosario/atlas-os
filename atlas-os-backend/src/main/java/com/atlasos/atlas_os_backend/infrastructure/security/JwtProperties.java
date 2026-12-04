package com.atlasos.atlas_os_backend.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ConfigurationProperties(prefix = "atlas.security.jwt")
public record JwtProperties(
        String issuer,
        String secretKey,
        Duration accessTokenExpiration,
        Duration refreshTokenExpiration,
        Duration resetTokenExpiration
) {
    private static final int TAMANHO_MINIMO_CHAVE_BYTES = 32;

    public JwtProperties {
        issuer = (issuer == null || issuer.isBlank()) ? "atlas-os-api" : issuer.trim();
        accessTokenExpiration = accessTokenExpiration == null ? Duration.ofMinutes(15) : accessTokenExpiration;
        refreshTokenExpiration = refreshTokenExpiration == null ? Duration.ofDays(7) : refreshTokenExpiration;
        resetTokenExpiration = resetTokenExpiration == null ? Duration.ofMinutes(30) : resetTokenExpiration;

        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException(
                    "Propriedade 'atlas.security.jwt.secret-key' (env ATLAS_JWT_SECRET) é obrigatória e não pode estar vazia.");
        }
        if (secretKey.getBytes(StandardCharsets.UTF_8).length < TAMANHO_MINIMO_CHAVE_BYTES) {
            throw new IllegalStateException(
                    "Propriedade 'atlas.security.jwt.secret-key' deve possuir no mínimo 32 bytes (256 bits) para assinatura HS256.");
        }
        if (accessTokenExpiration.isZero() || accessTokenExpiration.isNegative()) {
            throw new IllegalStateException("Expiração do access token deve ser positiva.");
        }
        if (refreshTokenExpiration.isZero() || refreshTokenExpiration.isNegative()) {
            throw new IllegalStateException("Expiração do refresh token deve ser positiva.");
        }
        if (resetTokenExpiration.isZero() || resetTokenExpiration.isNegative()) {
            throw new IllegalStateException("Expiração do token de redefinição deve ser positiva.");
        }
    }

    @Override
    public String toString() {
        return "JwtProperties[issuer=" + issuer
                + ", secretKey=[PROTECTED]"
                + ", accessTokenExpiration=" + accessTokenExpiration
                + ", refreshTokenExpiration=" + refreshTokenExpiration
                + ", resetTokenExpiration=" + resetTokenExpiration + "]";
    }
}
