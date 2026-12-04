package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(name = "OrcamentoOrdemServicoInput", description = "Laudo técnico e valores do orçamento da OS")
public record OrcamentoOrdemServicoInput(
        @Schema(description = "Diagnóstico / laudo técnico do defeito", example = "Display OLED danificado; necessária troca do módulo frontal.")
        @NotBlank(message = "Laudo técnico é obrigatório.")
        @Size(max = 2000, message = "Laudo técnico deve ter no máximo 2000 caracteres.")
        String laudoTecnico,

        @Schema(description = "Valor da mão de obra em reais", example = "250.00")
        @NotNull(message = "Valor de mão de obra é obrigatório.")
        @DecimalMin(value = "0.00", message = "Valor de mão de obra não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "Valor de mão de obra inválido.")
        BigDecimal valorMaoDeObra,

        @Schema(description = "Valor de desconto aplicado em reais", example = "20.00")
        @DecimalMin(value = "0.00", message = "Desconto não pode ser negativo.")
        @Digits(integer = 8, fraction = 2, message = "Valor de desconto inválido.")
        BigDecimal valorDesconto
) {
}
