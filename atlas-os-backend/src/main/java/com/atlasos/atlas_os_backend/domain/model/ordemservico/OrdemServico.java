package com.atlasos.atlas_os_backend.domain.model.ordemservico;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.cliente.Aparelho;
import com.atlasos.atlas_os_backend.domain.model.cliente.Cliente;
import com.atlasos.atlas_os_backend.domain.model.comum.IdGenerator;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "ordem_servico")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    @ToString.Include
    @Column(name = "cd_ordem_servico")
    private Long id;

    @ToString.Include
    @Column(name = "cd_codigo_publico", nullable = false, unique = true, length = 36, updatable = false)
    private String codigoPublico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aparelho_id", nullable = false)
    private Aparelho aparelho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id")
    private Usuario tecnico;

    @Enumerated(EnumType.STRING)
    @ToString.Include
    @Column(name = "nm_status", nullable = false, length = 30)
    private StatusOrdemServico status;

    @Column(name = "nm_relato_cliente", nullable = false, length = 1000)
    private String relatoCliente;

    @Column(name = "nm_laudo_tecnico", length = 2000)
    private String laudoTecnico;

    @Column(name = "vl_mao_de_obra", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMaoDeObra = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);

    @Column(name = "vl_pecas", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorPecas = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);

    @Column(name = "vl_desconto", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorDesconto = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);

    @Column(name = "vl_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);

    @Column(name = "nr_garantia_dias")
    private Integer garantiaDias;

    @Column(name = "dt_prevista_entrega")
    private OffsetDateTime previstaEntregaEm;

    @Column(name = "dt_conclusao")
    private OffsetDateTime concluidaEm;

    @Column(name = "dt_entrega")
    private OffsetDateTime entregueEm;

    @Embedded
    private ChecklistEntrada checklistEntrada = new ChecklistEntrada();

    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ocorridoEm ASC, id ASC")
    private List<HistoricoOrdemServico> historico = new ArrayList<>();

    @Version
    @Column(name = "nr_versao", nullable = false)
    private Long versao;

    @CreatedDate
    @Column(name = "dt_criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @LastModifiedDate
    @Column(name = "dt_atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @CreatedBy
    @Column(name = "nm_criado_por", length = 100, updatable = false)
    private String criadoPor;

    @LastModifiedBy
    @Column(name = "nm_atualizado_por", length = 100)
    private String atualizadoPor;

    public static OrdemServico abrir(
            Empresa empresa,
            Cliente cliente,
            Aparelho aparelho,
            Usuario tecnico,
            String relatoCliente,
            ChecklistEntrada checklistEntrada,
            OffsetDateTime previstaEntregaEm,
            String responsavel,
            OffsetDateTime agoraUtc
    ) {
        OrdemServico os = new OrdemServico();
        os.codigoPublico = IdGenerator.gerarUuidV7().toString();
        os.empresa = Objects.requireNonNull(empresa, "Empresa é obrigatória.");
        os.cliente = Objects.requireNonNull(cliente, "Cliente é obrigatório.");
        os.aparelho = Objects.requireNonNull(aparelho, "Aparelho é obrigatório.");
        os.tecnico = tecnico;
        if (relatoCliente == null || relatoCliente.isBlank()) {
            throw new NegocioException("Relato do cliente é obrigatório.");
        }
        os.relatoCliente = relatoCliente.strip();
        os.checklistEntrada = checklistEntrada != null ? checklistEntrada : new ChecklistEntrada();
        os.previstaEntregaEm = previstaEntregaEm;
        os.status = StatusOrdemServico.ABERTA;
        os.recalcularTotal();
        os.historico.add(HistoricoOrdemServico.registrar(
                os, null, StatusOrdemServico.ABERTA, "Ordem de serviço aberta.", responsavel, agoraUtc));
        return os;
    }

    public void iniciarAnalise(String responsavel, OffsetDateTime agoraUtc) {
        alterarStatus(StatusOrdemServico.EM_ANALISE, "Análise técnica iniciada.", responsavel, agoraUtc);
    }

    public void aguardarAprovacao(String laudo, BigDecimal maoDeObra, BigDecimal desconto, String responsavel, OffsetDateTime agoraUtc) {
        validarTransicao(StatusOrdemServico.AGUARDANDO_APROVACAO);
        BigDecimal maoDeObraNormalizada = normalizarValor(maoDeObra);
        BigDecimal descontoNormalizado = normalizarValor(desconto);
        validarTotalComDesconto(maoDeObraNormalizada, normalizarValor(this.valorPecas), descontoNormalizado);
        this.laudoTecnico = laudo != null ? laudo.strip() : null;
        this.valorMaoDeObra = maoDeObraNormalizada;
        this.valorDesconto = descontoNormalizado;
        recalcularTotal();
        alterarStatus(StatusOrdemServico.AGUARDANDO_APROVACAO, "Orçamento enviado para aprovação.", responsavel, agoraUtc);
    }

    public void aprovar(String responsavel, OffsetDateTime agoraUtc) {
        alterarStatus(StatusOrdemServico.APROVADA, "Orçamento aprovado.", responsavel, agoraUtc);
    }

    public void iniciarReparo(String responsavel, OffsetDateTime agoraUtc) {
        alterarStatus(StatusOrdemServico.EM_REPARO, "Reparo iniciado.", responsavel, agoraUtc);
    }

    public void concluir(Integer garantiaDias, String responsavel, OffsetDateTime agoraUtc) {
        validarTransicao(StatusOrdemServico.CONCLUIDA);
        if (garantiaDias != null && garantiaDias < 0) {
            throw new NegocioException("Garantia não pode ser negativa.");
        }
        this.garantiaDias = garantiaDias;
        this.concluidaEm = agoraUtc;
        alterarStatus(StatusOrdemServico.CONCLUIDA, "Reparo concluído.", responsavel, agoraUtc);
    }

    public void entregar(String responsavel, OffsetDateTime agoraUtc) {
        validarTransicao(StatusOrdemServico.ENTREGUE);
        this.entregueEm = agoraUtc;
        alterarStatus(StatusOrdemServico.ENTREGUE, "Aparelho entregue ao cliente.", responsavel, agoraUtc);
    }

    public void cancelar(String motivo, String responsavel, OffsetDateTime agoraUtc) {
        alterarStatus(StatusOrdemServico.CANCELADA,
                motivo != null && !motivo.isBlank() ? motivo.strip() : "Ordem de serviço cancelada.",
                responsavel, agoraUtc);
    }

    public List<HistoricoOrdemServico> getHistorico() {
        return List.copyOf(historico);
    }

    public OffsetDateTime calcularGarantiaAte() {
        if (this.garantiaDias == null || this.garantiaDias <= 0) {
            return null;
        }
        OffsetDateTime referencia = this.entregueEm != null ? this.entregueEm : this.concluidaEm;
        return referencia != null ? referencia.plusDays(this.garantiaDias) : null;
    }

    public void recalcularTotal() {
        BigDecimal bruto = normalizarValor(valorMaoDeObra).add(normalizarValor(valorPecas));
        BigDecimal desconto = normalizarValor(valorDesconto);
        validarTotalComDesconto(normalizarValor(valorMaoDeObra), normalizarValor(valorPecas), desconto);
        this.valorTotal = bruto.subtract(desconto).setScale(2, RoundingMode.HALF_EVEN);
    }

    private void validarTotalComDesconto(BigDecimal maoDeObra, BigDecimal pecas, BigDecimal desconto) {
        if (desconto.compareTo(maoDeObra.add(pecas)) > 0) {
            throw new NegocioException("Desconto não pode ser maior que o valor total dos serviços e peças.");
        }
    }

    private void validarTransicao(StatusOrdemServico novoStatus) {
        if (this.status.naoPodeAlterarPara(novoStatus)) {
            throw new NegocioException(String.format(
                    "Status da ordem de serviço não pode ser alterado de '%s' para '%s'.",
                    this.status.getDescricao(), novoStatus.getDescricao()));
        }
    }

    private void alterarStatus(StatusOrdemServico novoStatus, String observacao, String responsavel, OffsetDateTime agoraUtc) {
        validarTransicao(novoStatus);
        StatusOrdemServico anterior = this.status;
        this.status = novoStatus;
        this.historico.add(HistoricoOrdemServico.registrar(
                this, anterior, novoStatus, observacao, responsavel, agoraUtc));
    }

    private BigDecimal normalizarValor(BigDecimal valor) {
        if (valor == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_EVEN);
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new NegocioException("Valores monetários da ordem de serviço não podem ser negativos.");
        }
        return valor.setScale(2, RoundingMode.HALF_EVEN);
    }
}
