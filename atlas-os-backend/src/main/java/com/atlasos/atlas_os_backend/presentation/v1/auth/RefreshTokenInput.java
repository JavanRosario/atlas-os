package com.atlasos.atlas_os_backend.presentation.v1.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenInput(
        @NotBlank(message = "Refresh token é obrigatório.")
        @Size(max = 2048, message = "Refresh token inválido.")
        String refreshToken
) {
    @Override
    public String toString() {
        return "RefreshTokenInput[refreshToken=[PROTECTED]]";
    }
}
