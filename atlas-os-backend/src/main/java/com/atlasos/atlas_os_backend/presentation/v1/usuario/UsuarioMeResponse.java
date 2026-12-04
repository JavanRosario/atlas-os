package com.atlasos.atlas_os_backend.presentation.v1.usuario;

import com.atlasos.atlas_os_backend.application.usuario.query.UsuarioAutenticadoQueryService.PerfilUsuarioAutenticadoOutput;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;

import java.util.List;

public record UsuarioMeResponse(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        Long empresaId,
        String nomeEmpresa,
        List<String> authorities
) {
    public static UsuarioMeResponse de(PerfilUsuarioAutenticadoOutput output) {
        return new UsuarioMeResponse(
                output.id(),
                output.nome(),
                output.email(),
                output.perfil(),
                output.empresaId(),
                output.nomeEmpresa(),
                output.authorities()
        );
    }
}
