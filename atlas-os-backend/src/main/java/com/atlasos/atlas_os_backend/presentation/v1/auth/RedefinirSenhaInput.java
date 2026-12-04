package com.atlasos.atlas_os_backend.presentation.v1.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "RedefinirSenhaInput", description = "Redefinição de senha com token temporário")
public record RedefinirSenhaInput(
        @Schema(description = "Token de uso único enviado ao usuário", example = "token-recebido-por-email")
        @NotBlank(message = "Token é obrigatório.")
        @Size(max = 128, message = "Token inválido.")
        String token,

        @Schema(description = "Nova senha (mínimo 8 caracteres)", example = "NovaSenha@123", format = "password")
        @NotBlank(message = "Nova senha é obrigatória.")
        @Size(min = 8, max = 72, message = "Nova senha deve ter entre 8 e 72 caracteres.")
        String novaSenha
) {
    @Override
    public String toString() {
        return "RedefinirSenhaInput[token=[PROTECTED], novaSenha=[PROTECTED]]";
    }
}
