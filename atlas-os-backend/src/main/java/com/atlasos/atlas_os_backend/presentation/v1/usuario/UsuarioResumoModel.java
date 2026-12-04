package com.atlasos.atlas_os_backend.presentation.v1.usuario;

import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;

public record UsuarioResumoModel(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        Long empresaId,
        String nomeEmpresa
) {
}
