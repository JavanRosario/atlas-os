package com.atlasos.atlas_os_backend.presentation.v1.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "LoginInput", description = "Credenciais de acesso para autenticação JWT")
public record LoginInput(
        @Schema(description = "E-mail corporativo do usuário", example = "gerente@atlasos.com")
        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres.")
        String email,

        @Schema(description = "Senha de acesso", example = "Gerente@123", format = "password")
        @NotBlank(message = "Senha é obrigatória.")
        @Size(max = 72, message = "Senha deve ter no máximo 72 caracteres.")
        String senha
) {
    @Override
    public String toString() {
        return "LoginInput[email=" + email + ", senha=[PROTECTED]]";
    }
}
