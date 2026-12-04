package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.exception.OrdemServicoNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import com.atlasos.atlas_os_backend.domain.repository.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortalOrdemServicoService {

    private static final String RESPONSAVEL_PORTAL = "Cliente (Portal Público)";

    private final OrdemServicoRepository ordemServicoRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public OrdemServico consultarPorCodigoPublico(String codigoPublico) {
        String codigoValido = validarUuidOuFalhar(codigoPublico);
        OrdemServico os = buscarOuFalhar(codigoValido);
        log.info("Consulta pública de OS: osId={} status={}", os.getId(), os.getStatus());
        return os;
    }

    @Transactional
    public OrdemServico aprovarOrcamento(String codigoPublico) {
        String codigoValido = validarUuidOuFalhar(codigoPublico);
        OrdemServico os = buscarOuFalhar(codigoValido);
        if (os.getStatus() != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new NegocioException("Esta ordem de serviço não está aguardando aprovação de orçamento.");
        }
        os.aprovar(RESPONSAVEL_PORTAL, agoraUtc());
        log.info("Orçamento aprovado via portal público: osId={} empresaId={}",
                os.getId(), os.getEmpresa().getId());
        return os;
    }

    @Transactional
    public OrdemServico reprovarOrcamento(String codigoPublico, String motivo) {
        String codigoValido = validarUuidOuFalhar(codigoPublico);
        OrdemServico os = buscarOuFalhar(codigoValido);
        if (os.getStatus() != StatusOrdemServico.AGUARDANDO_APROVACAO) {
            throw new NegocioException("Esta ordem de serviço não está aguardando aprovação de orçamento.");
        }
        String observacao = (motivo != null && !motivo.isBlank())
                ? "Orçamento reprovado pelo cliente: " + motivo.strip()
                : "Orçamento reprovado pelo cliente via portal público.";
        os.cancelar(observacao, RESPONSAVEL_PORTAL, agoraUtc());
        log.warn("Orçamento reprovado via portal público: osId={} empresaId={}",
                os.getId(), os.getEmpresa().getId());
        return os;
    }

    private OrdemServico buscarOuFalhar(String codigoPublico) {
        return ordemServicoRepository.findDetalhadaByCodigoPublico(codigoPublico)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException("Ordem de serviço não encontrada."));
    }

    private String validarUuidOuFalhar(String codigoPublico) {
        if (codigoPublico == null || codigoPublico.isBlank()) {
            throw new OrdemServicoNaoEncontradaException("Ordem de serviço não encontrada.");
        }
        try {
            return UUID.fromString(codigoPublico.strip()).toString();
        } catch (IllegalArgumentException ex) {
            throw new OrdemServicoNaoEncontradaException("Ordem de serviço não encontrada.");
        }
    }

    private OffsetDateTime agoraUtc() {
        return OffsetDateTime.now(clock)
                .withOffsetSameInstant(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.MILLIS);
    }
}
