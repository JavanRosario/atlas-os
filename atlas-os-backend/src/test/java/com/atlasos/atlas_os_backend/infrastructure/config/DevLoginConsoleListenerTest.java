package com.atlasos.atlas_os_backend.infrastructure.config;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("DevLoginConsoleListener — Destaque vermelho ANSI de login em desenvolvimento")
class DevLoginConsoleListenerTest {

    private final DevLoginConsoleListener listener = new DevLoginConsoleListener();

    @Test
    @DisplayName("deve formatar resumo em vermelho ANSI com nome, email, empresa e permissoes do GERENTE")
    void deveFormatarResumoEmVermelhoParaGerente() {
        Empresa empresa = new Empresa();
        empresa.setId(1L);
        empresa.setNomeFantasia("Empresa Admin Teste");

        Usuario gerente = new Usuario();
        gerente.setId(10L);
        gerente.setNome("Gerente Empresa Admin Teste");
        gerente.setEmail("gerente@atlasos.com");
        gerente.setPerfil(PerfilUsuario.GERENTE);
        gerente.setEmpresa(empresa);

        String saida = listener.formatarResumoLogin(gerente);

        assertThat(saida)
                .startsWith(DevLoginConsoleListener.ANSI_VERMELHO_NEGRITO)
                .endsWith(DevLoginConsoleListener.ANSI_RESET)
                .contains("Gerente Empresa Admin Teste")
                .contains("gerente@atlasos.com")
                .contains("GERENTE")
                .contains("Empresa Admin Teste")
                .contains("Gerenciar usuários da própria empresa");
    }

    @Test
    @DisplayName("deve exibir permissoes globais SaaS para SUPER_ADMIN e processar AuthenticationSuccessEvent sem erro")
    void deveProcessarEventoParaSuperAdmin() {
        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setNome("Administrador Atlas OS");
        admin.setEmail("admin@atlasos.com");
        admin.setPerfil(PerfilUsuario.SUPER_ADMIN);

        String saida = listener.formatarResumoLogin(admin);

        assertThat(saida)
                .contains("SUPER_ADMIN")
                .contains("Global SaaS")
                .contains("Cadastrar e administrar todas as empresas");

        AuthenticationSuccessEvent event = new AuthenticationSuccessEvent(
                UsernamePasswordAuthenticationToken.authenticated(admin, null, admin.getAuthorities()));

        assertThatCode(() -> listener.aoAutenticar(event)).doesNotThrowAnyException();
    }
}
