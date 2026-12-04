package com.atlasos.atlas_os_backend.infrastructure.auditing;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(
        dateTimeProviderRef = "auditingDateTimeProvider",
        auditorAwareRef = "auditorAware"
)
public class SpringDataAuditingConfig {

    public static final String AUDITOR_SISTEMA = "sistema";

    @Bean("auditingDateTimeProvider")
    public DateTimeProvider auditingDateTimeProvider(Clock clock) {
        return () -> Optional.of(
                OffsetDateTime.now(clock)
                        .withOffsetSameInstant(ZoneOffset.UTC)
                        .truncatedTo(ChronoUnit.MILLIS)
        );
    }

    @Bean("auditorAware")
    public AuditorAware<String> auditorAware(SecurityChecks securityChecks) {
        return () -> {
            if (!securityChecks.isAutenticado()) {
                return Optional.of(AUDITOR_SISTEMA);
            }
            Long usuarioId = securityChecks.getUsuarioId();
            return Optional.of(usuarioId != null ? String.valueOf(usuarioId) : AUDITOR_SISTEMA);
        };
    }
}
