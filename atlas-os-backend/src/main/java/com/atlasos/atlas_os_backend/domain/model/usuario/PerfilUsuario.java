package com.atlasos.atlas_os_backend.domain.model.usuario;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum PerfilUsuario {

    ADMINISTRADOR,
    GERENTE,
    USUARIO;

    public GrantedAuthority paraAutoridade() {
        return new SimpleGrantedAuthority("ROLE_" + name());
    }
}
