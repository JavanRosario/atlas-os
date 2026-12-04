package com.atlasos.atlas_os_backend.domain.model.usuario;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.core.GrantedAuthority;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Usuario — Regras de domínio, segurança e contrato UserDetails")
class UsuarioTest {

    @Nested
    @DisplayName("Enum PerfilUsuario")
    class EnumPerfilUsuario {

        @Test
        @DisplayName("Deve suportar exatamente os 4 papéis definidos para o Atlas OS")
        void deveSuportarOsQuatroPapeisDefinidos() {
            assertThat(PerfilUsuario.values()).containsExactly(
                    PerfilUsuario.SUPER_ADMIN,
                    PerfilUsuario.GERENTE,
                    PerfilUsuario.TECNICO,
                    PerfilUsuario.ATENDENTE
            );
        }

        @ParameterizedTest(name = "Perfil {0} deve mapear para ROLE_{0}")
        @EnumSource(PerfilUsuario.class)
        @DisplayName("Deve converter cada papel para a autoridade ROLE_<PERFIL>")
        void deveConverterCadaPerfilParaAutoridadeComPrefixoRole(PerfilUsuario perfil) {
            assertThat(perfil.paraAutoridade().getAuthority())
                    .isEqualTo("ROLE_" + perfil.name());
        }

        @Test
        @DisplayName("Deve exigir empresa para papéis de loja e dispensar para SUPER_ADMIN")
        void deveValidarExigenciaDeEmpresaPorPerfil() {
            assertThat(PerfilUsuario.SUPER_ADMIN.exigeEmpresa()).isFalse();
            assertThat(PerfilUsuario.GERENTE.exigeEmpresa()).isTrue();
            assertThat(PerfilUsuario.TECNICO.exigeEmpresa()).isTrue();
            assertThat(PerfilUsuario.ATENDENTE.exigeEmpresa()).isTrue();
        }

        @Test
        @DisplayName("Deve impedir escalada vertical de privilégio em podeGerenciar")
        void deveImpedirEscaladaVerticalDePrivilegio() {
            assertThat(PerfilUsuario.SUPER_ADMIN.podeGerenciar(PerfilUsuario.SUPER_ADMIN)).isTrue();
            assertThat(PerfilUsuario.SUPER_ADMIN.podeGerenciar(PerfilUsuario.GERENTE)).isTrue();
            assertThat(PerfilUsuario.SUPER_ADMIN.podeGerenciar(null)).isFalse();

            assertThat(PerfilUsuario.GERENTE.podeGerenciar(PerfilUsuario.SUPER_ADMIN)).isFalse();
            assertThat(PerfilUsuario.GERENTE.podeGerenciar(PerfilUsuario.GERENTE)).isTrue();
            assertThat(PerfilUsuario.GERENTE.podeGerenciar(PerfilUsuario.TECNICO)).isTrue();
            assertThat(PerfilUsuario.GERENTE.podeGerenciar(PerfilUsuario.ATENDENTE)).isTrue();

            assertThat(PerfilUsuario.TECNICO.podeGerenciar(PerfilUsuario.ATENDENTE)).isFalse();
            assertThat(PerfilUsuario.ATENDENTE.podeGerenciar(PerfilUsuario.TECNICO)).isFalse();
        }
    }

    @Nested
    @DisplayName("Contrato UserDetails e proteção de PII")
    class ContratoUserDetails {

