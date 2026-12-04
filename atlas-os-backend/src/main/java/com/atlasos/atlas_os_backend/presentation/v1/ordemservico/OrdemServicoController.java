package com.atlasos.atlas_os_backend.presentation.v1.ordemservico;

import com.atlasos.atlas_os_backend.application.ordemservico.management.EmissaoOrdemServicoService;
import com.atlasos.atlas_os_backend.application.ordemservico.management.FluxoOrdemServicoService;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoFiltro;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoQueryService;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoQueryService.OrdemServicoDetalheOutput;
import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoQueryService.OrdemServicoResumoOutput;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServico;
import com.atlasos.atlas_os_backend.infrastructure.relatorio.GeradorPdfOrdemServicoService;
import com.atlasos.atlas_os_backend.infrastructure.relatorio.GeradorPdfOrdemServicoService.TipoDocumentoOs;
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
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Locale;

@RestController
@RequestMapping(ApiBasePaths.ORDEM_SERVICO_ROOT)
@RequiredArgsConstructor
@CheckSecurity.Autenticado
@Tag(name = "Ordens de Serviço", description = "Emissão, ciclo de vida, consulta CQRS e PDF (OpenPDF + QR Code) de Ordens de Serviço")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public class OrdemServicoController {

    private final EmissaoOrdemServicoService emissaoOrdemServicoService;
    private final FluxoOrdemServicoService fluxoOrdemServicoService;
    private final OrdemServicoQueryService ordemServicoQueryService;
    private final GeradorPdfOrdemServicoService geradorPdfOrdemServicoService;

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

    @Operation(summary = "Iniciar análise técnica da OS")
    @PutMapping("/{ordemServicoId}/analise")
    public OrdemServicoDetalheOutput iniciarAnalise(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.iniciarAnalise(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Registrar diagnóstico/orçamento e enviar para aprovação")
    @PutMapping("/{ordemServicoId}/orcamento")
    public OrdemServicoDetalheOutput registrarOrcamento(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody OrcamentoOrdemServicoInput input
    ) {
        fluxoOrdemServicoService.registrarOrcamento(
                ordemServicoId, input.laudoTecnico(), input.valorMaoDeObra(), input.valorDesconto());
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Aprovar orçamento da OS")
    @PutMapping("/{ordemServicoId}/aprovacao")
    public OrdemServicoDetalheOutput aprovar(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.aprovar(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Iniciar reparo da OS")
    @PutMapping("/{ordemServicoId}/reparo")
    public OrdemServicoDetalheOutput iniciarReparo(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.iniciarReparo(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Concluir reparo e registrar prazo de garantia")
    @PutMapping("/{ordemServicoId}/conclusao")
    public OrdemServicoDetalheOutput concluir(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody(required = false) ConclusaoOrdemServicoInput input
    ) {
        Integer garantiaDias = input != null ? input.garantiaDias() : null;
        fluxoOrdemServicoService.concluir(ordemServicoId, garantiaDias);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Registrar entrega do aparelho ao cliente")
    @PutMapping("/{ordemServicoId}/entrega")
    public OrdemServicoDetalheOutput entregar(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.entregar(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Cancelar ordem de serviço")
    @PutMapping("/{ordemServicoId}/cancelamento")
    public OrdemServicoDetalheOutput cancelar(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody(required = false) CancelamentoOrdemServicoInput input
    ) {
        String motivo = input != null ? input.motivo() : null;
        fluxoOrdemServicoService.cancelar(ordemServicoId, motivo);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Operation(summary = "Gerar PDF da OS (Comprovante de Entrada ou Termo de Garantia com QR Code)")
    @GetMapping(value = "/{ordemServicoId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> gerarPdf(
            @PathVariable Long ordemServicoId,
            @RequestParam(defaultValue = "ENTRADA") TipoDocumentoOs tipo
    ) {
        byte[] pdf = geradorPdfOrdemServicoService.gerarPdf(ordemServicoId, tipo);
        String nomeArquivo = "os-" + ordemServicoId + "-" + tipo.name().toLowerCase(Locale.ROOT) + ".pdf";
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(nomeArquivo).build().toString())
                .body(pdf);
    }
}
