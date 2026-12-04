package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.api.v1.model.OrdemServicoPublicaModel;
import com.atlasos.atlas_os_backend.api.v1.model.input.ReprovacaoOrcamentoPublicoInput;
import com.atlasos.atlas_os_backend.api.v1.openapi.PortalOrdemServicoControllerOpenApi;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.service.PortalOrdemServicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT)
@RequiredArgsConstructor
public class PortalOrdemServicoController implements PortalOrdemServicoControllerOpenApi {

    private final PortalOrdemServicoService portalOrdemServicoService;

    @Override
    @GetMapping("/{codigoPublico}")
    public ResponseEntity<OrdemServicoPublicaModel> consultar(@PathVariable String codigoPublico) {
        OrdemServico os = portalOrdemServicoService.consultarPorCodigoPublico(codigoPublico);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(OrdemServicoPublicaModel.de(os));
    }

    @Override
    @PostMapping("/{codigoPublico}/aprovar")
    public ResponseEntity<OrdemServicoPublicaModel> aprovarOrcamento(@PathVariable String codigoPublico) {
        OrdemServico os = portalOrdemServicoService.aprovarOrcamento(codigoPublico);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(OrdemServicoPublicaModel.de(os));
    }

    @Override
    @PostMapping("/{codigoPublico}/reprovar")
    public ResponseEntity<OrdemServicoPublicaModel> reprovarOrcamento(
            @PathVariable String codigoPublico,
            @Valid @RequestBody(required = false) ReprovacaoOrcamentoPublicoInput input
    ) {
        String motivo = input != null ? input.motivo() : null;
        OrdemServico os = portalOrdemServicoService.reprovarOrcamento(codigoPublico, motivo);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(OrdemServicoPublicaModel.de(os));
    }
}
