package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.OrdemServicoPublicaModel;
import com.atlasos.atlas_os_backend.api.v1.model.input.ReprovacaoOrcamentoPublicoInput;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Portal Público da OS", description = "Acompanhamento público sanitizado (LGPD) e aprovação/reprovação online do orçamento")
public interface PortalOrdemServicoControllerOpenApi {

    @Operation(
            summary = "Acompanhar OS por código público (UUID)",
            description = "Endpoint público sem autenticação. Retorna apenas dados sanitizados em conformidade com a LGPD."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dados públicos da OS retornados"),
            @ApiResponse(responseCode = "404", description = "Ordem de serviço não encontrada")
    })
    ResponseEntity<OrdemServicoPublicaModel> consultar(
            @Parameter(description = "Código público UUID da OS", example = "01950000-0000-7000-8000-000000000001", required = true)
            String codigoPublico
    );

    @Operation(
            summary = "Aprovar orçamento online",
            description = "Aprova o orçamento da OS quando estiver em status AGUARDANDO_APROVACAO."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orçamento aprovado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Ordem de serviço não encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de concorrência ao atualizar a OS"),
            @ApiResponse(responseCode = "422", description = "OS não está aguardando aprovação")
    })
    ResponseEntity<OrdemServicoPublicaModel> aprovarOrcamento(
            @Parameter(description = "Código público UUID da OS", required = true)
            String codigoPublico
    );

    @Operation(
            summary = "Reprovar orçamento online",
            description = "Reprova o orçamento da OS quando estiver em status AGUARDANDO_APROVACAO, cancelando a ordem."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orçamento reprovado e OS cancelada"),
            @ApiResponse(responseCode = "400", description = "Motivo excede o limite de caracteres"),
            @ApiResponse(responseCode = "404", description = "Ordem de serviço não encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de concorrência ao atualizar a OS"),
            @ApiResponse(responseCode = "422", description = "OS não está aguardando aprovação")
    })
    ResponseEntity<OrdemServicoPublicaModel> reprovarOrcamento(
            @Parameter(description = "Código público UUID da OS", required = true)
            String codigoPublico,
            ReprovacaoOrcamentoPublicoInput input
    );
}
