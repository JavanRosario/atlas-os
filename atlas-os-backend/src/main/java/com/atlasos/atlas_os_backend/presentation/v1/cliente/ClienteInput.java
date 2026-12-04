package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteInput(
        @NotBlank(message = "Nome do cliente é obrigatório.")
        @Size(max = 155, message = "Nome deve ter no máximo 155 caracteres.")
        String nome,

        @Size(max = 18, message = "CPF/CNPJ inválido.")
        String cpfCnpj,

        @NotBlank(message = "Telefone é obrigatório.")
        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres.")
        String telefone,

        @Email(message = "E-mail inválido.")
        @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres.")
        String email,

        @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres.")
        String observacoes
) {
    @Override
    public String toString() {
        return "ClienteInput[protegido]";
    }
}
