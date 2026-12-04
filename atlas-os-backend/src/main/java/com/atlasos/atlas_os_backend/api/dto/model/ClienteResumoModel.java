package com.atlasos.atlas_os_backend.api.dto.model;

import java.time.OffsetDateTime;

public record ClienteResumoModel(
        Long id,
        String nome,
        String cpfCnpj,
        String telefone,
        String email,
        String observacoes,
        OffsetDateTime criadoEm
) {
    @Override
    public String toString() {
        return "ClienteResumoModel[id=" + id + "]";
    }
}
