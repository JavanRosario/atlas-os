package com.atlasos.atlas_os_backend.presentation.v1.usuario;

import com.atlasos.atlas_os_backend.application.usuario.query.UsuarioAutenticadoQueryService;
import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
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

    @GetMapping("/me")
    public UsuarioMeResponse buscarMeuPerfil(@AuthenticationPrincipal Jwt jwt) {
        Long usuarioId = extrairUsuarioId(jwt);
        return UsuarioMeResponse.de(usuarioAutenticadoQueryService.buscarPerfilPorId(usuarioId));
    }

    private Long extrairUsuarioId(Jwt jwt) {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new CredenciaisInvalidasException();
        }
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException ex) {
            throw new CredenciaisInvalidasException();
        }
    }
}
