package com.atlasos.atlas_os_backend.domain.model.celular;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;

public class CelularNaoEncontradoException extends EntidadeNaoEncontradaException {

    public CelularNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public CelularNaoEncontradoException(Long celularId) {
        this("Não existe um cadastro de Celular com o código: %d".formatted(celularId));
    }
}
