package com.atlasos.atlas_os_backend.infrastructure.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Listener do ciclo de vida do Spring Boot ({@link ApplicationReadyEvent}) que imprime um resumo
 * enxuto ao concluir a inicialização do servlet.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupLifecycleLogger {

    private final Environment environment;

    @EventListener(ApplicationReadyEvent.class)
    public void aoInicializar() {
        String app = environment.getProperty("spring.application.name", "atlas-os-backend");
        String porta = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8081"));
        String perfis = String.join(", ", Arrays.asList(environment.getActiveProfiles()));
        boolean swaggerAtivo = Boolean.TRUE.equals(
                environment.getProperty("springdoc.swagger-ui.enabled", Boolean.class));

        StringBuilder resumo = new StringBuilder()
                .append("\n============================================================\n")
                .append("  ").append(app).append(" pronto!\n")
                .append("  Perfis  : ").append(perfis.isBlank() ? "default" : perfis).append("\n")
                .append("  API     : http://localhost:").append(porta).append("\n");

        if (swaggerAtivo) {
            resumo.append("  Swagger : http://localhost:").append(porta).append("/swagger-ui.html\n");
        }
        resumo.append("============================================================");

        log.info("{}", resumo);
    }
}
