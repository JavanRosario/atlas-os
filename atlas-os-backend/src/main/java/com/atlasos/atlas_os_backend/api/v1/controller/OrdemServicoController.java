package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.domain.filter.OrdemServicoFiltro;
import com.atlasos.atlas_os_backend.api.v1.model.input.CancelamentoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.ConclusaoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.EmissaoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.OrcamentoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.openapi.OrdemServicoControllerOpenApi;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.service.EmissaoOrdemServicoService;
import com.atlasos.atlas_os_backend.domain.service.FluxoOrdemServicoService;
import com.atlasos.atlas_os_backend.domain.service.OrdemServicoQueryService;
import com.atlasos.atlas_os_backend.domain.service.OrdemServicoQueryService.OrdemServicoDetalheOutput;
import com.atlasos.atlas_os_backend.domain.service.OrdemServicoQueryService.OrdemServicoResumoOutput;
import com.atlasos.atlas_os_backend.infrastructure.service.GeradorPdfOrdemServicoService;
import com.atlasos.atlas_os_backend.infrastructure.service.GeradorPdfOrdemServicoService.TipoDocumentoOs;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
public class OrdemServicoController implements OrdemServicoControllerOpenApi {

    private final EmissaoOrdemServicoService emissaoOrdemServicoService;
    private final FluxoOrdemServicoService fluxoOrdemServicoService;
    private final OrdemServicoQueryService ordemServicoQueryService;
    private final GeradorPdfOrdemServicoService geradorPdfOrdemServicoService;

    @Override
    @GetMapping
    public Page<OrdemServicoResumoOutput> listar(OrdemServicoFiltro filtro, Pageable pageable) {
        return ordemServicoQueryService.listar(filtro, pageable);
    }

    @Override
    @GetMapping("/{ordemServicoId}")
    public OrdemServicoDetalheOutput buscarDetalhe(@PathVariable Long ordemServicoId) {
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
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

    @Override
    @PutMapping("/{ordemServicoId}/analise")
    public OrdemServicoDetalheOutput iniciarAnalise(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.iniciarAnalise(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
    @PutMapping("/{ordemServicoId}/orcamento")
    public OrdemServicoDetalheOutput registrarOrcamento(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody OrcamentoOrdemServicoInput input
    ) {
        fluxoOrdemServicoService.registrarOrcamento(
                ordemServicoId, input.laudoTecnico(), input.valorMaoDeObra(), input.valorDesconto());
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
    @PutMapping("/{ordemServicoId}/aprovacao")
    public OrdemServicoDetalheOutput aprovar(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.aprovar(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
    @PutMapping("/{ordemServicoId}/reparo")
    public OrdemServicoDetalheOutput iniciarReparo(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.iniciarReparo(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
    @PutMapping("/{ordemServicoId}/conclusao")
    public OrdemServicoDetalheOutput concluir(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody(required = false) ConclusaoOrdemServicoInput input
    ) {
        Integer garantiaDias = input != null ? input.garantiaDias() : null;
        fluxoOrdemServicoService.concluir(ordemServicoId, garantiaDias);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
    @PutMapping("/{ordemServicoId}/entrega")
    public OrdemServicoDetalheOutput entregar(@PathVariable Long ordemServicoId) {
        fluxoOrdemServicoService.entregar(ordemServicoId);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
    @PutMapping("/{ordemServicoId}/cancelamento")
    public OrdemServicoDetalheOutput cancelar(
            @PathVariable Long ordemServicoId,
            @Valid @RequestBody(required = false) CancelamentoOrdemServicoInput input
    ) {
        String motivo = input != null ? input.motivo() : null;
        fluxoOrdemServicoService.cancelar(ordemServicoId, motivo);
        return ordemServicoQueryService.buscarDetalhe(ordemServicoId);
    }

    @Override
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
