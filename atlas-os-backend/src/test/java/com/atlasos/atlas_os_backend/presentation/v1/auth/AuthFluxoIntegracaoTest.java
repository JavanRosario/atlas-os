package com.atlasos.atlas_os_backend.presentation.v1.auth;

import com.atlasos.atlas_os_backend.application.auth.NotificadorRedefinicaoSenha;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.TokenRedefinicaoSenha;
import com.atlasos.atlas_os_backend.domain.model.usuario.TokenRedefinicaoSenhaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import com.atlasos.atlas_os_backend.infrastructure.security.JwtTokenService;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_it_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-integracao-atlas-os-2026-hs256",
        "atlas.security.jwt.access-token-expiration=PT15M",
        "atlas.security.jwt.refresh-token-expiration=P7D",
        "atlas.security.jwt.reset-token-expiration=PT30M"
})
@DisplayName("Fluxo de Autenticacao JWT, /usuarios/me e Redefinicao de Senha (Integracao)")
class AuthFluxoIntegracaoTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private TokenRedefinicaoSenhaRepository tokenRedefinicaoSenhaRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtDecoder accessJwtDecoder;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotificadorRedefinicaoSenha notificadorRedefinicaoSenha;

    private MockMvc mockMvc;
    private Usuario usuarioTeste;
    private Empresa empresaTeste;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        reset(notificadorRedefinicaoSenha);
        tokenRedefinicaoSenhaRepository.deleteAll();
        usuarioRepository.deleteAll();
        empresaRepository.deleteAll();

        Empresa empresa = new Empresa();
        empresa.setNomeFantasia("Assistencia Tech");
        empresa.setCnpj("12345678000199");
        empresa.setTelefone("999999999");
        empresa.setStatusAssinatura(true);
        empresa.setValidade(Instant.now().plus(30, ChronoUnit.DAYS));
        empresaTeste = empresaRepository.save(empresa);

        Usuario usuario = new Usuario();
        usuario.setNome("Carlos Tecnico");
        usuario.setEmail("carlos@atlasos.com");
        usuario.setSenha(passwordEncoder.encode("SenhaAtual123!"));
        usuario.setPerfil(PerfilUsuario.GERENTE);
        usuario.setEmpresa(empresaTeste);
        usuarioTeste = usuarioRepository.save(usuario);
    }

    @Test
    @DisplayName("deve autenticar com credenciais validas retornando accessToken JWT com sub, empresa_id e authorities e refreshToken")
    void deveAutenticarComCredenciaisValidas() throws Exception {
        MvcResult result = mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"carlos@atlasos.com","senha":"SenhaAtual123!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        Jwt jwt = accessJwtDecoder.decode(body.get("accessToken").asString());

        assertThat(jwt.getSubject()).isEqualTo(String.valueOf(usuarioTeste.getId()));
        assertThat(jwt.<Long>getClaim(JwtTokenService.CLAIM_EMPRESA_ID)).isEqualTo(empresaTeste.getId());
        assertThat(jwt.getClaimAsStringList(JwtTokenService.CLAIM_AUTHORITIES)).containsExactly("ROLE_GERENTE");
        assertThat(jwt.getClaimAsString(JwtTokenService.CLAIM_TOKEN_TYPE)).isEqualTo(JwtTokenService.TIPO_ACCESS);
    }

    @Test
    @DisplayName("deve retornar 401 RFC 9457 sem revelar se falhou email ou senha")
    void deveRetornar401SemRevelarCausa() throws Exception {
        MvcResult senhaErrada = mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"carlos@atlasos.com","senha":"SenhaErrada999!"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas."))
                .andReturn();

        MvcResult emailInexistente = mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"inexistente@atlasos.com","senha":"SenhaAtual123!"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Credenciais inválidas."))
                .andReturn();

        JsonNode body1 = objectMapper.readTree(senhaErrada.getResponse().getContentAsString());
        JsonNode body2 = objectMapper.readTree(emailInexistente.getResponse().getContentAsString());
        assertThat(body1.get("detail").asString()).isEqualTo(body2.get("detail").asString());
        assertThat(body1.get("title").asString()).isEqualTo(body2.get("title").asString());
    }

    @Test
    @DisplayName("deve proteger /usuarios/me contra acesso anonimo e contra uso de refreshToken, e retornar perfil com accessToken")
    void deveConsultarPerfilIdentityBoundEmUsuariosMe() throws Exception {
        mockMvc.perform(get(ApiBasePaths.USUARIO_ROOT + "/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        JsonNode tokens = realizarLogin("carlos@atlasos.com", "SenhaAtual123!");
        String accessToken = tokens.get("accessToken").asString();
        String refreshToken = tokens.get("refreshToken").asString();

        mockMvc.perform(get(ApiBasePaths.USUARIO_ROOT + "/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get(ApiBasePaths.USUARIO_ROOT + "/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuarioTeste.getId()))
                .andExpect(jsonPath("$.nome").value("Carlos Tecnico"))
                .andExpect(jsonPath("$.email").value("carlos@atlasos.com"))
                .andExpect(jsonPath("$.perfil").value("GERENTE"))
                .andExpect(jsonPath("$.empresaId").value(empresaTeste.getId()))
                .andExpect(jsonPath("$.nomeEmpresa").value("Assistencia Tech"))
                .andExpect(jsonPath("$.authorities[0]").value("ROLE_GERENTE"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    @DisplayName("deve renovar tokens apenas com refreshToken valido e rejeitar accessToken no /refresh")
    void deveRenovarTokensComRefreshValido() throws Exception {
        JsonNode tokens = realizarLogin("carlos@atlasos.com", "SenhaAtual123!");
        String accessToken = tokens.get("accessToken").asString();
        String refreshToken = tokens.get("refreshToken").asString();

        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + accessToken + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    @DisplayName("deve salvar apenas hash do token de reset, permitir uso unico e atualizar senha com BCrypt")
    void deveExecutarFluxoCompletoDeResetComHashEUsoUnico() throws Exception {
        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/esqueci-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"carlos@atlasos.com"}
                                """))
                .andExpect(status().isAccepted());

        ArgumentCaptor<String> tokenPuroCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificadorRedefinicaoSenha).notificar(
                eq(usuarioTeste.getId()),
                eq("carlos@atlasos.com"),
                tokenPuroCaptor.capture(),
                any(OffsetDateTime.class)
        );
        String tokenPuro = tokenPuroCaptor.getValue();

        List<TokenRedefinicaoSenha> registros = tokenRedefinicaoSenhaRepository.findAll();
        assertThat(registros).hasSize(1);
        assertThat(registros.getFirst().getTokenHash()).hasSize(64).isNotEqualTo(tokenPuro);

        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenPuro + "\",\"novaSenha\":\"NovaSenhaForte456!\"}"))
                .andExpect(status().isNoContent());

        // Uso unico: segunda tentativa com o mesmo token deve falhar com 400
        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenPuro + "\",\"novaSenha\":\"OutraSenha789!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        // Senha antiga nao funciona mais
        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"carlos@atlasos.com","senha":"SenhaAtual123!"}
                                """))
                .andExpect(status().isUnauthorized());

        // Senha nova autentica com sucesso
        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"carlos@atlasos.com","senha":"NovaSenhaForte456!"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    @DisplayName("deve rejeitar token de reset expirado no endpoint /redefinir-senha")
    void deveRejeitarTokenDeResetExpirado() throws Exception {
        String tokenPuro = "token-expirado-teste-integracao";
        String hash = new com.atlasos.atlas_os_backend.infrastructure.security.VerificationTokenHasher().hash(tokenPuro);
        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);
        TokenRedefinicaoSenha expirado = TokenRedefinicaoSenha.criar(
                usuarioTeste, hash, agora.minusMinutes(1), agora.minusMinutes(31));
        tokenRedefinicaoSenhaRepository.save(expirado);

        mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/redefinir-senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenPuro + "\",\"novaSenha\":\"NovaSenhaForte456!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    private JsonNode realizarLogin(String email, String senha) throws Exception {
        MvcResult result = mockMvc.perform(post(ApiBasePaths.AUTH_ROOT + "/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
