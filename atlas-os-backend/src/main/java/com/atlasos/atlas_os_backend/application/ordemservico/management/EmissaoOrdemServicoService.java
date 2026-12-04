package com.atlasos.atlas_os_backend.application.ordemservico.management;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.cliente.Aparelho;
import com.atlasos.atlas_os_backend.domain.model.cliente.AparelhoNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.cliente.AparelhoRepository;
import com.atlasos.atlas_os_backend.domain.model.cliente.Cliente;
import com.atlasos.atlas_os_backend.domain.model.cliente.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.cliente.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.ChecklistEntrada;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServicoRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class EmissaoOrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final ClienteRepository clienteRepository;
    private final AparelhoRepository aparelhoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SecurityChecks securityChecks;
    private final Clock clock;

    @Transactional
    public OrdemServico emitir(
            Long clienteId,
            Long aparelhoId,
            Long tecnicoId,
            String relatoCliente,
            ChecklistEntrada checklistEntrada,
            OffsetDateTime previstaEntregaEm
    ) {
        Long empresaId = exigirEmpresa();
        Cliente cliente = clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)
                .orElseThrow(() -> new ClienteNaoEncontradoException(clienteId));

        Aparelho aparelho = aparelhoRepository.findByIdAndEmpresaId(aparelhoId, empresaId)
                .orElseThrow(() -> new AparelhoNaoEncontradoException(aparelhoId));

        if (!aparelho.getCliente().getId().equals(cliente.getId())) {
            throw new NegocioException("O aparelho informado não pertence ao cliente selecionado.");
        }

        Usuario tecnico = null;
        if (tecnicoId != null) {
            tecnico = usuarioRepository.findByIdAndEmpresaId(tecnicoId, empresaId)
                    .orElseThrow(() -> new UsuarioNaoEncontradoException(tecnicoId));
        }

        String responsavel = securityChecks.getUsuarioId() != null
                ? String.valueOf(securityChecks.getUsuarioId())
                : "sistema";
        OffsetDateTime agoraUtc = OffsetDateTime.now(clock)
                .withOffsetSameInstant(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.MILLIS);

        OrdemServico os = OrdemServico.abrir(
                cliente.getEmpresa(),
                cliente,
                aparelho,
                tecnico,
                relatoCliente,
                checklistEntrada,
                previstaEntregaEm,
                responsavel,
                agoraUtc
        );

        return ordemServicoRepository.save(os);
    }

    private Long exigirEmpresa() {
        Long empresaId = securityChecks.getEmpresaId();
        if (empresaId == null) {
            throw new AccessDeniedException("Emissão de OS exige usuário vinculado a uma empresa.");
        }
        return empresaId;
    }
}
