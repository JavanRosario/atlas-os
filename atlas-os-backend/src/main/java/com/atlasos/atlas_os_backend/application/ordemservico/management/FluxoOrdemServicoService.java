package com.atlasos.atlas_os_backend.application.ordemservico.management;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServicoNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class FluxoOrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final SecurityChecks securityChecks;
    private final Clock clock;

    @Transactional
    public OrdemServico iniciarAnalise(Long ordemServicoId) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.iniciarAnalise(responsavelAtual(), agoraUtc());
        return os;
    }

    @Transactional
    public OrdemServico registrarOrcamento(
            Long ordemServicoId,
            String laudoTecnico,
            BigDecimal valorMaoDeObra,
            BigDecimal valorDesconto
    ) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.aguardarAprovacao(laudoTecnico, valorMaoDeObra, valorDesconto, responsavelAtual(), agoraUtc());
        return os;
    }

    @Transactional
    public OrdemServico aprovar(Long ordemServicoId) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.aprovar(responsavelAtual(), agoraUtc());
        return os;
    }

    @Transactional
    public OrdemServico iniciarReparo(Long ordemServicoId) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.iniciarReparo(responsavelAtual(), agoraUtc());
        return os;
    }

    @Transactional
    public OrdemServico concluir(Long ordemServicoId, Integer garantiaDias) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.concluir(garantiaDias, responsavelAtual(), agoraUtc());
        return os;
    }

    @Transactional
    public OrdemServico entregar(Long ordemServicoId) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.entregar(responsavelAtual(), agoraUtc());
        return os;
    }

    @Transactional
    public OrdemServico cancelar(Long ordemServicoId, String motivo) {
        OrdemServico os = buscarDaEmpresaOuFalhar(ordemServicoId);
        os.cancelar(motivo, responsavelAtual(), agoraUtc());
        return os;
    }

    private OrdemServico buscarDaEmpresaOuFalhar(Long ordemServicoId) {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Transição de OS exige usuário vinculado a uma empresa.");
        }
        return ordemServicoRepository.findByIdAndEmpresaId(ordemServicoId, empresaId)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(ordemServicoId));
    }

    private String responsavelAtual() {
        return securityChecks.getUsuarioId() != null
                ? String.valueOf(securityChecks.getUsuarioId())
                : "sistema";
    }

    private OffsetDateTime agoraUtc() {
        return OffsetDateTime.now(clock)
                .withOffsetSameInstant(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.MILLIS);
    }
}
