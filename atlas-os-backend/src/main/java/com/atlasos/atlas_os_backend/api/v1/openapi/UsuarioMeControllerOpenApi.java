package com.atlasos.atlas_os_backend.api.v1.openapi;

import com.atlasos.atlas_os_backend.api.v1.model.UsuarioMeResponse;

import com.atlasos.atlas_os_backend.core.springdoc.SpringDocConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.oauth2.jwt.Jwt;

@Tag(name = "Usuários", description = "Consulta de perfil do usuário autenticado")
@SecurityRequirement(name = SpringDocConfig.SECURITY_SCHEME_NAME)
public interface UsuarioMeControllerOpenApi {

    @Operation(summary = "Consultar perfil do usuário autenticado", description = "Retorna os dados do usuário vinculados ao JWT de acesso.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Perfil retornado com sucesso"),
            @ApiResponse(responseCode = "401", description = "Token de acesso ausente, inválido ou expirado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    UsuarioMeResponse buscarMeuPerfil(Jwt jwt);
}
