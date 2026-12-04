package com.atlasos.atlas_os_backend.api.dto.model;

import com.atlasos.atlas_os_backend.domain.model.PerfilUsuario;

public record UsuarioResumoModel(
        Long id,
        String nome,
        String email,
        PerfilUsuario perfil,
        Long empresaId,
        String nomeEmpresa
) {
}
