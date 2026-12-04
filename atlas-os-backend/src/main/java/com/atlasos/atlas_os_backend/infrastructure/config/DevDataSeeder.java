package com.atlasos.atlas_os_backend.infrastructure.config;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Popula credenciais e empresa fictícia exclusivamente em ambiente de desenvolvimento local.
 * Nunca é carregado em produção ({@code @Profile("development-env")} + flag explícita).
 */
@Slf4j
@Component
@Profile("development-env")
@ConditionalOnProperty(name = "atlas.dev.seed.enabled", havingValue = "true")
@RequiredArgsConstructor
public class DevDataSeeder implements ApplicationRunner {

    private static final String EMAIL_SUPER_ADMIN = "admin@atlasos.com";
    private static final String EMAIL_GERENTE = "gerente@atlasos.com";
    private static final String CNPJ_EMPRESA_TESTE = "11222333000181";

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!usuarioRepository.existsByEmail(EMAIL_SUPER_ADMIN)) {
            Usuario admin = new Usuario();
            admin.setNome("Administrador Atlas OS");
            admin.setEmail(EMAIL_SUPER_ADMIN);
            admin.setSenha(passwordEncoder.encode("Admin@123"));
            admin.setPerfil(PerfilUsuario.SUPER_ADMIN);
            admin.setEmpresa(null);
            usuarioRepository.save(admin);
            log.info("[DEV SEED] Usuário SUPER_ADMIN criado: {}", EMAIL_SUPER_ADMIN);
        }

        Empresa empresa = empresaRepository.findByCnpj(CNPJ_EMPRESA_TESTE)
                .orElseGet(() -> {
                    Empresa nova = new Empresa();
                    nova.setNomeFantasia("Empresa Admin Teste");
                    nova.setCnpj(CNPJ_EMPRESA_TESTE);
                    nova.setTelefone("(11) 99999-0001");
                    nova.setStatusAssinatura(true);
                    nova.setValidade(Instant.now().plus(365, ChronoUnit.DAYS));
                    Empresa salva = empresaRepository.save(nova);
                    log.info("[DEV SEED] Empresa fictícia criada: {} (id={})", salva.getNomeFantasia(), salva.getId());
                    return salva;
                });

        if (!usuarioRepository.existsByEmail(EMAIL_GERENTE)) {
            Usuario gerente = new Usuario();
            gerente.setNome("Gerente Empresa Admin Teste");
            gerente.setEmail(EMAIL_GERENTE);
            gerente.setSenha(passwordEncoder.encode("Gerente@123"));
            gerente.setPerfil(PerfilUsuario.GERENTE);
            gerente.setEmpresa(empresa);
            usuarioRepository.save(gerente);
            log.info("[DEV SEED] Usuário GERENTE criado: {} (empresaId={})", EMAIL_GERENTE, empresa.getId());
        }
    }
}
