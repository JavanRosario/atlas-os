package com.atlasos.atlas_os_backend.presentation.v1.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "RefreshTokenInput", description = "Payload para renovação do Access Token")
public record RefreshTokenInput(
        @Schema(description = "Refresh token JWT retornado no login", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        @NotBlank(message = "Refresh token é obrigatório.")
        @Size(max = 2048, message = "Refresh token inválido.")
        String refreshToken
) {
    @Override
    public String toString() {
        return "RefreshTokenInput[refreshToken=[PROTECTED]]";
    }
}
