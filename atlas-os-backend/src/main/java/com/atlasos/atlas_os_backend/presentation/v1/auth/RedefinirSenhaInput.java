package com.atlasos.atlas_os_backend.presentation.v1.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaInput(
        @NotBlank(message = "Token é obrigatório.")
        @Size(max = 128, message = "Token inválido.")
        String token,

        @NotBlank(message = "Nova senha é obrigatória.")
        @Size(min = 8, max = 72, message = "Nova senha deve ter entre 8 e 72 caracteres.")
        String novaSenha
) {
    @Override
    public String toString() {
        return "RedefinirSenhaInput[token=[PROTECTED], novaSenha=[PROTECTED]]";
    }
}
