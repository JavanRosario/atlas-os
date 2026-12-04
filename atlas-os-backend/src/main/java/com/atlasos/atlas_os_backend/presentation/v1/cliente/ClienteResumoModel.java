package com.atlasos.atlas_os_backend.presentation.v1.cliente;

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
