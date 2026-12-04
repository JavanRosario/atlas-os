package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.input.ClienteInput;
import com.atlasos.atlas_os_backend.api.v1.model.ClienteResumoModel;
import com.atlasos.atlas_os_backend.core.springdoc.PageableParameter;
import com.atlasos.atlas_os_backend.core.springdoc.SpringDocConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Clientes", description = "CRUD paginado e busca de clientes isolados por empresa")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface ClienteControllerOpenApi {

    @PageableParameter
    @Operation(summary = "Listar ou buscar clientes da empresa", description = "Retorna clientes da empresa autenticada com filtro opcional por nome, CPF/CNPJ ou telefone.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de clientes retornada"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    Page<ClienteResumoModel> listar(
            @Parameter(description = "Termo de busca (nome, CPF/CNPJ ou telefone)", example = "Maria")
            String termo,
            @Parameter(hidden = true) Pageable pageable
    );

    @Operation(summary = "Buscar cliente por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado na empresa")
    })
    ClienteResumoModel buscarPorId(
            @Parameter(description = "ID do cliente", example = "1", required = true)
            Long clienteId
    );

    @Operation(summary = "Cadastrar cliente na empresa")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "422", description = "CPF/CNPJ inválido ou já cadastrado na empresa")
    })
    ResponseEntity<ClienteResumoModel> cadastrar(ClienteInput input);

    @Operation(summary = "Atualizar cliente da empresa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado na empresa"),
            @ApiResponse(responseCode = "422", description = "CPF/CNPJ inválido ou duplicado")
    })
    ClienteResumoModel atualizar(
            @Parameter(description = "ID do cliente", example = "1", required = true)
            Long clienteId,
            ClienteInput input
    );
}
