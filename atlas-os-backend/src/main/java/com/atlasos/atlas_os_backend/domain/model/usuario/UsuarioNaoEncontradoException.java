package com.atlasos.atlas_os_backend.domain.model.usuario;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;

public class UsuarioNaoEncontradoException extends EntidadeNaoEncontradaException {

    public UsuarioNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public UsuarioNaoEncontradoException(Long usuarioId) {
        this("Usuário não encontrado para o identificador informado.");
    }
}
