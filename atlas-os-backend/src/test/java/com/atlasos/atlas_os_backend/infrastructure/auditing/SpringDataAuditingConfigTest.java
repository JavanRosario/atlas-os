package com.atlasos.atlas_os_backend.infrastructure.auditing;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringDataAuditingConfig")
class SpringDataAuditingConfigTest {

    private final SpringDataAuditingConfig config = new SpringDataAuditingConfig();

    @Mock
    private SecurityChecks securityChecks;

    @Test
    @DisplayName("deve fornecer timestamp UTC truncado em milissegundos")
    void deveFornecerTimestampUtcTruncadoEmMilissegundos() {
        Clock clockComNanos = Clock.fixed(Instant.parse("2026-12-04T03:15:30.123987654Z"), ZoneOffset.UTC);

        var provider = config.auditingDateTimeProvider(clockComNanos);
        var temporal = provider.getNow().orElseThrow();

        assertThat(temporal).isInstanceOf(OffsetDateTime.class);
        OffsetDateTime dt = (OffsetDateTime) temporal;
        assertThat(dt.getOffset()).isEqualTo(ZoneOffset.UTC);
        assertThat(dt).isEqualTo(OffsetDateTime.parse("2026-12-04T03:15:30.123Z"));
    }

    @Test
    @DisplayName("deve retornar ID do usuario autenticado ou sistema quando anonimo")
    void deveRetornarAuditorAutenticadoOuSistema() {
        var auditorAware = config.auditorAware(securityChecks);

        when(securityChecks.isAutenticado()).thenReturn(false);
        assertThat(auditorAware.getCurrentAuditor()).contains(SpringDataAuditingConfig.AUDITOR_SISTEMA);

        when(securityChecks.isAutenticado()).thenReturn(true);
        when(securityChecks.getUsuarioId()).thenReturn(42L);
        assertThat(auditorAware.getCurrentAuditor()).contains("42");
    }
}
