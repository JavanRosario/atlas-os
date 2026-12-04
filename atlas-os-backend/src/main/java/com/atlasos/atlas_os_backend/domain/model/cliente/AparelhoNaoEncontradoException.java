package com.atlasos.atlas_os_backend.domain.model.cliente;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;

public class AparelhoNaoEncontradoException extends EntidadeNaoEncontradaException {

    public AparelhoNaoEncontradoException(Long aparelhoId) {
        super("Aparelho não encontrado para o identificador informado.");
    }
}
