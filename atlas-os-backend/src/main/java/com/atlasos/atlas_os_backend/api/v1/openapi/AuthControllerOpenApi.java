package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.input.EsqueciSenhaInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.LoginInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.RedefinirSenhaInput;
import com.atlasos.atlas_os_backend.api.v1.model.input.RefreshTokenInput;
import com.atlasos.atlas_os_backend.api.v1.model.TokenResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Autenticação", description = "Login JWT, renovação de token e redefinição segura de senha")
public interface AuthControllerOpenApi {

    @Operation(summary = "Autenticar usuário", description = "Valida e-mail e senha retornando accessToken JWT e refreshToken.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    })
    TokenResponse login(LoginInput input);

    @Operation(summary = "Renovar tokens", description = "Valida o refreshToken e emite um novo par accessToken/refreshToken.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tokens renovados com sucesso"),
            @ApiResponse(responseCode = "401", description = "Refresh token inválido ou expirado")
    })
    TokenResponse refresh(RefreshTokenInput input);

    @Operation(summary = "Solicitar redefinição de senha", description = "Gera token seguro de uso único armazenado apenas em hash.")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Solicitação aceita"),
            @ApiResponse(responseCode = "400", description = "E-mail inválido")
    })
    void solicitarRedefinicaoSenha(EsqueciSenhaInput input);

    @Operation(summary = "Redefinir senha", description = "Valida o token de uso único não expirado e atualiza a senha do usuário.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Senha redefinida com sucesso"),
            @ApiResponse(responseCode = "400", description = "Token inválido, expirado, já utilizado ou senha fora do padrão")
    })
    void redefinirSenha(RedefinirSenhaInput input);
}
