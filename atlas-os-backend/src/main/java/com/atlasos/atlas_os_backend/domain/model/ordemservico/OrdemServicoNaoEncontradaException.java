package com.atlasos.atlas_os_backend.domain.model.ordemservico;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;

public class OrdemServicoNaoEncontradaException extends EntidadeNaoEncontradaException {

    public OrdemServicoNaoEncontradaException(Long ordemServicoId) {
        super("Ordem de serviço não encontrada para o identificador informado.");
    }
}
