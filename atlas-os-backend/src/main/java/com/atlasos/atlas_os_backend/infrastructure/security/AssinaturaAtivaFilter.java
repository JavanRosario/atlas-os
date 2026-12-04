package com.atlasos.atlas_os_backend.infrastructure.security;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import com.atlasos.atlas_os_backend.presentation.exceptionhandler.TipoProblema;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;

@RequiredArgsConstructor
public class AssinaturaAtivaFilter extends OncePerRequestFilter {

    private static final Set<String> METODOS_ESCRITA = Set.of("POST", "PUT", "PATCH", "DELETE");
    private static final Set<String> ROTAS_AUTH_PUBLICAS = Set.of(
            ApiBasePaths.AUTH_ROOT + "/login",
            ApiBasePaths.AUTH_ROOT + "/refresh",
            ApiBasePaths.AUTH_ROOT + "/esqueci-senha",
            ApiBasePaths.AUTH_ROOT + "/redefinir-senha"
    );

    private final SecurityChecks securityChecks;
    private final ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String metodo = request.getMethod();
        if (metodo == null || !METODOS_ESCRITA.contains(metodo.toUpperCase(Locale.ROOT))) {
            return true;
        }
        String servletPath = request.getServletPath();
        return servletPath != null && ROTAS_AUTH_PUBLICAS.contains(servletPath);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!securityChecks.isAutenticado()) {
            filterChain.doFilter(request, response);
            return;
        }

        if (securityChecks.assinaturaEmpresaAtiva()) {
            filterChain.doFilter(request, response);
            return;
        }

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN,
                "A assinatura da empresa está inativa ou vencida. Regularize o plano para realizar alterações."
        );
        problem.setTitle(TipoProblema.ASSINATURA_IRREGULAR.getTitulo());
        problem.setType(TipoProblema.ASSINATURA_IRREGULAR.getUri());
        try {
            problem.setInstance(new URI(null, null, request.getRequestURI(), null));
        } catch (Exception ignored) {
            // Ignora URI malformada
        }
        problem.setProperty("timestamp", Instant.now());

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), problem);
    }
}
