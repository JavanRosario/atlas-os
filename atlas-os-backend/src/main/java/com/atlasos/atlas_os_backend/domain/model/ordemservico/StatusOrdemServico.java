package com.atlasos.atlas_os_backend.domain.model.ordemservico;

import java.util.EnumSet;
import java.util.Set;

public enum StatusOrdemServico {

    ABERTA("Aberta"),
    EM_ANALISE("Em análise"),
    AGUARDANDO_APROVACAO("Aguardando aprovação"),
    APROVADA("Aprovada"),
    EM_REPARO("Em reparo"),
    CONCLUIDA("Concluída"),
    ENTREGUE("Entregue"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusOrdemServico(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean podeAlterarPara(StatusOrdemServico novoStatus) {
        if (novoStatus == null || novoStatus == this) {
            return false;
        }
        return proximosPermitidos().contains(novoStatus);
    }

    public boolean naoPodeAlterarPara(StatusOrdemServico novoStatus) {
        return !podeAlterarPara(novoStatus);
    }

    private Set<StatusOrdemServico> proximosPermitidos() {
        return switch (this) {
            case ABERTA -> EnumSet.of(EM_ANALISE, CANCELADA);
            case EM_ANALISE -> EnumSet.of(AGUARDANDO_APROVACAO, APROVADA, EM_REPARO, CANCELADA);
            case AGUARDANDO_APROVACAO -> EnumSet.of(APROVADA, CANCELADA);
            case APROVADA -> EnumSet.of(EM_REPARO, CANCELADA);
            case EM_REPARO -> EnumSet.of(CONCLUIDA, CANCELADA);
            case CONCLUIDA -> EnumSet.of(ENTREGUE);
            case ENTREGUE, CANCELADA -> EnumSet.noneOf(StatusOrdemServico.class);
        };
    }
}
