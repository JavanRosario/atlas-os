package com.atlasos.atlas_os_backend.core.config;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CorrelationIdFilter — Rastreamento MDC e X-Correlation-Id")
class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @Test
    @DisplayName("deve gerar X-Correlation-Id, preencher MDC durante a requisicao e limpar MDC ao final")
    void deveGerarCorrelationIdELimparMdc() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/api/v1/clientes");
        MockHttpServletResponse res = new MockHttpServletResponse();
        AtomicReference<String> mdcDuranteRequest = new AtomicReference<>();

        FilterChain chain = (request, response) -> mdcDuranteRequest.set(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID));

        filter.doFilter(req, res, chain);

        assertThat(mdcDuranteRequest.get()).isNotBlank();
        assertThat(res.getHeader(CorrelationIdFilter.HEADER_CORRELATION_ID)).isEqualTo(mdcDuranteRequest.get());
        assertThat(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID)).isNull();
    }

    @Test
    @DisplayName("deve propagar X-Correlation-Id sanitizado enviado pelo cliente")
    void devePropagarCorrelationIdSanitizado() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        req.addHeader(CorrelationIdFilter.HEADER_CORRELATION_ID, "req-123_abc\r\ninject");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilter(req, res, (request, response) -> {
        });

        assertThat(res.getHeader(CorrelationIdFilter.HEADER_CORRELATION_ID)).isEqualTo("req-123_abcinject");
    }
}
