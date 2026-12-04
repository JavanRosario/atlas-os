package com.atlasos.atlas_os_backend.infrastructure.security;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public @interface SecurityAnnotations {

    @interface CheckSecurity {

        @PreAuthorize("@securityChecks.isAutenticado()")
        @Retention(RetentionPolicy.RUNTIME)
        @Target({ElementType.METHOD, ElementType.TYPE})
        @interface Autenticado {
        }

        @PreAuthorize("@securityChecks.isSuperAdmin()")
        @Retention(RetentionPolicy.RUNTIME)
        @Target({ElementType.METHOD, ElementType.TYPE})
        @interface SuperAdmin {
        }

        @interface Empresa {

            @PreAuthorize("@securityChecks.podeAcessarRecursoDaEmpresa(#empresaId)")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeAcessar {
            }

            @PreAuthorize("@securityChecks.podeAcessarRecursoDaEmpresa(#empresaId) and @securityChecks.assinaturaEmpresaAtiva()")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeAlterar {
            }
        }

        @interface Usuarios {

            @PreAuthorize("@securityChecks.isAutenticado()")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeConsultarProprioPerfil {
            }

            @PreAuthorize("@securityChecks.podeGerenciarUsuarios()")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeGerenciarEmpresaAtual {
            }

            @PreAuthorize("@securityChecks.podeGerenciarUsuariosDaEmpresa(#empresaId)")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeGerenciar {
            }

            @PreAuthorize("@securityChecks.isProprioUsuario(#usuarioId)")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeAlterarPropriaSenha {
            }
        }

        @interface Celulares {

            @PreAuthorize("@securityChecks.isAutenticado()")
            @Retention(RetentionPolicy.RUNTIME)
            @Target(ElementType.METHOD)
            @interface PodeConsultar {
            }
        }
    }
}
