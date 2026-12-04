package com.atlasos.atlas_os_backend.presentation.v1.usuario;

import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioInput(
        @NotBlank(message = "Nome é obrigatório.")
        @Size(max = 155, message = "Nome deve ter no máximo 155 caracteres.")
        String nome,

        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres.")
        String email,

        @NotBlank(message = "Senha é obrigatória.")
        @Size(min = 8, max = 72, message = "Senha deve ter entre 8 e 72 caracteres.")
        String senha,

        @NotNull(message = "Perfil é obrigatório.")
        PerfilUsuario perfil,

        Long empresaId
) {
    @Override
    public String toString() {
        return "UsuarioInput[perfil=" + perfil + ", empresaId=" + empresaId + "]";
    }
}
