package com.atlasos.atlas_os_backend.presentation.exceptionhandler;

import lombok.Getter;

import java.net.URI;

@Getter
public enum TipoProblema {

    CREDENCIAIS_INVALIDAS("/errors/credenciais-invalidas", "Credenciais inválidas"),
    NAO_AUTENTICADO("/errors/nao-autenticado", "Não autenticado"),
    TOKEN_INVALIDO("/errors/token-invalido", "Token inválido"),
    TOKEN_REDEFINICAO_INVALIDO("/errors/token-redefinicao-invalido", "Solicitação inválida"),
    ACESSO_NEGADO("/errors/acesso-negado", "Acesso negado"),
    ASSINATURA_IRREGULAR("/errors/assinatura-irregular", "Assinatura irregular"),
    RECURSO_NAO_ENCONTRADO("/errors/recurso-nao-encontrado", "Recurso não encontrado"),
    ENTIDADE_EM_USO("/errors/entidade-em-uso", "Entidade em uso"),
    REGRA_DE_NEGOCIO("/errors/regra-de-negocio", "Violação de regra de negócio"),
    CONFLITO_DE_DADOS("/errors/conflito-de-dados", "Conflito de dados"),
    CONFLITO_CONCORRENCIA("/errors/conflito-concorrencia", "Conflito de concorrência"),
    DADOS_INVALIDOS("/errors/dados-invalidos", "Dados inválidos"),
    MENSAGEM_INCOMPREENSIVEL("/errors/mensagem-incompreensivel", "Mensagem incompreensível"),
    PARAMETRO_INVALIDO("/errors/parametro-invalido", "Parâmetro inválido"),
    PARAMETRO_OBRIGATORIO_AUSENTE("/errors/parametro-obrigatorio-ausente", "Parâmetro obrigatório ausente"),
    ERRO_REQUISICAO("/errors/erro-requisicao", "Erro na requisição"),
    ERRO_INTERNO("/errors/erro-interno", "Erro interno do servidor");

    private final URI uri;
    private final String titulo;

    TipoProblema(String path, String titulo) {
        this.uri = URI.create(path);
        this.titulo = titulo;
    }
}
