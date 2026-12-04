package com.atlasos.atlas_os_backend.presentation.v1.empresa;

import java.time.Instant;

public record EmpresaResumoModel(
        Long id,
        String nomeFantasia,
        String cnpj,
        String telefone,
        String logoUrl,
        boolean statusAssinatura,
        Instant validade
) {
}
