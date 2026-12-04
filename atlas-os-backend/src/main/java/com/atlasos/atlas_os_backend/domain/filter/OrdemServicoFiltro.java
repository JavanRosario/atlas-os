package com.atlasos.atlas_os_backend.domain.filter;

import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;

public record OrdemServicoFiltro(
        StatusOrdemServico status,
        Long clienteId,
        Long tecnicoId,
        String codigoPublico
) {
}
