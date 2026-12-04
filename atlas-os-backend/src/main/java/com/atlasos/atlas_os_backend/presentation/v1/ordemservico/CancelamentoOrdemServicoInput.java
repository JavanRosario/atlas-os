package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(name = "CancelamentoOrdemServicoInput", description = "Motivo opcional para cancelamento da OS")
public record CancelamentoOrdemServicoInput(
        @Schema(description = "Motivo do cancelamento", example = "Cliente optou por não aprovar o orçamento.")
        @Size(max = 500, message = "Motivo deve ter no máximo 500 caracteres.")
        String motivo
) {
}
