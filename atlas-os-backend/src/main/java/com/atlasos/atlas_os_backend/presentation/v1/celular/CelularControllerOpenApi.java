package com.atlasos.atlas_os_backend.presentation.v1.celular;

import com.atlasos.atlas_os_backend.application.celular.query.CelularFiltro;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.SpringDocConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Tag(name = "Celulares", description = "Consulta de catálogo de aparelhos celulares")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface CelularControllerOpenApi {

    @Operation(summary = "Listar celulares por fabricante", description = "Retorna os celulares filtrados pelo nome do fabricante.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Parâmetro fabricante ausente ou inválido"),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    List<CelularDto> listar(
            @Parameter(description = "Nome do fabricante", example = "Samsung", required = true)
            String fabricante
    );

    @Operation(summary = "Buscar celular por ID", description = "Retorna os detalhes de um celular pelo identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Celular encontrado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Celular não encontrado")
    })
    CelularDto buscarPorId(
            @Parameter(description = "ID do celular", example = "1", required = true)
            Long id
    );

    @Operation(summary = "Pesquisar celulares paginados", description = "Retorna página de celulares aplicando filtros dinâmicos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    Page<CelularDto> buscarPaginado(Pageable pageable, CelularFiltro filtro);
}
