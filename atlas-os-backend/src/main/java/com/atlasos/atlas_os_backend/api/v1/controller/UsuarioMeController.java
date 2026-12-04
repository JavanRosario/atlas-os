package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.model.UsuarioMeResponse;
import com.atlasos.atlas_os_backend.api.v1.openapi.UsuarioMeControllerOpenApi;

import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.service.UsuarioAutenticadoQueryService;
import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.core.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiBasePaths.USUARIO_ROOT)
@RequiredArgsConstructor
public class UsuarioMeController implements UsuarioMeControllerOpenApi {

    private final UsuarioAutenticadoQueryService usuarioAutenticadoQueryService;
    private final SecurityChecks securityChecks;

    @CheckSecurity.Usuarios.PodeConsultarProprioPerfil
    @GetMapping("/me")
    public UsuarioMeResponse buscarMeuPerfil(@AuthenticationPrincipal Jwt jwt) {
        Long usuarioId = securityChecks.getUsuarioId();
        if (usuarioId == null) {
            throw new CredenciaisInvalidasException();
        }
        return UsuarioMeResponse.de(usuarioAutenticadoQueryService.buscarPerfilPorId(usuarioId));
    }
}
