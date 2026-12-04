package com.atlasos.atlas_os_backend.domain.model.empresa;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;

public class EmpresaNaoEncontradaException extends EntidadeNaoEncontradaException {

    public EmpresaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }

    public EmpresaNaoEncontradaException(Long empresaId) {
        this("Empresa não encontrada para o identificador informado.");
    }
}
