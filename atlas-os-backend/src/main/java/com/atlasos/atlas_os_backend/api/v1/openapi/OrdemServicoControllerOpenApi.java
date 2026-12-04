package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.domain.filter.OrdemServicoFiltro;
import com.atlasos.atlas_os_backend.api.v1.model.input.CancelamentoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.ConclusaoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.EmissaoOrdemServicoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.OrcamentoOrdemServicoInput;
import com.atlasos.atlas_os_backend.core.springdoc.PageableParameter;
import com.atlasos.atlas_os_backend.core.springdoc.SpringDocConfig;
import com.atlasos.atlas_os_backend.domain.service.OrdemServicoQueryService.OrdemServicoDetalheOutput;
import com.atlasos.atlas_os_backend.domain.service.OrdemServicoQueryService.OrdemServicoResumoOutput;
import com.atlasos.atlas_os_backend.infrastructure.service.GeradorPdfOrdemServicoService.TipoDocumentoOs;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Ordens de Serviço", description = "Emissão, ciclo de vida, consulta paginada e geração de PDF com QR Code")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface OrdemServicoControllerOpenApi {

    @PageableParameter
    @Operation(summary = "Listar ordens de serviço com filtros")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de ordens de serviço retornada"),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    Page<OrdemServicoResumoOutput> listar(
            @ParameterObject OrdemServicoFiltro filtro,
            @Parameter(hidden = true) Pageable pageable
    );

    @Operation(summary = "Consultar detalhe completo de uma ordem de serviço")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalhe da OS retornado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Ordem de serviço não encontrada na empresa")
    })
    OrdemServicoDetalheOutput buscarDetalhe(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId
    );

    @Operation(summary = "Emitir nova ordem de serviço")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Ordem de serviço emitida com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Cliente, aparelho ou técnico não encontrado")
    })
    ResponseEntity<OrdemServicoDetalheOutput> emitir(EmissaoOrdemServicoInput input);

    @Operation(summary = "Iniciar análise técnica da OS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OS movida para EM_ANALISE"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    OrdemServicoDetalheOutput iniciarAnalise(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId
    );

    @Operation(summary = "Registrar diagnóstico/orçamento e enviar para aprovação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orçamento registrado e OS movida para AGUARDANDO_APROVACAO"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição ou valores inválidos")
    })
    OrdemServicoDetalheOutput registrarOrcamento(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId,
            OrcamentoOrdemServicoInput input
    );

    @Operation(summary = "Aprovar orçamento da OS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OS movida para APROVADA"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    OrdemServicoDetalheOutput aprovar(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId
    );

    @Operation(summary = "Iniciar reparo da OS")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OS movida para EM_REPARO"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    OrdemServicoDetalheOutput iniciarReparo(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId
    );

    @Operation(summary = "Concluir reparo e registrar prazo de garantia")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OS movida para CONCLUIDA com garantia calculada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    OrdemServicoDetalheOutput concluir(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId,
            ConclusaoOrdemServicoInput input
    );

    @Operation(summary = "Registrar entrega do aparelho ao cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OS movida para ENTREGUE"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    OrdemServicoDetalheOutput entregar(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId
    );

    @Operation(summary = "Cancelar ordem de serviço")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OS cancelada com sucesso"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada"),
            @ApiResponse(responseCode = "422", description = "Transição de status inválida")
    })
    OrdemServicoDetalheOutput cancelar(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId,
            CancelamentoOrdemServicoInput input
    );

    @Operation(summary = "Gerar PDF da OS (Comprovante de Entrada ou Termo de Garantia com QR Code)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "PDF gerado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "OS não encontrada na empresa"),
            @ApiResponse(responseCode = "422", description = "Termo de garantia indisponível para o status atual da OS")
    })
    ResponseEntity<byte[]> gerarPdf(
            @Parameter(description = "ID da ordem de serviço", example = "1", required = true)
            Long ordemServicoId,
            @Parameter(description = "Tipo do documento (ENTRADA ou GARANTIA)", example = "ENTRADA")
            TipoDocumentoOs tipo
    );
}
