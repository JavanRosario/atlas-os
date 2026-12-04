package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import com.atlasos.atlas_os_backend.application.ordemservico.management.EmissaoOrdemServicoService;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoFiltro;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoQueryService;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoQueryService.OrdemServicoDetalheOutput;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoQueryService.OrdemServicoResumoOutput;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServico;
import com.atlasos.atlas_os_backend.infrastructure.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.SpringDocConfig;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(ApiBasePaths.ORDEM_SERVICO_ROOT)
@RequiredArgsConstructor
@CheckSecurity.Autenticado
@Tag(name = "Ordens de Serviço", description = "Emissão e consulta CQRS de Ordens de Serviço")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public class OrdemServicoController {

    private final EmissaoOrdemServicoService emissaoOrdemServicoService;
    private final OrdemServicoQueryService ordemServicoQueryService;

    @Operation(summary = "Listar ordens de serviço com filtro (CQRS)")
    @GetMapping
    public Page<OrdemServicoResumoOutput> listar(
            @ParameterObject OrdemServicoFiltro filtro,
            @ParameterObject Pageable pageable
    ) {
        return ordemServicoQueryService.listar(filtro, pageable);
    }

    @Operation(summary = "Consultar detalhe de uma ordem de serviço")
    @GetMapping("/{ordemServicoId}")
    public OrdemServicoDetalheOutput buscarDetalhe(@PathVariable Long ordemServicoId) {
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Emitir nova ordem de serviço")
    @PostMapping
    public ResponseEntity<OrdemServicoDetalheOutput> emitir(@Valid @RequestBody EmissaoOrdemServicoInput input) {
        OrdemServico os = emissaoOrdemServicoService.emitir(
                input.clienteId(),
                input.aparelhoId(),
                input.tecnicoId(),
                input.relatoCliente(),
                input.checklistEntrada() != null ? input.checklistEntrada().paraDominio() : null,
                input.previstaEntregaEm()
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(os.getId())
                .toUri();
        return ResponseEntity.created(location).body(ordemServicoQueryService.buscarDetalhe(os.getId()));
    }
}
