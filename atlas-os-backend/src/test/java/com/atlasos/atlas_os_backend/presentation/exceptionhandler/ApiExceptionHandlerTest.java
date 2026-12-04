package com.atlasos.atlas_os_backend.presentation.exceptionhandler;

import com.atlasos.atlas_os_backend.domain.exception.EntidadeEmUsoException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.celular.CelularNaoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("ApiExceptionHandler — RFC 9457 (application/problem+json)")
class ApiExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        StaticMessageSource messageSource = new StaticMessageSource();
        this.mockMvc = MockMvcBuilders.standaloneSetup(new ControladorFalso())
                .setControllerAdvice(new ApiExceptionHandler(messageSource))
                .build();
    }

    @Test
    @DisplayName("Deve retornar 404 com ProblemDetail para entidade não encontrada")
    void deveRetornar404() throws Exception {
        mockMvc.perform(get("/falso/nao-encontrado"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.type").value("/errors/recurso-nao-encontrado"))
                .andExpect(jsonPath("$.instance").value("/falso/nao-encontrado"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    @DisplayName("Deve retornar 409 para entidade em uso")
    void deveRetornar409ParaEntidadeEmUso() throws Exception {
        mockMvc.perform(get("/falso/em-uso"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/entidade-em-uso"));
    }

    @Test
    @DisplayName("Deve retornar 409 sem vazar SQL em violação de integridade")
    void deveRetornar409SemVazarSql() throws Exception {
        mockMvc.perform(get("/falso/integridade"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/errors/conflito-de-dados"))
                .andExpect(content().string(not(containsString("uk_usuario_email"))))
                .andExpect(content().string(not(containsString("insert into"))));
    }

    @Test
    @DisplayName("Deve retornar 409 em conflito de lock otimista")
    void deveRetornar409ParaLockOtimista() throws Exception {
        mockMvc.perform(get("/falso/lock"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/errors/conflito-concorrencia"));
    }

    @Test
    @DisplayName("Deve retornar 422 para violação de regra de negócio")
    void deveRetornar422() throws Exception {
        mockMvc.perform(get("/falso/negocio"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"))
                .andExpect(jsonPath("$.detail").value("Regra violada"));
    }

    @Test
    @DisplayName("Deve retornar 403 para acesso negado")
    void deveRetornar403() throws Exception {
        mockMvc.perform(get("/falso/acesso-negado"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/errors/acesso-negado"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando parâmetro obrigatório estiver ausente")
    void deveRetornar400ParametroAusente() throws Exception {
        mockMvc.perform(get("/falso/parametro"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/parametro-obrigatorio-ausente"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando tipo do parâmetro de URL for inválido")
    void deveRetornar400TipoInvalido() throws Exception {
        mockMvc.perform(get("/falso/numero/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/errors/parametro-invalido"));
    }

    @Test
    @DisplayName("Deve retornar 400 para JSON malformado sem vazar classes internas")
    void deveRetornar400JsonMalformado() throws Exception {
        mockMvc.perform(post("/falso/corpo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ json quebrado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/errors/mensagem-incompreensivel"))
                .andExpect(content().string(not(containsString("com.fasterxml"))))
                .andExpect(content().string(not(containsString("tools.jackson"))));
    }

    @Test
    @DisplayName("Deve retornar 400 com mapa fields na validação de campos")
    void deveRetornar400ComFields() throws Exception {
        mockMvc.perform(get("/falso/validacao"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/errors/dados-invalidos"))
                .andExpect(jsonPath("$.fields.nome").value("Nome é obrigatório"));
    }

    @Test
    @DisplayName("Deve retornar 500 genérico sem vazar detalhes da exceção inesperada")
    void deveRetornar500Generico() throws Exception {
        mockMvc.perform(get("/falso/erro"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("/errors/erro-interno"))
                .andExpect(content().string(not(containsString("segredo-interno"))));
    }

    @RestController
    static class ControladorFalso {

        @GetMapping("/falso/nao-encontrado")
        void naoEncontrado() {
            throw new CelularNaoEncontradoException(99L);
        }

        @GetMapping("/falso/em-uso")
        void emUso() {
            throw new EntidadeEmUsoException("Registro em uso");
        }

        @GetMapping("/falso/integridade")
        void integridade() {
            throw new DataIntegrityViolationException(
                    "insert into usuario ... violates constraint uk_usuario_email");
        }

        @GetMapping("/falso/lock")
        void lock() {
            throw new ObjectOptimisticLockingFailureException(Object.class, 1L);
        }

        @GetMapping("/falso/negocio")
        void negocio() {
            throw new NegocioException("Regra violada");
        }

        @GetMapping("/falso/acesso-negado")
        void acessoNegado() {
            throw new AccessDeniedException("negado");
        }

        @GetMapping("/falso/parametro")
        void parametro(@RequestParam String obrigatorio) {
        }

        @GetMapping("/falso/numero/{id}")
        void numero(@PathVariable Long id) {
        }

        @PostMapping("/falso/corpo")
        void corpo(@RequestBody Map<String, Object> corpo) {
        }

        @GetMapping("/falso/validacao")
        void validacao() throws Exception {
            BeanPropertyBindingResult resultado = new BeanPropertyBindingResult(new Object(), "entrada");
            resultado.addError(new FieldError("entrada", "nome", "Nome é obrigatório"));
            MethodParameter parametro = new MethodParameter(
                    ControladorFalso.class.getDeclaredMethod("parametro", String.class), 0);
            throw new MethodArgumentNotValidException(parametro, resultado);
        }

        @GetMapping("/falso/erro")
        void erro() {
            throw new IllegalStateException("segredo-interno");
        }
    }
}
