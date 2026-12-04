package com.atlasos.atlas_os_backend.api.dto.model;

import com.atlasos.atlas_os_backend.domain.service.AutenticacaoService.ResultadoAutenticacao;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn
) {
    public static TokenResponse de(ResultadoAutenticacao resultado) {
        return new TokenResponse(
                resultado.accessToken(),
                resultado.refreshToken(),
                resultado.tokenType(),
                resultado.expiresIn()
        );
    }

    @Override
    public String toString() {
        return "TokenResponse[accessToken=[PROTECTED], refreshToken=[PROTECTED], tokenType="
                + tokenType + ", expiresIn=" + expiresIn + "]";
    }
}
