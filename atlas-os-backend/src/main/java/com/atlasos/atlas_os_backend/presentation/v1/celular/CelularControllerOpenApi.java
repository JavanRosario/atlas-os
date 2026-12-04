package com.atlasos.atlas_os_backend.presentation.v1.celular;

import com.atlasos.atlas_os_backend.application.celular.query.CelularFiltro;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.SpringDocConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.PageableParameter;
import com.atlasos.atlas_os_backend.infrastructure.springdoc.SpringDocConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;

import java.util.List;

@Tag(name = "Celulares", description = "Consulta ao catálogo técnico de smartphones e aparelhos")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface CelularControllerOpenApi {

    @Operation(
            summary = "Lista celulares por fabricante",
            description = "Retorna todos os celulares do fabricante informado (correspondência exata), ordenados pela data de lançamento em ordem crescente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de celulares retornada com sucesso"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parâmetro obrigatório 'fabricante' ausente ou inválido",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(ref = "#/components/schemas/ProblemDetail")
                    )
            )
    })
    List<CelularDto> listar(
            @Parameter(description = "Nome exato do fabricante do aparelho", example = "Apple", required = true)
            String fabricante
    );

    @Operation(
            summary = "Busca um celular por ID",
            description = "Retorna os detalhes técnicos completos de um celular cadastrado a partir do seu identificador único."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Celular encontrado"),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID do celular inválido",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(ref = "#/components/schemas/ProblemDetail")
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Celular não encontrado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(ref = "#/components/schemas/ProblemDetail")
                    )
            )
    })
    CelularDto buscarPorId(
            @Parameter(description = "Identificador único do celular", example = "1", required = true)
            Long id
    );

    @PageableParameter
    @Operation(
            summary = "Pesquisa celulares paginados por filtro",
            description = "Retorna uma página de celulares filtrada opcionalmente pelo fabricante (busca parcial sem distinção entre maiúsculas e minúsculas)."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de celulares retornada com sucesso"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Parâmetros de paginação ou filtro inválidos",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(ref = "#/components/schemas/ProblemDetail")
                    )
            )
    })
    Page<CelularDto> buscarPaginado(
            @Parameter(hidden = true) Pageable pageable,
            @ParameterObject CelularFiltro filtro
    );
}
