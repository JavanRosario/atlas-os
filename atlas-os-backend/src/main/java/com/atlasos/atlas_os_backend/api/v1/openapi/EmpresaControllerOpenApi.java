package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.input.EmpresaAtualizacaoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.EmpresaCadastroInput;
import com.atlasos.atlas_os_backend.api.v1.model.EmpresaResumoModel;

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

@Tag(name = "Empresas", description = "Gestão SaaS de empresas (tenants) e onboarding pelo SUPER_ADMIN")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface EmpresaControllerOpenApi {

    @PageableParameter
    @Operation(summary = "Listar empresas", description = "Lista todas as assistências cadastradas (exclusivo SUPER_ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de empresas retornada"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    Page<EmpresaResumoModel> listar(@Parameter(hidden = true) Pageable pageable);

    @Operation(summary = "Buscar empresa por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empresa encontrada"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Empresa não encontrada")
    })
    EmpresaResumoModel buscarPorId(
            @Parameter(description = "ID da empresa", example = "1", required = true)
            Long empresaId
    );

    @Operation(summary = "Cadastrar empresa com gerente inicial", description = "Cria empresa e usuário GERENTE atomicamente na mesma transação (exclusivo SUPER_ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Empresa e gerente criados com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "422", description = "CNPJ ou e-mail do gerente já cadastrado")
    })
    ResponseEntity<EmpresaResumoModel> cadastrar(EmpresaCadastroInput input);

    @Operation(summary = "Atualizar empresa")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Empresa atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Empresa não encontrada"),
            @ApiResponse(responseCode = "422", description = "CNPJ duplicado")
    })
    EmpresaResumoModel atualizar(
            @Parameter(description = "ID da empresa", example = "1", required = true)
            Long empresaId,
            EmpresaAtualizacaoInput input
    );
}
