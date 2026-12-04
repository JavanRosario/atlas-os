package com.atlasos.atlas_os_backend.core.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Gera ou propaga o cabeçalho {@code X-Correlation-Id} via MDC para rastreamento ponta a ponta
 * nos arquivos de log do Logback, registrando duração e status HTTP sem expor PII.
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String HEADER_CORRELATION_ID = "X-Correlation-Id";
    public static final String MDC_CORRELATION_ID = "correlationId";
    private static final int MAX_HEADER_LENGTH = 64;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String correlationId = sanitizarOuGerar(request.getHeader(HEADER_CORRELATION_ID));
        long inicioMs = System.currentTimeMillis();

        MDC.put(MDC_CORRELATION_ID, correlationId);
        response.setHeader(HEADER_CORRELATION_ID, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            long duracaoMs = System.currentTimeMillis() - inicioMs;
            int status = response.getStatus();
            String uri = request.getRequestURI();

            if (!ehRecursoEstaticoSwagger(uri)) {
                if (status >= 500) {
                    log.error("HTTP {} {} -> status={} duracaoMs={}", request.getMethod(), uri, status, duracaoMs);
                } else if (status >= 400) {
                    log.warn("HTTP {} {} -> status={} duracaoMs={}", request.getMethod(), uri, status, duracaoMs);
                } else {
                    log.info("HTTP {} {} -> status={} duracaoMs={}", request.getMethod(), uri, status, duracaoMs);
                }
            }
            MDC.remove(MDC_CORRELATION_ID);
        }
    }

    private String sanitizarOuGerar(String header) {
        if (header == null || header.isBlank()) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
        String limpo = header.replaceAll("[^a-zA-Z0-9._-]", "");
        if (limpo.isEmpty()) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
        return limpo.length() > MAX_HEADER_LENGTH ? limpo.substring(0, MAX_HEADER_LENGTH) : limpo;
    }

    private boolean ehRecursoEstaticoSwagger(String uri) {
        return uri != null && (uri.startsWith("/swagger-ui") || uri.startsWith("/v3/api-docs"));
    }
}
