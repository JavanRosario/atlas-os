package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.input.AlteracaoSenhaInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.UsuarioAtualizacaoInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.UsuarioInput;
import com.atlasos.atlas_os_backend.api.v1.model.UsuarioResumoModel;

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

@Tag(name = "Usuários", description = "Gestão de usuários da empresa e alteração da própria senha")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface UsuarioControllerOpenApi {

    @PageableParameter
    @Operation(summary = "Listar usuários da empresa", description = "Lista os usuários vinculados à empresa do gerente autenticado (ou todos para SUPER_ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de usuários retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    Page<UsuarioResumoModel> listar(@Parameter(hidden = true) Pageable pageable);

    @Operation(summary = "Buscar usuário por ID", description = "Consulta um usuário da própria empresa pelo identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    UsuarioResumoModel buscarPorId(
            @Parameter(description = "ID do usuário", example = "1", required = true)
            Long usuarioId
    );

    @Operation(summary = "Cadastrar usuário", description = "Cadastra um novo usuário vinculado à empresa do gerente com senha criptografada em BCrypt.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado ou assinatura irregular"),
            @ApiResponse(responseCode = "422", description = "E-mail já cadastrado ou violação de regra de negócio")
    })
    ResponseEntity<UsuarioResumoModel> cadastrar(UsuarioInput input);

    @Operation(summary = "Atualizar usuário", description = "Atualiza nome, e-mail e perfil de um usuário da própria empresa.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado ou assinatura irregular"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado"),
            @ApiResponse(responseCode = "422", description = "E-mail duplicado ou violação de regra de negócio")
    })
    UsuarioResumoModel atualizar(
            @Parameter(description = "ID do usuário", example = "1", required = true)
            Long usuarioId,
            UsuarioAtualizacaoInput input
    );

    @Operation(summary = "Alterar própria senha", description = "Permite ao usuário autenticado alterar a própria senha validando a senha atual.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Senha alterada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Tentativa de alterar senha de outro usuário ou assinatura irregular"),
            @ApiResponse(responseCode = "422", description = "Senha atual incorreta")
    })
    void alterarSenha(
            @Parameter(description = "ID do próprio usuário autenticado", example = "1", required = true)
            Long usuarioId,
            AlteracaoSenhaInput input
    );
}
