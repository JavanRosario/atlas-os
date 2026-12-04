package com.atlasos.atlas_os_backend.domain.exception;

import com.atlasos.atlas_os_backend.domain.model.Empresa;


public class EmpresaNaoEncontradaException extends EntidadeNaoEncontradaException {

    public EmpresaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }

    public EmpresaNaoEncontradaException(Long empresaId) {
        this("Empresa não encontrada para o identificador informado.");
    }
}
