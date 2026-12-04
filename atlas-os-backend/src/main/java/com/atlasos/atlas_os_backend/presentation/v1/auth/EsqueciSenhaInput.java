package com.atlasos.atlas_os_backend.presentation.v1.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(name = "EsqueciSenhaInput", description = "Solicitação de redefinição de senha")
public record EsqueciSenhaInput(
        @Schema(description = "E-mail cadastrado do usuário", example = "gerente@atlasos.com")
        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres.")
        String email
) {
}
