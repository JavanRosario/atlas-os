package com.atlasos.atlas_os_backend.presentation.exceptionhandler;

import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeEmUsoException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.exception.TokenInvalidoException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeEmUsoException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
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
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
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
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manipulador global de exceções REST padronizado segundo a RFC 9457 ({@link ProblemDetail}).
 * Centraliza a tradução de exceções de domínio, persistência, segurança e validação em
 * {@code application/problem+json} sem expor stack traces, SQL ou detalhes internos ao cliente.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String MSG_ERRO_INTERNO =
            "Ocorreu um erro interno inesperado no sistema. Tente novamente e, se o problema persistir, contate o suporte.";
    private static final String MSG_DADOS_INVALIDOS =
            "Um ou mais campos estão inválidos. Corrija os dados informados e tente novamente.";
    private static final String MSG_CORPO_ILEGIVEL =
            "O corpo da requisição está inválido ou contém propriedades não reconhecidas. Verifique a sintaxe do JSON.";
    private static final String MSG_CONFLITO_INTEGRIDADE =
            "Não foi possível concluir a operação devido a conflito de dados ou registro já existente.";
    private static final String MSG_CONFLITO_CONCORRENCIA =
            "O registro foi atualizado por outra operação simultânea. Recarregue os dados e tente novamente.";
    private static final String MSG_ACESSO_NEGADO =
            "Você não possui permissão para executar esta operação.";

    private final MessageSource messageSource;

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<ProblemDetail> tratarEntidadeNaoEncontrada(
            EntidadeNaoEncontradaException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.NOT_FOUND,
                "/errors/recurso-nao-encontrado",
                "Recurso não encontrado",
                ex.getMessage(),
                request
        );
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(EntidadeEmUsoException.class)
    public ResponseEntity<ProblemDetail> tratarEntidadeEmUso(
            EntidadeEmUsoException ex,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.CONFLICT, "Entidade em uso", ex.getMessage(), request.getRequestURI());
            EntidadeEmUsoException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.CONFLICT,
                "/errors/entidade-em-uso",
                "Entidade em uso",
                ex.getMessage(),
                request
        );
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ProblemDetail> tratarNegocio(
            NegocioException ex,
            HttpServletRequest request
    ) {
        return responder(HttpStatus.BAD_REQUEST, "Violação de regra de negócio", ex.getMessage(), request.getRequestURI());
            NegocioException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatusCode.valueOf(422),
                "/errors/regra-de-negocio",
                "Violação de regra de negócio",
                ex.getMessage(),
                request
        );
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> tratarIntegridadeDados(
            DataIntegrityViolationException ex, WebRequest request) {
        log.warn("Violação de integridade de dados na requisição {}", extrairInstance(request), ex);
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.CONFLICT,
                "/errors/conflito-de-dados",
                "Conflito de dados",
                MSG_CONFLITO_INTEGRIDADE,
                request
        );
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> tratarConflitoConcorrencia(
            ObjectOptimisticLockingFailureException ex, WebRequest request) {
        log.warn("Conflito de lock otimista na requisição {}", extrairInstance(request));
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.CONFLICT,
                "/errors/conflito-concorrencia",
                "Conflito de concorrência",
                MSG_CONFLITO_CONCORRENCIA,
                request
        );
        return responderProblemDetail(problem);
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
            AccessDeniedException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.FORBIDDEN,
                "/errors/acesso-negado",
                "Acesso negado",
                MSG_ACESSO_NEGADO,
                request
        );
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tratarParametroTipoInvalido(
            MethodArgumentTypeMismatchException ex, WebRequest request) {
        String detail = String.format(
                "O parâmetro de URL '%s' recebeu um valor em formato inválido.",
                ex.getName()
        );
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "/errors/parametro-invalido",
                "Parâmetro inválido",
                detail,
                request
        );
        return responderProblemDetail(problem);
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
            Exception ex, WebRequest request) {
        log.error("Erro interno inesperado ao processar requisição {}", extrairInstance(request), ex);
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "/errors/erro-interno",
                "Erro interno do servidor",
                MSG_ERRO_INTERNO,
                request
        );
        return responderProblemDetail(problem);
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
            WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String mensagem = messageSource.getMessage(fieldError, LocaleContextHolder.getLocale());
            fields.putIfAbsent(fieldError.getField(), mensagem);
        }

        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Dados inválidos",
                "Um ou mais campos estão inválidos. Corrija e tente novamente.",
                extrairUri(request)
        );
        problem.setProperty("fields", campos);
                "/errors/dados-invalidos",
                "Dados inválidos",
                MSG_DADOS_INVALIDOS,
                request
        );
        problem.setProperty("fields", fields);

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
            WebRequest request) {
        log.warn("Payload JSON ilegível ou inválido na requisição {}", extrairInstance(request));
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "/errors/mensagem-incompreensivel",
                "Mensagem incompreensível",
                MSG_CORPO_ILEGIVEL,
                request
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        String detail = String.format(
                "O parâmetro obrigatório '%s' não foi informado.",
                ex.getParameterName()
        );
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST,
                "/errors/parametro-obrigatorio-ausente",
                "Parâmetro obrigatório ausente",
                detail,
                request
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
    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.NOT_FOUND,
                "/errors/recurso-nao-encontrado",
                "Recurso não encontrado",
                "O recurso solicitado não foi encontrado.",
                request
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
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
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {
        if (body instanceof ProblemDetail problemDetail) {
            enriquecerProblemDetail(problemDetail, request);
            return ResponseEntity.status(statusCode)
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .body(problemDetail);
        }

        String titulo = statusCode instanceof HttpStatus httpStatus
                ? httpStatus.getReasonPhrase()
                : "Erro na requisição";
        ProblemDetail problem = criarProblemDetail(
                statusCode,
                "/errors/erro-requisicao",
                titulo,
                statusCode.is5xxServerError() ? MSG_ERRO_INTERNO : titulo,
                request
        );
        return ResponseEntity.status(statusCode)
                .headers(headers)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    private ProblemDetail criarProblemDetail(
            HttpStatusCode status,
            String type,
            String title,
            String detail,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(type));
        problem.setTitle(title);
        enriquecerProblemDetail(problem, request);
        return problem;
    }

    private void enriquecerProblemDetail(ProblemDetail problem, WebRequest request) {
        URI instance = extrairInstance(request);
        if (instance != null && problem.getInstance() == null) {
            problem.setInstance(instance);
        }
        if (problem.getProperties() == null || !problem.getProperties().containsKey("timestamp")) {
            problem.setProperty("timestamp", Instant.now());
        }
    }

    private URI extrairInstance(WebRequest request) {
        if (request instanceof ServletWebRequest servletWebRequest) {
            String requestUri = servletWebRequest.getRequest().getRequestURI();
            if (requestUri != null && !requestUri.isBlank()) {
                try {
                    return new URI(null, null, requestUri, null);
                } catch (java.net.URISyntaxException e) {
                    return null;
                }
            }
        }
        return null;
    }

    private ResponseEntity<ProblemDetail> responderProblemDetail(ProblemDetail problem) {
        return ResponseEntity.status(problem.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
