package com.atlasos.atlas_os_backend.domain.model.usuario;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioTest {

    @Nested
    @DisplayName("Contrato UserDetails")
    class ContratoUserDetails {

        @Test
        void deveExporEmailComoUsernameEMapearAutoridadeDoPerfil() {
            Usuario usuario = new Usuario();
            usuario.setId(1L);
            usuario.setNome("Javan");
            usuario.setEmail("javan@atlasos.com");
            usuario.setSenha("{bcrypt}segredo-criptografado");
            usuario.setPerfil(PerfilUsuario.ADMINISTRADOR);

            assertThat(usuario.getUsername()).isEqualTo("javan@atlasos.com");
            assertThat(usuario.getPassword()).isEqualTo("{bcrypt}segredo-criptografado");
            assertThat(usuario.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_ADMINISTRADOR");
            assertThat(usuario.isAccountNonExpired()).isTrue();
            assertThat(usuario.isAccountNonLocked()).isTrue();
            assertThat(usuario.isCredentialsNonExpired()).isTrue();
            assertThat(usuario.isEnabled()).isTrue();
        }

        @Test
        void deveRetornarListaVaziaDeAutoridadesQuandoPerfilForNulo() {
            Usuario usuario = new Usuario();

            assertThat(usuario.getAuthorities()).isNotNull().isEmpty();
        }

        @Test
        void naoDeveExporSenhaNoToString() {
            Usuario usuario = new Usuario();
            usuario.setNome("Javan");
            usuario.setEmail("javan@atlasos.com");
            usuario.setSenha("senha-super-secreta");

            assertThat(usuario.toString()).doesNotContain("senha-super-secreta");
        }
    }

    @Nested
    @DisplayName("Regras de domínio e igualdade")
    class RegrasDeDominioEIgualdade {

        @Test
        void deveValidarPerfilAdministradorEVinculoComEmpresa() {
            Empresa empresa = new Empresa();
            empresa.setId(10L);

            Usuario administrador = new Usuario();
            administrador.setPerfil(PerfilUsuario.ADMINISTRADOR);
            administrador.setEmpresa(empresa);

            Usuario usuarioComum = new Usuario();
            usuarioComum.setPerfil(PerfilUsuario.USUARIO);

            assertThat(administrador.isAdministrador()).isTrue();
            assertThat(administrador.pertenceAEmpresa(10L)).isTrue();
            assertThat(administrador.pertenceAEmpresa(99L)).isFalse();
            assertThat(administrador.pertenceAEmpresa(null)).isFalse();

            assertThat(usuarioComum.isAdministrador()).isFalse();
            assertThat(usuarioComum.pertenceAEmpresa(10L)).isFalse();
        }

        @Test
        void deveCompararIgualdadeEstritamentePeloId() {
            Usuario primeiro = new Usuario();
            primeiro.setId(5L);
            primeiro.setEmail("a@atlasos.com");

            Usuario segundo = new Usuario();
            segundo.setId(5L);
            segundo.setEmail("b@atlasos.com");

            assertThat(primeiro).isEqualTo(segundo);
            assertThat(primeiro.hashCode()).isEqualTo(segundo.hashCode());
        }
    }
}
