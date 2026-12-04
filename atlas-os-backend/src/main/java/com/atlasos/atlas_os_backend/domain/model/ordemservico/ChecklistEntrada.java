package com.atlasos.atlas_os_backend.domain.model.ordemservico;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChecklistEntrada {

    @Column(name = "bo_liga", nullable = false)
    private boolean liga;

    @Column(name = "bo_tela_quebrada", nullable = false)
    private boolean telaQuebrada;

    @Column(name = "bo_carregador_incluso", nullable = false)
    private boolean carregadorIncluso;

    @Column(name = "bo_chip_incluso", nullable = false)
    private boolean chipIncluso;

    @Column(name = "nm_observacoes_checklist", length = 500)
    private String observacoesChecklist;
}
