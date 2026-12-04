package com.atlasos.atlas_os_backend.presentation.v1.empresa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record EmpresaAtualizacaoInput(
        @NotBlank(message = "Nome fantasia é obrigatório.")
        @Size(max = 155, message = "Nome fantasia deve ter no máximo 155 caracteres.")
        String nomeFantasia,

        @NotBlank(message = "CNPJ é obrigatório.")
        @Size(max = 18, message = "CNPJ inválido.")
        String cnpj,

        @Size(max = 20, message = "Telefone deve ter no máximo 20 caracteres.")
        String telefone,

        @Size(max = 500, message = "URL do logo deve ter no máximo 500 caracteres.")
        String logoUrl,

        @NotNull(message = "Status da assinatura é obrigatório.")
        Boolean statusAssinatura,

        @NotNull(message = "Data de validade da assinatura é obrigatória.")
        Instant validade
) {
}
