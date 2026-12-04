package com.atlasos.atlas_os_backend.domain.model.ordemservico;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "historico_ordem_servico")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class HistoricoOrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    @Column(name = "cd_historico_os")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @Enumerated(EnumType.STRING)
    @Column(name = "nm_status_anterior", length = 30)
    private StatusOrdemServico statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "nm_status_novo", nullable = false, length = 30)
    private StatusOrdemServico statusNovo;

    @Column(name = "nm_observacao", length = 500)
    private String observacao;

    @Column(name = "nm_responsavel", length = 100)
    private String responsavel;

    @Column(name = "dt_ocorrido_em", nullable = false)
    private OffsetDateTime ocorridoEm;

    public static HistoricoOrdemServico registrar(
            OrdemServico ordemServico,
            StatusOrdemServico statusAnterior,
            StatusOrdemServico statusNovo,
            String observacao,
            String responsavel,
            OffsetDateTime ocorridoEm
    ) {
        HistoricoOrdemServico historico = new HistoricoOrdemServico();
        historico.ordemServico = Objects.requireNonNull(ordemServico, "Ordem de serviço é obrigatória.");
        historico.statusAnterior = statusAnterior;
        historico.statusNovo = Objects.requireNonNull(statusNovo, "Novo status é obrigatório.");
        historico.observacao = observacao;
        historico.responsavel = responsavel;
        historico.ocorridoEm = Objects.requireNonNull(ocorridoEm, "Data da ocorrência é obrigatória.");
        return historico;
    }
}
