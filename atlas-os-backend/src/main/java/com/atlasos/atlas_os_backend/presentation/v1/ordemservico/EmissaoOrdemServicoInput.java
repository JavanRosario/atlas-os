package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

public record EmissaoOrdemServicoInput(
        @NotNull(message = "Cliente é obrigatório.")
        Long clienteId,

        @NotNull(message = "Aparelho é obrigatório.")
        Long aparelhoId,

        Long tecnicoId,

        @NotBlank(message = "Relato do cliente é obrigatório.")
        @Size(max = 1000, message = "Relato do cliente deve ter no máximo 1000 caracteres.")
        String relatoCliente,

        @Valid
        ChecklistEntradaInput checklistEntrada,

        OffsetDateTime previstaEntregaEm
) {
    @Override
    public String toString() {
        return "EmissaoOrdemServicoInput[clienteId=" + clienteId + ", aparelhoId=" + aparelhoId + "]";
    }
}
