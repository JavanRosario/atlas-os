package com.atlasos.atlas_os_backend.presentation.v1.auth;

import com.atlasos.atlas_os_backend.application.auth.management.AutenticacaoService.ResultadoAutenticacao;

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
