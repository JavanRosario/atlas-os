package com.atlasos.atlas_os_backend.domain.exception;

public class TokenInvalidoException extends RuntimeException {

    private final boolean autenticacao;

    public TokenInvalidoException(String mensagem, boolean autenticacao) {
        super(mensagem);
        this.autenticacao = autenticacao;
    }

    public static TokenInvalidoException refreshInvalido() {
        return new TokenInvalidoException("Token de atualização inválido ou expirado.", true);
    }

    public static TokenInvalidoException redefinicaoInvalido() {
        return new TokenInvalidoException("Token de redefinição de senha inválido, expirado ou já utilizado.", false);
    }

    public boolean isAutenticacao() {
        return autenticacao;
    }
}
