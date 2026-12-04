package com.atlasos.atlas_os_backend.api.v1.model;

import java.time.OffsetDateTime;

public record ClienteResumoModel(
        Long id,
        String nome,
        String cpfCnpj,
        String telefone,
        String email,
        String observacoes,
        EnderecoClienteModel endereco,
        Integer avaliacaoGeral,
        String observacaoAvaliacao,
        OffsetDateTime criadoEm
) {
    @Override
    public String toString() {
        return "ClienteResumoModel[id=" + id + "]";
    }
}
