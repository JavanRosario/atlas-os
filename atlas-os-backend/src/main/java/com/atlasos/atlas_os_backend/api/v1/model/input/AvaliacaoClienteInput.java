package com.atlasos.atlas_os_backend.api.v1.model.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

@Schema(name = "AvaliacaoClienteInput", description = "Avaliação geral (1 a 5 estrelas) e observação interna sobre o cliente")
public record AvaliacaoClienteInput(
        @Schema(description = "Nota de avaliação interna de 1 a 5 estrelas (nulo para limpar)", example = "5")
        @Min(value = 1, message = "A avaliação geral deve ser no mínimo 1 estrela.")
        @Max(value = 5, message = "A avaliação geral deve ser no máximo 5 estrelas.")
        Integer avaliacaoGeral,

        @Schema(description = "Observação interna da assistência sobre o relacionamento com o cliente", example = "Cliente recorrente, aprova rápido pelo WhatsApp")
        @Size(max = 500, message = "A observação de avaliação deve ter no máximo 500 caracteres.")
        String observacaoAvaliacao
) {
    @Override
    public String toString() {
        return "AvaliacaoClienteInput[avaliacaoGeral=" + avaliacaoGeral + "]";
    }
}