        @ParameterizedTest(name = "Perfil {0} deve expor getUsername() e autoridade ROLE_{0}")
        @EnumSource(PerfilUsuario.class)
        @DisplayName("Deve expor e-mail como username e autoridade ROLE_<PERFIL> para todos os 4 papéis")
        void deveExporEmailComoUsernameEMapearAutoridadeDeTodosOsPerfis(PerfilUsuario perfil) {
            Usuario usuario = new Usuario();
            usuario.setId(1L);
            usuario.setNome("Operador Teste");
            usuario.setEmail("operador@atlasos.com");
            usuario.setSenha("{bcrypt}Segredo-Criptografado#123");
            usuario.setPerfil(perfil);

            assertThat(usuario.getUsername()).isEqualTo("operador@atlasos.com");
            assertThat(usuario.getPassword()).isEqualTo("{bcrypt}Segredo-Criptografado#123");
            assertThat(usuario.getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_" + perfil.name());
            assertThat(usuario.isAccountNonExpired()).isTrue();
            assertThat(usuario.isAccountNonLocked()).isTrue();
            assertThat(usuario.isCredentialsNonExpired()).isTrue();
            assertThat(usuario.isEnabled()).isTrue();
        }

        @Test
        @DisplayName("Deve retornar lista vazia de autoridades quando perfil for nulo")
        void deveRetornarListaVaziaDeAutoridadesQuandoPerfilForNulo() {
            Usuario usuario = new Usuario();

            assertThat(usuario.getAuthorities()).isNotNull().isEmpty();
        }

        @Test
        @DisplayName("Não deve expor senha nem PII (nome e e-mail) no toString()")
        void naoDeveExporSenhaNemPiiNoToString() {
            Usuario usuario = new Usuario();
            usuario.setId(1L);
            usuario.setNome("Carlos Henrique");
            usuario.setEmail("carlos@atlasos.com");
            usuario.setSenha("senha-super-secreta-999");
            usuario.setPerfil(PerfilUsuario.GERENTE);

            assertThat(usuario.toString())
                    .contains("id=1")
                    .contains("perfil=GERENTE")
                    .doesNotContain("senha-super-secreta-999")
                    .doesNotContain("carlos@atlasos.com")
                    .doesNotContain("Carlos Henrique");
        }
    }

    @Nested
    @DisplayName("Normalização de e-mail (RN-03)")
    class NormalizacaoDeEmail {

        @Test
        @DisplayName("Deve remover espaços ASCII e Unicode (NBSP) e converter e-mail para minúsculas")
        void deveNormalizarEmailRemovendoEspacosAsciiEUnicode() {
            Usuario usuario = new Usuario();
            usuario.setEmail("\u00A0  Javan.Silva@AtlasOS.COM.BR  \u00A0");

            assertThat(usuario.getEmail()).isEqualTo("javan.silva@atlasos.com.br");
            assertThat(usuario.getUsername()).isEqualTo("javan.silva@atlasos.com.br");
            assertThat(Usuario.normalizarEmail("  ADMIN@Loja.COM\u00A0")).isEqualTo("admin@loja.com");
        }

        @Test
        @DisplayName("Deve retornar nulo para e-mail nulo ou composto apenas por espaços")
        void deveRetornarNuloParaEmailNuloOuEmBranco() {
            Usuario usuario = new Usuario();
            usuario.setEmail(null);
            assertThat(usuario.getEmail()).isNull();

            usuario.setEmail("   \u00A0  ");
            assertThat(usuario.getEmail()).isNull();
            assertThat(Usuario.normalizarEmail("   ")).isNull();
        }
    }

    @Nested
    @DisplayName("Regras de domínio, multi-tenant e assinatura")
    class RegrasDeDominioEIgualdade {

        @Test
        @DisplayName("Deve retornar true em isSuperAdmin() somente para perfil SUPER_ADMIN")
        void deveRetornarTrueEmIsSuperAdminSomenteParaSuperAdmin() {
            Usuario superAdmin = new Usuario();
            superAdmin.setPerfil(PerfilUsuario.SUPER_ADMIN);

            assertThat(superAdmin.isSuperAdmin()).isTrue();
        }

        @ParameterizedTest(name = "Perfil {0} não deve ser considerado SUPER_ADMIN")
        @EnumSource(value = PerfilUsuario.class, mode = EnumSource.Mode.EXCLUDE, names = "SUPER_ADMIN")
        @DisplayName("Deve retornar false em isSuperAdmin() para GERENTE, TECNICO e ATENDENTE")
        void deveRetornarFalseEmIsSuperAdminParaPerfisNaoSuperAdmin(PerfilUsuario perfil) {
            Usuario usuario = new Usuario();
            usuario.setPerfil(perfil);

            assertThat(usuario.isSuperAdmin()).isFalse();
        }

