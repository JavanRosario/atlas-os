package com.atlasos.atlas_os_backend.domain.exception;

/**
 * Exceção abstrata para recursos inexistentes; especialize por agregado
 * para manter mensagens de domínio explícitas no mapeamento HTTP 404.
 */
public abstract class EntidadeNaoEncontradaException extends NegocioException {

    protected EntidadeNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
