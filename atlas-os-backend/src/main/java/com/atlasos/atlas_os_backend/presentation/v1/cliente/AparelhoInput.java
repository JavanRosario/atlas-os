package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AparelhoInput(
        @NotNull(message = "Cliente é obrigatório.")
        Long clienteId,

        Long celularId,

        @Size(max = 100, message = "Marca deve ter no máximo 100 caracteres.")
        String marca,

        @Size(max = 155, message = "Modelo deve ter no máximo 155 caracteres.")
        String modelo,

        @Size(max = 30, message = "IMEI deve ter no máximo 30 caracteres.")
        String imei,

        @Size(max = 60, message = "Número de série deve ter no máximo 60 caracteres.")
        String numeroSerie,

        @Size(max = 50, message = "Cor deve ter no máximo 50 caracteres.")
        String cor,

        @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres.")
        String observacoes
) {
    @Override
    public String toString() {
        return "AparelhoInput[protegido]";
    }
}
