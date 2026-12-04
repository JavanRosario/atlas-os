package com.atlasos.atlas_os_backend.infrastructure.security;

import com.atlasos.atlas_os_backend.domain.exception.TokenInvalidoException;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtTokenService {

    public static final String CLAIM_EMPRESA_ID = "empresa_id";
    public static final String CLAIM_AUTHORITIES = "authorities";
    public static final String CLAIM_TOKEN_TYPE = "token_type";
    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder refreshJwtDecoder;
    private final JwtProperties jwtProperties;
    private final Clock clock;

    public JwtTokenService(
            JwtEncoder jwtEncoder,
            @Qualifier("refreshJwtDecoder") JwtDecoder refreshJwtDecoder,
            JwtProperties jwtProperties,
            Clock clock
    ) {
        this.jwtEncoder = jwtEncoder;
        this.refreshJwtDecoder = refreshJwtDecoder;
        this.jwtProperties = jwtProperties;
        this.clock = clock;
    }

    public String gerarAccessToken(Usuario usuario) {
        Instant agora = Instant.now(clock);
        Instant expiraEm = agora.plus(jwtProperties.accessTokenExpiration());

        List<String> authorities = usuario.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .subject(String.valueOf(usuario.getId()))
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TOKEN_TYPE, TIPO_ACCESS)
                .claim(CLAIM_AUTHORITIES, authorities);

        if (usuario.getEmpresa() != null && usuario.getEmpresa().getId() != null) {
            claimsBuilder.claim(CLAIM_EMPRESA_ID, usuario.getEmpresa().getId());
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claimsBuilder.build())).getTokenValue();
    }

    public String gerarRefreshToken(Usuario usuario) {
        Instant agora = Instant.now(clock);
        Instant expiraEm = agora.plus(jwtProperties.refreshTokenExpiration());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .subject(String.valueOf(usuario.getId()))
                .id(UUID.randomUUID().toString())
                .claim(CLAIM_TOKEN_TYPE, TIPO_REFRESH)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public Long validarRefreshTokenEExtrairUsuarioId(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw TokenInvalidoException.refreshInvalido();
        }
        try {
            Jwt jwt = refreshJwtDecoder.decode(refreshToken);
            String tipo = jwt.getClaimAsString(CLAIM_TOKEN_TYPE);
            if (!TIPO_REFRESH.equals(tipo)) {
                throw TokenInvalidoException.refreshInvalido();
            }
            return Long.parseLong(jwt.getSubject());
        } catch (JwtException | NumberFormatException e) {
            throw TokenInvalidoException.refreshInvalido();
        }
    }

    public long getAccessTokenExpirationSegundos() {
        return jwtProperties.accessTokenExpiration().toSeconds();
    }
}
