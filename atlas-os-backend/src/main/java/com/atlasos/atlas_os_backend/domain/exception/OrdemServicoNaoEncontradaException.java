package com.atlasos.atlas_os_backend.domain.exception;


public class OrdemServicoNaoEncontradaException extends EntidadeNaoEncontradaException {

    public OrdemServicoNaoEncontradaException(String mensagem) {
        super(mensagem);
    }

    public OrdemServicoNaoEncontradaException(Long ordemServicoId) {
        super("Ordem de serviço não encontrada para o identificador informado.");
    }
}
