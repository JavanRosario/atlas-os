package com.atlasos.atlas_os_backend.domain.exception;

import com.atlasos.atlas_os_backend.domain.model.Cliente;


public class ClienteNaoEncontradoException extends EntidadeNaoEncontradaException {

    public ClienteNaoEncontradoException(Long clienteId) {
        super("Cliente não encontrado para o identificador informado.");
    }
}
