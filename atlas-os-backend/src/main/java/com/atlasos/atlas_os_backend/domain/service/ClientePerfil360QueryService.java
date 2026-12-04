package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.api.v1.mapper.ClienteMapper;
import com.atlasos.atlas_os_backend.api.v1.model.ClientePerfil360Model;
import com.atlasos.atlas_os_backend.api.v1.model.ClientePerfil360Model.OrdemServicoHistoricoClienteModel;
import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import com.atlasos.atlas_os_backend.domain.repository.AparelhoRepository;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.repository.OrdemServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientePerfil360QueryService {

    private static final Set<StatusOrdemServico> STATUS_REPAROS_CONCLUIDOS =
            EnumSet.of(StatusOrdemServico.CONCLUIDA, StatusOrdemServico.ENTREGUE);

    private final ClienteRepository clienteRepository;
    private final AparelhoRepository aparelhoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final ClienteMapper clienteMapper;
    private final SecurityChecks securityChecks;

    public ClientePerfil360Model buscarPerfil360(Long clienteId) {
        Long empresaId = exigirEmpresa();
        Cliente cliente = clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));

        long totalAparelhos = aparelhoRepository.countByClienteIdAndEmpresaId(clienteId, empresaId);
        long totalOrdens = ordemServicoRepository.countByClienteIdAndEmpresaId(clienteId, empresaId);
        long totalReparosConcluidos = ordemServicoRepository.countByClienteIdAndEmpresaIdAndStatusIn(
                clienteId, empresaId, STATUS_REPAROS_CONCLUIDOS);
        BigDecimal valorTotalGasto = ordemServicoRepository.somarValorTotalPorClienteEmpresaEStatus(
                clienteId, empresaId, STATUS_REPAROS_CONCLUIDOS);

        List<OrdemServicoHistoricoClienteModel> historicoOs = ordemServicoRepository
                .findTop50ByClienteIdAndEmpresaIdOrderByCriadoEmDesc(clienteId, empresaId)
                .stream()
                .map(this::paraHistoricoItem)
                .toList();

        return new ClientePerfil360Model(
                clienteMapper.paraResumoModel(cliente),
                totalAparelhos,
                totalOrdens,
                totalReparosConcluidos,
                valorTotalGasto != null ? valorTotalGasto : BigDecimal.ZERO,
                historicoOs
        );
    }

    private OrdemServicoHistoricoClienteModel paraHistoricoItem(OrdemServico os) {
        String descricaoAparelho = os.getAparelho() != null
                ? (os.getAparelho().getMarca() + " " + os.getAparelho().getModelo()).trim()
                : "";
        return new OrdemServicoHistoricoClienteModel(
                os.getId(),
                os.getCodigoPublico(),
                os.getStatus(),
                descricaoAparelho,
                os.getValorTotal(),
                os.getCriadoEm(),
                os.getConcluidaEm(),
                os.getEntregueEm()
        );
    }

    private Long exigirEmpresa() {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Consulta de perfil 360° exige usuário vinculado a uma empresa.");
        }
        return empresaId;
    }
}
