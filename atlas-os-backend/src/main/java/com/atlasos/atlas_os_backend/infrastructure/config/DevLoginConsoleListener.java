package com.atlasos.atlas_os_backend.infrastructure.config;

import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Listener exclusivo de desenvolvimento ({@code development-env}) que destaca em vermelho (ANSI)
 * no console o usuário autenticado e as permissões do seu perfil no sistema.
 * <p>
 * Não é carregado em produção para preservar privacidade (LGPD) e logs estruturados sem códigos ANSI.
 */
@Slf4j
@Component
@Profile("development-env")
public class DevLoginConsoleListener {

    static final String ANSI_VERMELHO_NEGRITO = "\u001B[1;31m";
    static final String ANSI_RESET = "\u001B[0m";

    @EventListener
    public void aoAutenticar(AuthenticationSuccessEvent event) {
        if (event == null || event.getAuthentication() == null) {
            return;
        }
        if (event.getAuthentication().getPrincipal() instanceof Usuario usuario) {
            log.info("\n{}", formatarResumoLogin(usuario));
        }
    }

    String formatarResumoLogin(Usuario usuario) {
        String empresa = usuario.getEmpresa() != null
                ? usuario.getEmpresa().getNomeFantasia() + " (ID " + usuario.getEmpresa().getId() + ")"
                : "Global SaaS (sem vínculo de loja)";

        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_VERMELHO_NEGRITO)
                .append("==================== SESSÃO AUTENTICADA ====================\n")
                .append("  Usuário : ").append(usuario.getNome()).append(" <").append(usuario.getEmail()).append(">\n")
                .append("  Perfil  : ").append(usuario.getPerfil()).append("\n")
                .append("  Empresa : ").append(empresa).append("\n")
                .append("  Permissões no sistema:\n");

        for (String permissao : permissoesDoPerfil(usuario.getPerfil())) {
            sb.append("    - ").append(permissao).append("\n");
        }

        sb.append("============================================================")
                .append(ANSI_RESET);
        return sb.toString();
    }

    List<String> permissoesDoPerfil(PerfilUsuario perfil) {
        if (perfil == null) {
            return List.of("Nenhuma permissão atribuída");
        }
        return switch (perfil) {
            case SUPER_ADMIN -> List.of(
                    "Cadastrar e administrar todas as empresas (tenants) SaaS",
                    "Criar o gerente inicial de cada assistência",
                    "Gerenciar o catálogo global de celulares",
                    "Consultar usuários e operação global"
            );
            case GERENTE -> List.of(
                    "Gerenciar usuários da própria empresa (criar/editar GERENTE, TECNICO, ATENDENTE)",
                    "Cadastrar, buscar e editar clientes e aparelhos da empresa",
                    "Emitir, consultar e gerenciar Ordens de Serviço da empresa",
                    "Consultar catálogo global de celulares e alterar a própria senha"
            );
            case TECNICO -> List.of(
                    "Consultar e atualizar clientes e aparelhos da empresa",
                    "Emitir, consultar e atuar nas Ordens de Serviço da empresa",
                    "Consultar catálogo global de celulares e alterar a própria senha"
            );
            case ATENDENTE -> List.of(
                    "Cadastrar, buscar e editar clientes e aparelhos da empresa",
                    "Abrir e acompanhar Ordens de Serviço da empresa",
                    "Consultar catálogo global de celulares e alterar a própria senha"
            );
        };
    }
}