        @Test
        @DisplayName("Deve retornar false em isSuperAdmin() quando perfil for nulo")
        void deveRetornarFalseEmIsSuperAdminQuandoPerfilForNulo() {
            Usuario usuario = new Usuario();

            assertThat(usuario.isSuperAdmin()).isFalse();
        }

        @Test
        @DisplayName("Deve validar vínculo com empresa em pertenceAEmpresa(Long) isolando SUPER_ADMIN")
        void deveValidarVinculoComEmpresa() {
            Empresa empresa = new Empresa();
            empresa.setId(10L);

            Empresa empresaSemId = new Empresa();

            Usuario usuarioVinculado = new Usuario();
            usuarioVinculado.setPerfil(PerfilUsuario.TECNICO);
            usuarioVinculado.setEmpresa(empresa);

            Usuario superAdmin = new Usuario();
            superAdmin.setPerfil(PerfilUsuario.SUPER_ADMIN);
            superAdmin.setEmpresa(empresa);

            Usuario usuarioSemEmpresa = new Usuario();
            usuarioSemEmpresa.setPerfil(PerfilUsuario.ATENDENTE);

            Usuario usuarioComEmpresaSemId = new Usuario();
            usuarioComEmpresaSemId.setPerfil(PerfilUsuario.GERENTE);
            usuarioComEmpresaSemId.setEmpresa(empresaSemId);

            assertThat(usuarioVinculado.pertenceAEmpresa(10L)).isTrue();
            assertThat(usuarioVinculado.pertenceAEmpresa(99L)).isFalse();
            assertThat(usuarioVinculado.pertenceAEmpresa(null)).isFalse();
            assertThat(superAdmin.pertenceAEmpresa(10L)).isFalse();
            assertThat(usuarioSemEmpresa.pertenceAEmpresa(10L)).isFalse();
            assertThat(usuarioSemEmpresa.pertenceAEmpresa(null)).isFalse();
            assertThat(usuarioComEmpresaSemId.pertenceAEmpresa(10L)).isFalse();
        }

        @Test
        @DisplayName("Deve validar assinatura ativa em UTC respeitando status e validade (RN-02)")
        void deveValidarAssinaturaAtivaEmUtc() {
            Instant agora = Instant.parse("2026-12-03T18:00:00Z");

            Empresa ativa = new Empresa();
            ativa.setStatusAssinatura(true);
            ativa.setValidade(Instant.parse("2026-12-03T18:00:01Z"));

            Empresa vencidaNoLimite = new Empresa();
            vencidaNoLimite.setStatusAssinatura(true);
            vencidaNoLimite.setValidade(agora);

            Empresa suspensa = new Empresa();
            suspensa.setStatusAssinatura(false);
            suspensa.setValidade(Instant.parse("2027-01-01T00:00:00Z"));

            assertThat(ativa.isAssinaturaAtiva(agora)).isTrue();
            assertThat(vencidaNoLimite.isAssinaturaAtiva(agora)).isFalse();
            assertThat(suspensa.isAssinaturaAtiva(agora)).isFalse();
            assertThatThrownBy(() -> ativa.isAssinaturaAtiva(null))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("Deve comparar igualdade e hashCode estritamente pelo id")
        void deveCompararIgualdadeEstritamentePeloId() {
            Usuario primeiro = new Usuario();
            primeiro.setId(5L);
            primeiro.setEmail("a@atlasos.com");

            Usuario segundo = new Usuario();
            segundo.setId(5L);
            segundo.setEmail("b@atlasos.com");

            Usuario terceiro = new Usuario();
            terceiro.setId(6L);
            terceiro.setEmail("a@atlasos.com");

            assertThat(primeiro).isEqualTo(segundo);
            assertThat(primeiro.hashCode()).isEqualTo(segundo.hashCode());
            assertThat(primeiro).isNotEqualTo(terceiro);
        }
    }
}
