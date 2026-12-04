package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(name = "ConclusaoOrdemServicoInput", description = "Dados para conclusão do reparo da OS")
public record ConclusaoOrdemServicoInput(
        @Schema(description = "Prazo de garantia do serviço em dias", example = "90")
        @Min(value = 0, message = "Garantia não pode ser negativa.")
        @Max(value = 3650, message = "Garantia máxima permitida é de 3650 dias.")
        Integer garantiaDias
) {
}
