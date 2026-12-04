package com.atlasos.atlas_os_backend.application.ordemservico.query;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.ChecklistEntrada;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServicoNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServicoRepository;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.StatusOrdemServico;
import com.atlasos.atlas_os_backend.infrastructure.persistence.ordemservico.OrdemServicoSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrdemServicoQueryService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final SecurityChecks securityChecks;

    public Page<OrdemServicoResumoOutput> listar(OrdemServicoFiltro filtro, Pageable pageable) {
        Long empresaId = exigirEmpresa();
        return ordemServicoRepository
                .findAll(OrdemServicoSpecification.porEmpresaEFiltro(empresaId, filtro), pageable)
                .map(this::paraResumo);
    }

    public OrdemServicoDetalheOutput buscarDetalhe(Long ordemServicoId) {
        Long empresaId = exigirEmpresa();
        OrdemServico os = ordemServicoRepository.findByIdAndEmpresaId(ordemServicoId, empresaId)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(ordemServicoId));
        return paraDetalhe(os);
    }

    private OrdemServicoResumoOutput paraResumo(OrdemServico os) {
        return new OrdemServicoResumoOutput(
                os.getId(),
                os.getCodigoPublico(),
                os.getStatus(),
                os.getCliente().getId(),
                os.getCliente().getNome(),
                os.getAparelho().getId(),
                os.getAparelho().getMarca() + " " + os.getAparelho().getModelo(),
                os.getTecnico() != null ? os.getTecnico().getId() : null,
                os.getTecnico() != null ? os.getTecnico().getNome() : null,
                os.getValorTotal(),
                os.getPrevistaEntregaEm(),
                os.getCriadoEm()
        );
    }

    private OrdemServicoDetalheOutput paraDetalhe(OrdemServico os) {
        List<HistoricoItemOutput> historico = os.getHistorico().stream()
                .map(h -> new HistoricoItemOutput(
                        h.getId(),
                        h.getStatusAnterior(),
                        h.getStatusNovo(),
                        h.getObservacao(),
                        h.getResponsavel(),
                        h.getOcorridoEm()
                ))
                .toList();

        return new OrdemServicoDetalheOutput(
                os.getId(),
                os.getCodigoPublico(),
                os.getStatus(),
                os.getCliente().getId(),
                os.getCliente().getNome(),
                os.getAparelho().getId(),
                os.getAparelho().getMarca(),
                os.getAparelho().getModelo(),
                os.getTecnico() != null ? os.getTecnico().getId() : null,
                os.getTecnico() != null ? os.getTecnico().getNome() : null,
                os.getRelatoCliente(),
                os.getLaudoTecnico(),
                os.getValorMaoDeObra(),
                os.getValorPecas(),
                os.getValorDesconto(),
                os.getValorTotal(),
                os.getGarantiaDias(),
                os.calcularGarantiaAte(),
                os.getConcluidaEm(),
                os.getEntregueEm(),
                paraChecklistOutput(os.getChecklistEntrada()),
                os.getPrevistaEntregaEm(),
                os.getCriadoEm(),
                historico
        );
    }

    private ChecklistEntradaOutput paraChecklistOutput(ChecklistEntrada checklist) {
        if (checklist == null) {
            return new ChecklistEntradaOutput(false, false, false, false, null);
        }
        return new ChecklistEntradaOutput(
                checklist.isLiga(),
                checklist.isTelaQuebrada(),
                checklist.isCarregadorIncluso(),
                checklist.isChipIncluso(),
                checklist.getObservacoesChecklist()
        );
    }

    private Long exigirEmpresa() {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Consulta de OS exige usuário vinculado a uma empresa.");
        }
        return empresaId;
    }

    public record OrdemServicoResumoOutput(
            Long id,
            String codigoPublico,
            StatusOrdemServico status,
            Long clienteId,
            String nomeCliente,
            Long aparelhoId,
            String descricaoAparelho,
            Long tecnicoId,
            String nomeTecnico,
            BigDecimal valorTotal,
            OffsetDateTime previstaEntregaEm,
            OffsetDateTime criadoEm
    ) {
        @Override
        public String toString() {
            return "OrdemServicoResumoOutput[id=" + id + ", codigoPublico=" + codigoPublico + ", status=" + status + "]";
        }
    }

    public record ChecklistEntradaOutput(
            boolean liga,
            boolean telaQuebrada,
            boolean carregadorIncluso,
            boolean chipIncluso,
            String observacoesChecklist
    ) {
    }

    public record HistoricoItemOutput(
            Long id,
            StatusOrdemServico statusAnterior,
            StatusOrdemServico statusNovo,
            String observacao,
            String responsavel,
            OffsetDateTime ocorridoEm
    ) {
    }

    public record OrdemServicoDetalheOutput(
            Long id,
            String codigoPublico,
            StatusOrdemServico status,
            Long clienteId,
            String nomeCliente,
            Long aparelhoId,
            String marcaAparelho,
            String modeloAparelho,
            Long tecnicoId,
            String nomeTecnico,
            String relatoCliente,
            String laudoTecnico,
            BigDecimal valorMaoDeObra,
            BigDecimal valorPecas,
            BigDecimal valorDesconto,
            BigDecimal valorTotal,
            Integer garantiaDias,
            OffsetDateTime garantiaAte,
            OffsetDateTime concluidaEm,
            OffsetDateTime entregueEm,
            ChecklistEntradaOutput checklistEntrada,
            OffsetDateTime previstaEntregaEm,
            OffsetDateTime criadoEm,
            List<HistoricoItemOutput> historico
    ) {
        @Override
        public String toString() {
            return "OrdemServicoDetalheOutput[id=" + id + ", codigoPublico=" + codigoPublico + ", status=" + status + "]";
        }
    }
}
