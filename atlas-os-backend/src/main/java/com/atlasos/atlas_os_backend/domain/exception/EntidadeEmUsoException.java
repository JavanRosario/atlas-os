package com.atlasos.atlas_os_backend.domain.exception;

public class EntidadeEmUsoException extends NegocioException {

    public EntidadeEmUsoException(String mensagem) {
        super(mensagem);
    }

    public EntidadeEmUsoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
