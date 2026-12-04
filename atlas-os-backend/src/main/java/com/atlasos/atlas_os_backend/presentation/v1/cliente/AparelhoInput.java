package com.atlasos.atlas_os_backend.presentation.v1.cliente;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(name = "AparelhoInput", description = "Dados para cadastro de aparelho vinculado ao cliente")
public record AparelhoInput(
        @Schema(description = "ID do cliente dono do aparelho", example = "1")
        @NotNull(message = "Cliente é obrigatório.")
        Long clienteId,

        @Schema(description = "ID do modelo no catálogo global de celulares (opcional)", example = "1")
        Long celularId,

        @Schema(description = "Marca do aparelho (preenchida automaticamente se celularId for informado)", example = "Apple")
        @Size(max = 100, message = "Marca deve ter no máximo 100 caracteres.")
        String marca,

        @Schema(description = "Modelo do aparelho (preenchido automaticamente se celularId for informado)", example = "iPhone 15 Pro Max")
        @Size(max = 155, message = "Modelo deve ter no máximo 155 caracteres.")
        String modelo,

        @Schema(description = "IMEI do aparelho", example = "356938035643809")
        @Size(max = 30, message = "IMEI deve ter no máximo 30 caracteres.")
        String imei,

        @Schema(description = "Número de série", example = "C02ZN123MD6T")
        @Size(max = 60, message = "Número de série deve ter no máximo 60 caracteres.")
        String numeroSerie,

        @Schema(description = "Cor do aparelho", example = "Titânio Natural")
        @Size(max = 50, message = "Cor deve ter no máximo 50 caracteres.")
        String cor,

        @Schema(description = "Observações sobre o aparelho", example = "Pequeno risco na lateral")
        @Size(max = 500, message = "Observações devem ter no máximo 500 caracteres.")
        String observacoes
) {
    @Override
    public String toString() {
        return "AparelhoInput[protegido]";
    }
}
