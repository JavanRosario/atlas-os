package com.atlasos.atlas_os_backend.presentation.v1.empresa;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import com.atlasos.atlas_os_backend.infrastructure.security.JwtTokenService;
import com.atlasos.atlas_os_backend.presentation.v1.ApiBasePaths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:empresas_it_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-empresas-atlas-os-2026-hs256"
})
@DisplayName("EmpresaController — Onboarding SaaS pelo SUPER_ADMIN (Integracao)")
class EmpresaControllerIntegracaoTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        usuarioRepository.deleteAll();
        empresaRepository.deleteAll();
    }

    @Test
    @DisplayName("SUPER_ADMIN deve cadastrar empresa + gerente inicial atomicamente retornando HTTP 201")
    void deveCadastrarEmpresaComGerenteInicial() throws Exception {
        String validade = Instant.now().plus(30, ChronoUnit.DAYS).toString();

        mockMvc.perform(post(ApiBasePaths.EMPRESA_ROOT)
                        .with(jwtComRole("1", null, "ROLE_SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nomeFantasia": "TechFix Assistência",
                                  "cnpj": "11.222.333/0001-81",
                                  "telefone": "(11) 99999-8888",
                                  "validade": "%s",
                                  "gerenteInicial": {
                                    "nome": "Marcos Dono",
                                    "email": "marcos@techfix.com",
                                    "senha": "SenhaGerente123!"
                                  }
                                }
                                """.formatted(validade)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nomeFantasia").value("TechFix Assistência"))
                .andExpect(jsonPath("$.cnpj").value("11222333000181"))
                .andExpect(jsonPath("$.statusAssinatura").value(true));

        Empresa salva = empresaRepository.findByCnpj("11222333000181").orElseThrow();
        Usuario gerente = usuarioRepository.buscarPorEmailNormalizado("marcos@techfix.com").orElseThrow();
        assertThat(gerente.getPerfil()).isEqualTo(PerfilUsuario.GERENTE);
        assertThat(gerente.getEmpresa().getId()).isEqualTo(salva.getId());
        assertThat(passwordEncoder.matches("SenhaGerente123!", gerente.getSenha())).isTrue();
    }

    @Test
    @DisplayName("GERENTE, TECNICO e ATENDENTE devem receber 403 ao acessar /api/v1/empresas")
    void deveBloquearPerfisNaoSuperAdmin() throws Exception {
        mockMvc.perform(get(ApiBasePaths.EMPRESA_ROOT)
                        .with(jwtComRole("10", 1L, "ROLE_GERENTE")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get(ApiBasePaths.EMPRESA_ROOT)
                        .with(jwtComRole("11", 1L, "ROLE_TECNICO")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get(ApiBasePaths.EMPRESA_ROOT)
                        .with(jwtComRole("12", 1L, "ROLE_ATENDENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("deve retornar erro amigavel sem vazar SQL para CNPJ duplicado")
    void deveRejeitarCnpjDuplicado() throws Exception {
        Empresa existente = new Empresa();
        existente.setNomeFantasia("Existente");
        existente.setCnpj("11222333000181");
        existente.setStatusAssinatura(true);
        existente.setValidade(Instant.now().plus(30, ChronoUnit.DAYS));
        empresaRepository.save(existente);

        mockMvc.perform(post(ApiBasePaths.EMPRESA_ROOT)
                        .with(jwtComRole("1", null, "ROLE_SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nomeFantasia": "Nova Duplicada",
                                  "cnpj": "11.222.333/0001-81",
                                  "validade": "%s",
                                  "gerenteInicial": {
                                    "nome": "Outro",
                                    "email": "outro@techfix.com",
                                    "senha": "SenhaGerente123!"
                                  }
                                }
                                """.formatted(Instant.now().plus(30, ChronoUnit.DAYS))))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"))
                .andExpect(content().string(not(containsString("uk_empresa_cnpj"))));
    }

    private JwtRequestPostProcessor jwtComRole(String sub, Long empresaId, String role) {
        return jwt()
                .jwt(b -> {
                    b.subject(sub)
                            .claim(JwtTokenService.CLAIM_TOKEN_TYPE, JwtTokenService.TIPO_ACCESS)
                            .claim(JwtTokenService.CLAIM_AUTHORITIES, List.of(role));
                    if (empresaId != null) {
                        b.claim(JwtTokenService.CLAIM_EMPRESA_ID, empresaId);
                    }
                })
                .authorities(new SimpleGrantedAuthority(role));
    }
}
