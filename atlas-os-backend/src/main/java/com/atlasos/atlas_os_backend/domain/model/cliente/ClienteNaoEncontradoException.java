package com.atlasos.atlas_os_backend.domain.model.cliente;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;

public class ClienteNaoEncontradoException extends EntidadeNaoEncontradaException {

    public ClienteNaoEncontradoException(Long clienteId) {
        super("Cliente não encontrado para o identificador informado.");
    }
}
