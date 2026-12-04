package com.atlasos.atlas_os_backend.api.v1.model;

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
