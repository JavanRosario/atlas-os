package com.atlasos.atlas_os_backend.presentation.exceptionhandler;

import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeEmUsoException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.exception.TokenInvalidoException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String BASE_TYPE_URI = "https://atlas-os.com/erros/";

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ProblemDetail> tratarCredenciaisInvalidas(
            CredenciaisInvalidasException ex,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.UNAUTHORIZED, "Credenciais inválidas", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ProblemDetail> tratarTokenInvalido(
            TokenInvalidoException ex,
            HttpServletRequest request
    ) {
        HttpStatus status = ex.isAutenticacao() ? HttpStatus.UNAUTHORIZED : HttpStatus.BAD_REQUEST;
        String titulo = ex.isAutenticacao() ? "Token inválido" : "Solicitação inválida";
        return responder(status, titulo, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<ProblemDetail> tratarEntidadeNaoEncontrada(
            EntidadeNaoEncontradaException ex,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(EntidadeEmUsoException.class)
    public ResponseEntity<ProblemDetail> tratarEntidadeEmUso(
            EntidadeEmUsoException ex,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.CONFLICT, "Entidade em uso", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ProblemDetail> tratarNegocio(
            NegocioException ex,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.BAD_REQUEST, "Violação de regra de negócio", ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> tratarAcessoNegado(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        return responder(
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                "Você não possui permissão para executar esta operação.",
                request.getRequestURI()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> tratarErroInesperado(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Erro interno inesperado na requisição {}", request.getRequestURI(), ex);
        return responder(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro interno inesperado. Tente novamente mais tarde.",
                request.getRequestURI()
        );
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }

        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                "Um ou mais campos estão inválidos. Corrija e tente novamente.",
                extrairUri(request)
        );
        problem.setProperty("fields", campos);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        String uri = extrairUri(request);
        log.warn("Payload JSON ilegível ou inválido na requisição {}", uri);
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Mensagem ilegível",
                "O corpo da requisição está inválido. Verifique a sintaxe e os campos enviados.",
                uri
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    private ResponseEntity<ProblemDetail> responder(
            HttpStatus status,
            String titulo,
            String detalhe,
            String requestUri
    ) {
        ProblemDetail problem = criarProblemDetail(status, titulo, detalhe, requestUri);
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    private ProblemDetail criarProblemDetail(
            HttpStatus status,
            String titulo,
            String detalhe,
            String requestUri
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setTitle(titulo);
        problem.setType(URI.create(BASE_TYPE_URI + status.value()));
        if (requestUri != null && !requestUri.isBlank()) {
            try {
                problem.setInstance(new URI(null, null, requestUri, null));
            } catch (Exception ignored) {
                // Ignora URI malformada
            }
        }
        problem.setProperty("timestamp", OffsetDateTime.now(ZoneOffset.UTC));
        return problem;
    }

    private String extrairUri(WebRequest request) {
        if (request instanceof ServletWebRequest servletWebRequest) {
            return servletWebRequest.getRequest().getRequestURI();
        }
        return null;
    }
}
