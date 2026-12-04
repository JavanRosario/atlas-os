package com.atlasos.atlas_os_backend.infrastructure.security;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.infrastructure.security.SecurityAnnotations.CheckSecurity;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Import(SegurancaMatrizIntegracaoTest.ControladorSegurancaTesteConfig.class)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:sec_matriz_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-matriz-seguranca-atlas-os-2026"
})
@DisplayName("Matriz de Seguranca: 401, 403 papel, cross-tenant e assinatura vencida/inativa")
class SegurancaMatrizIntegracaoTest {

    private static final String BASE = ApiBasePaths.ROOT + "/seguranca-teste";

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private EmpresaRepository empresaRepository;

    private MockMvc mockMvc;
    private Empresa empresaAtiva;
    private Empresa empresaB;
    private Empresa empresaVencida;
    private Empresa empresaInativa;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        empresaRepository.deleteAll();
        empresaAtiva = salvarEmpresa("Empresa A Ativa", "11111111000101", true, Instant.now().plus(30, ChronoUnit.DAYS));
        empresaB = salvarEmpresa("Empresa B Ativa", "22222222000102", true, Instant.now().plus(30, ChronoUnit.DAYS));
        empresaVencida = salvarEmpresa("Empresa Vencida", "33333333000103", true, Instant.now().minus(1, ChronoUnit.DAYS));
        empresaInativa = salvarEmpresa("Empresa Inativa", "44444444000104", false, Instant.now().plus(30, ChronoUnit.DAYS));
    }

    @Test
    @DisplayName("401: deve bloquear requisicao sem token em rotas /api/v1/**")
    void deveRetornar401SemToken() throws Exception {
        mockMvc.perform(get(BASE + "/empresas/" + empresaAtiva.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/nao-autenticado"));
    }

    @Test
    @DisplayName("403 papel insuficiente: TECNICO nao pode acessar rota de SUPER_ADMIN nem gerenciar usuarios")
    void deveRetornar403QuandoPapelInsuficiente() throws Exception {
        mockMvc.perform(get(BASE + "/admin-global")
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_TECNICO")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/acesso-negado"));

        mockMvc.perform(post(BASE + "/empresas/" + empresaAtiva.getId() + "/usuarios")
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_TECNICO")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/acesso-negado"));
    }

    @Test
    @DisplayName("403 cross-tenant: usuario da Empresa A nao pode ler nem editar recurso da Empresa B")
    void deveBloquearAcessoCrossTenant() throws Exception {
        mockMvc.perform(get(BASE + "/empresas/" + empresaB.getId())
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_GERENTE")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/acesso-negado"));

        mockMvc.perform(put(BASE + "/empresas/" + empresaB.getId())
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_GERENTE")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/acesso-negado"));
    }

    @Test
    @DisplayName("403 assinatura vencida/inativa: bloqueia POST/PUT/DELETE com ProblemDetail assinatura-irregular e libera GET")
    void deveBloquearEscritaParaEmpresaComAssinaturaIrregular() throws Exception {
        // Assinatura vencida: POST, PUT e DELETE bloqueados com 403 assinatura-irregular
        mockMvc.perform(post(BASE + "/empresas/" + empresaVencida.getId())
                        .with(jwtUsuario("20", empresaVencida.getId(), "ROLE_GERENTE")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/assinatura-irregular"))
                .andExpect(jsonPath("$.title").value("Assinatura irregular"));

        mockMvc.perform(put(BASE + "/empresas/" + empresaVencida.getId())
                        .with(jwtUsuario("20", empresaVencida.getId(), "ROLE_GERENTE")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/errors/assinatura-irregular"));

        mockMvc.perform(delete(BASE + "/empresas/" + empresaVencida.getId())
                        .with(jwtUsuario("20", empresaVencida.getId(), "ROLE_GERENTE")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/errors/assinatura-irregular"));

        // Assinatura inativa: POST bloqueado
        mockMvc.perform(post(BASE + "/empresas/" + empresaInativa.getId())
                        .with(jwtUsuario("30", empresaInativa.getId(), "ROLE_GERENTE")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/errors/assinatura-irregular"));

        // Leitura (GET) continua liberada para a propria empresa
        mockMvc.perform(get(BASE + "/empresas/" + empresaVencida.getId())
                        .with(jwtUsuario("20", empresaVencida.getId(), "ROLE_GERENTE")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("200 autorizado: GERENTE da mesma empresa ativa e SUPER_ADMIN acessam normalmente")
    void devePermitirAcessoAutorizado() throws Exception {
        mockMvc.perform(get(BASE + "/empresas/" + empresaAtiva.getId())
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_GERENTE")))
                .andExpect(status().isOk());

        mockMvc.perform(post(BASE + "/empresas/" + empresaAtiva.getId())
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_GERENTE")))
                .andExpect(status().isOk());

        mockMvc.perform(post(BASE + "/empresas/" + empresaAtiva.getId() + "/usuarios")
                        .with(jwtUsuario("10", empresaAtiva.getId(), "ROLE_GERENTE")))
                .andExpect(status().isOk());

        mockMvc.perform(get(BASE + "/admin-global")
                        .with(jwtUsuario("1", null, "ROLE_SUPER_ADMIN")))
                .andExpect(status().isOk());

        mockMvc.perform(delete(BASE + "/empresas/" + empresaVencida.getId())
                        .with(jwtUsuario("1", null, "ROLE_SUPER_ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("CORS: deve aceitar preflight da origem permitida e bloquear origem nao autorizada")
    void deveValidarPoliticaCors() throws Exception {
        mockMvc.perform(options(ApiBasePaths.AUTH_ROOT + "/login")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));

        mockMvc.perform(options(ApiBasePaths.AUTH_ROOT + "/login")
                        .header(HttpHeaders.ORIGIN, "https://origem-nao-autorizada.example.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwtUsuario(
            String sub,
            Long empresaId,
            String role
    ) {
        return jwt()
                .jwt(builder -> {
                    builder.subject(sub)
                            .claim(JwtTokenService.CLAIM_TOKEN_TYPE, JwtTokenService.TIPO_ACCESS)
                            .claim(JwtTokenService.CLAIM_AUTHORITIES, List.of(role));
                    if (empresaId != null) {
                        builder.claim(JwtTokenService.CLAIM_EMPRESA_ID, empresaId);
                    }
                })
                .authorities(new SimpleGrantedAuthority(role));
    }

    private Empresa salvarEmpresa(String nome, String cnpj, boolean ativa, Instant validade) {
        Empresa empresa = new Empresa();
        empresa.setNomeFantasia(nome);
        empresa.setCnpj(cnpj);
        empresa.setTelefone("999999999");
        empresa.setStatusAssinatura(ativa);
        empresa.setValidade(validade);
        return empresaRepository.save(empresa);
    }

    @TestConfiguration
    static class ControladorSegurancaTesteConfig {

        @RestController
        @RequestMapping(BASE)
        static class SegurancaTesteController {

            @CheckSecurity.SuperAdmin
            @GetMapping("/admin-global")
            String adminGlobal() {
                return "ok";
            }

            @CheckSecurity.Empresa.PodeAcessar
            @GetMapping("/empresas/{empresaId}")
            String consultarEmpresa(@PathVariable Long empresaId) {
                return "ok-" + empresaId;
            }

            @CheckSecurity.Empresa.PodeAlterar
            @PostMapping("/empresas/{empresaId}")
            String criarNaEmpresa(@PathVariable Long empresaId) {
                return "criado-" + empresaId;
            }

            @CheckSecurity.Empresa.PodeAlterar
            @PutMapping("/empresas/{empresaId}")
            String atualizarNaEmpresa(@PathVariable Long empresaId) {
                return "atualizado-" + empresaId;
            }

            @CheckSecurity.Empresa.PodeAlterar
            @DeleteMapping("/empresas/{empresaId}")
            String removerNaEmpresa(@PathVariable Long empresaId) {
                return "removido-" + empresaId;
            }

            @CheckSecurity.Usuarios.PodeGerenciar
            @PostMapping("/empresas/{empresaId}/usuarios")
            String gerenciarUsuarios(@PathVariable Long empresaId) {
                return "gerenciado-" + empresaId;
            }
        }
    }
}
