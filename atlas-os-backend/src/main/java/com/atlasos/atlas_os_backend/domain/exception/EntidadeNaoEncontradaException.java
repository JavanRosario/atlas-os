package com.atlasos.atlas_os_backend.domain.exception;

public abstract class EntidadeNaoEncontradaException extends NegocioException {

    protected EntidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
