package com.atlasos.atlas_os_backend.presentation.exceptionhandler;

import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeEmUsoException;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.exception.TokenInvalidoException;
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
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.net.URISyntaxException;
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

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ProblemDetail> tratarCredenciaisInvalidas(
            CredenciaisInvalidasException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.UNAUTHORIZED, TipoProblema.CREDENCIAIS_INVALIDAS, ex.getMessage(), request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ProblemDetail> tratarTokenInvalido(
            TokenInvalidoException ex, WebRequest request) {
        HttpStatus status = ex.isAutenticacao() ? HttpStatus.UNAUTHORIZED : HttpStatus.BAD_REQUEST;
        TipoProblema tipo = ex.isAutenticacao()
                ? TipoProblema.TOKEN_INVALIDO
                : TipoProblema.TOKEN_REDEFINICAO_INVALIDO;
        ProblemDetail problem = criarProblemDetail(status, tipo, ex.getMessage(), request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<ProblemDetail> tratarEntidadeNaoEncontrada(
            EntidadeNaoEncontradaException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.NOT_FOUND, TipoProblema.RECURSO_NAO_ENCONTRADO, ex.getMessage(), request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(EntidadeEmUsoException.class)
    public ResponseEntity<ProblemDetail> tratarEntidadeEmUso(
            EntidadeEmUsoException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.CONFLICT, TipoProblema.ENTIDADE_EM_USO, ex.getMessage(), request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<ProblemDetail> tratarNegocio(
            NegocioException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatusCode.valueOf(422), TipoProblema.REGRA_DE_NEGOCIO, ex.getMessage(), request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> tratarIntegridadeDados(
            DataIntegrityViolationException ex, WebRequest request) {
        log.warn("Violação de integridade de dados na requisição {}", extrairInstance(request), ex);
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.CONFLICT, TipoProblema.CONFLITO_DE_DADOS, MSG_CONFLITO_INTEGRIDADE, request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> tratarConflitoConcorrencia(
            ObjectOptimisticLockingFailureException ex, WebRequest request) {
        log.warn("Conflito de lock otimista na requisição {}", extrairInstance(request));
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.CONFLICT, TipoProblema.CONFLITO_CONCORRENCIA, MSG_CONFLITO_CONCORRENCIA, request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> tratarAcessoNegado(
            AccessDeniedException ex, WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.FORBIDDEN, TipoProblema.ACESSO_NEGADO, MSG_ACESSO_NEGADO, request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> tratarParametroTipoInvalido(
            MethodArgumentTypeMismatchException ex, WebRequest request) {
        String detail = String.format(
                "O parâmetro de URL '%s' recebeu um valor em formato inválido.", ex.getName());
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST, TipoProblema.PARAMETRO_INVALIDO, detail, request);
        return responderProblemDetail(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> tratarErroInesperado(
            Exception ex, WebRequest request) {
        log.error("Erro interno inesperado ao processar requisição {}", extrairInstance(request), ex);
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, TipoProblema.ERRO_INTERNO, MSG_ERRO_INTERNO, request);
        return responderProblemDetail(problem);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String mensagem = messageSource.getMessage(fieldError, LocaleContextHolder.getLocale());
            fields.putIfAbsent(fieldError.getField(), mensagem);
        }

        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST, TipoProblema.DADOS_INVALIDOS, MSG_DADOS_INVALIDOS, request);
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
            WebRequest request) {
        log.warn("Payload JSON ilegível ou inválido na requisição {}", extrairInstance(request));
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST, TipoProblema.MENSAGEM_INCOMPREENSIVEL, MSG_CORPO_ILEGIVEL, request);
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
                "O parâmetro obrigatório '%s' não foi informado.", ex.getParameterName());
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.BAD_REQUEST, TipoProblema.PARAMETRO_OBRIGATORIO_AUSENTE, detail, request);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    @Override
    protected ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = criarProblemDetail(
                HttpStatus.NOT_FOUND,
                TipoProblema.RECURSO_NAO_ENCONTRADO,
                "O recurso solicitado não foi encontrado.",
                request);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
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
                : TipoProblema.ERRO_REQUISICAO.getTitulo();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                statusCode, statusCode.is5xxServerError() ? MSG_ERRO_INTERNO : titulo);
        problem.setType(TipoProblema.ERRO_REQUISICAO.getUri());
        problem.setTitle(titulo);
        enriquecerProblemDetail(problem, request);
        return ResponseEntity.status(statusCode)
                .headers(headers)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }

    private ProblemDetail criarProblemDetail(
            HttpStatusCode status,
            TipoProblema tipo,
            String detail,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(tipo.getUri());
        problem.setTitle(tipo.getTitulo());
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
                } catch (URISyntaxException e) {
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
