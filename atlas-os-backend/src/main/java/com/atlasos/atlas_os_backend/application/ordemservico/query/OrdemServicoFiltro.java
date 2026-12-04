package com.atlasos.atlas_os_backend.application.ordemservico.query;

import com.atlasos.atlas_os_backend.domain.model.ordemservico.StatusOrdemServico;

public record OrdemServicoFiltro(
        StatusOrdemServico status,
        Long clienteId,
        Long tecnicoId,
        String codigoPublico
) {
}
