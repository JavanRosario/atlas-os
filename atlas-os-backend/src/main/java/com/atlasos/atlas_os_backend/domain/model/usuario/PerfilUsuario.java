package com.atlasos.atlas_os_backend.domain.model.usuario;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum PerfilUsuario {

    SUPER_ADMIN,
    GERENTE,
    TECNICO,
    ATENDENTE;

    public GrantedAuthority paraAutoridade() {
        return new SimpleGrantedAuthority("ROLE_" + name());
    }

    /**
     * Apenas {@link #SUPER_ADMIN} opera de forma global sem vínculo a uma empresa (tenant).
     */
    public boolean exigeEmpresa() {
        return this != SUPER_ADMIN;
    }

    /**
     * Trava anti-escalada vertical de privilégios para criação e gestão de usuários:
     * {@link #SUPER_ADMIN} gerencia qualquer perfil; {@link #GERENTE} gerencia apenas perfis
     * de empresa (bloqueado de criar/alterar {@link #SUPER_ADMIN}); demais perfis ou alvo nulo retornam {@code false}.
     *
     * @param perfilAlvo perfil do usuário alvo
     * @return {@code true} se a operação for permitida pela hierarquia RBAC
     */
    public boolean podeGerenciar(PerfilUsuario perfilAlvo) {
        if (perfilAlvo == null) {
            return false;
        }
        if (this == SUPER_ADMIN) {
            return true;
        }
        return this == GERENTE && perfilAlvo != SUPER_ADMIN;
    }
}
