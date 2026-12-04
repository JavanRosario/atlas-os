package com.atlasos.atlas_os_backend.api.v1.model.input;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

@Schema(name = "ReprovacaoOrcamentoPublicoInput", description = "Motivo opcional informado pelo cliente ao reprovar o orçamento")
public record ReprovacaoOrcamentoPublicoInput(
        @Schema(description = "Motivo da reprovação (opcional)", example = "Valor acima do orçamento previsto.")
        @Size(max = 450, message = "Motivo deve ter no máximo 450 caracteres.")
        String motivo
) {
}
