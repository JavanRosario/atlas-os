package com.atlasos.atlas_os_backend.presentation.v1.usuario;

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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:usuarios_it_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-usuarios-atlas-os-2026-hs256"
})
@DisplayName("UsuarioController — Gestao Multi-Tenant de Usuarios e Alteracao de Senha (Integracao)")
class UsuarioControllerIntegracaoTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private MockMvc mockMvc;
    private Empresa empresaA;
    private Empresa empresaB;
    private Usuario gerenteA;
    private Usuario tecnicoA;
    private Usuario tecnicoB;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        usuarioRepository.deleteAll();
        empresaRepository.deleteAll();

        empresaA = salvarEmpresa("Assistencia A", "11111111000101");
        empresaB = salvarEmpresa("Assistencia B", "22222222000102");

        gerenteA = salvarUsuario("Gerente A", "gerente.a@atlasos.com", "SenhaGerente1!", PerfilUsuario.GERENTE, empresaA);
        tecnicoA = salvarUsuario("Tecnico A", "tecnico.a@atlasos.com", "SenhaTecnico1!", PerfilUsuario.TECNICO, empresaA);
        tecnicoB = salvarUsuario("Tecnico B", "tecnico.b@atlasos.com", "SenhaTecnico2!", PerfilUsuario.TECNICO, empresaB);
    }

    @Test
    @DisplayName("GERENTE deve cadastrar TECNICO na propria empresa com HTTP 201 e senha criptografada em BCrypt")
    void deveCadastrarTecnicoComSucesso() throws Exception {
        mockMvc.perform(post(ApiBasePaths.USUARIO_ROOT)
                        .with(jwtUsuario(gerenteA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Lucas Novo",
                                  "email": "Lucas.Novo@AtlasOS.com",
                                  "senha": "SenhaSegura123!",
                                  "perfil": "TECNICO"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nome").value("Lucas Novo"))
                .andExpect(jsonPath("$.email").value("lucas.novo@atlasos.com"))
                .andExpect(jsonPath("$.perfil").value("TECNICO"))
                .andExpect(jsonPath("$.empresaId").value(empresaA.getId()))
                .andExpect(jsonPath("$.senha").doesNotExist());

        Usuario salvo = usuarioRepository.buscarPorEmailNormalizado("lucas.novo@atlasos.com").orElseThrow();
        assertThat(salvo.getEmpresa().getId()).isEqualTo(empresaA.getId());
        assertThat(passwordEncoder.matches("SenhaSegura123!", salvo.getSenha())).isTrue();
    }

    @Test
    @DisplayName("deve retornar erro de negocio sem vazar SQL ao cadastrar email duplicado")
    void deveRejeitarEmailDuplicadoSemVazarSql() throws Exception {
        mockMvc.perform(post(ApiBasePaths.USUARIO_ROOT)
                        .with(jwtUsuario(gerenteA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Duplicado",
                                  "email": "TECNICO.A@atlasos.com",
                                  "senha": "SenhaSegura123!",
                                  "perfil": "ATENDENTE"
                                }
                                """))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"))
                .andExpect(content().string(not(containsString("uk_usuario_email"))));
    }

    @Test
    @DisplayName("GERENTE nunca pode criar SUPER_ADMIN nem acessar usuarios de outra empresa")
    void deveBloquearEscaladaECrossTenant() throws Exception {
        mockMvc.perform(post(ApiBasePaths.USUARIO_ROOT)
                        .with(jwtUsuario(gerenteA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Tentativa Admin",
                                  "email": "root@atlasos.com",
                                  "senha": "SenhaSegura123!",
                                  "perfil": "SUPER_ADMIN"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/errors/acesso-negado"));

        mockMvc.perform(get(ApiBasePaths.USUARIO_ROOT + "/" + tecnicoB.getId())
                        .with(jwtUsuario(gerenteA)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get(ApiBasePaths.USUARIO_ROOT)
                        .with(jwtUsuario(gerenteA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    @DisplayName("GERENTE deve editar usuario da propria empresa mantendo mesmo email sem erro")
    void deveEditarUsuarioDaPropriaEmpresa() throws Exception {
        mockMvc.perform(put(ApiBasePaths.USUARIO_ROOT + "/" + tecnicoA.getId())
                        .with(jwtUsuario(gerenteA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Tecnico A Editado",
                                  "email": "tecnico.a@atlasos.com",
                                  "perfil": "ATENDENTE"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Tecnico A Editado"))
                .andExpect(jsonPath("$.perfil").value("ATENDENTE"));
    }

    @Test
    @DisplayName("TECNICO deve alterar propria senha com HTTP 204 e ser bloqueado ao tentar alterar senha de outro ou listar usuarios")
    void devePermitirTecnicoAlterarPropriaSenhaEBloquearRestante() throws Exception {
        mockMvc.perform(get(ApiBasePaths.USUARIO_ROOT)
                        .with(jwtUsuario(tecnicoA)))
                .andExpect(status().isForbidden());

        mockMvc.perform(put(ApiBasePaths.USUARIO_ROOT + "/" + gerenteA.getId() + "/senha")
                        .with(jwtUsuario(tecnicoA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"senhaAtual":"SenhaTecnico1!","novaSenha":"NovaSenhaForte9!"}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put(ApiBasePaths.USUARIO_ROOT + "/" + tecnicoA.getId() + "/senha")
                        .with(jwtUsuario(tecnicoA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"senhaAtual":"SenhaErrada9!","novaSenha":"NovaSenhaForte9!"}
                                """))
                .andExpect(status().isUnprocessableContent());

        mockMvc.perform(put(ApiBasePaths.USUARIO_ROOT + "/" + tecnicoA.getId() + "/senha")
                        .with(jwtUsuario(tecnicoA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"senhaAtual":"SenhaTecnico1!","novaSenha":"NovaSenhaForte9!"}
                                """))
                .andExpect(status().isNoContent());

        Usuario atualizado = usuarioRepository.findById(tecnicoA.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("NovaSenhaForte9!", atualizado.getSenha())).isTrue();
    }

    private JwtRequestPostProcessor jwtUsuario(Usuario u) {
        String role = u.getPerfil().paraAutoridade().getAuthority();
        return jwt()
                .jwt(builder -> {
                    builder.subject(String.valueOf(u.getId()))
                            .claim(JwtTokenService.CLAIM_TOKEN_TYPE, JwtTokenService.TIPO_ACCESS)
                            .claim(JwtTokenService.CLAIM_AUTHORITIES, List.of(role));
                    if (u.getEmpresa() != null) {
                        builder.claim(JwtTokenService.CLAIM_EMPRESA_ID, u.getEmpresa().getId());
                    }
                })
                .authorities(new SimpleGrantedAuthority(role));
    }

    private Empresa salvarEmpresa(String nome, String cnpj) {
        Empresa e = new Empresa();
        e.setNomeFantasia(nome);
        e.setCnpj(cnpj);
        e.setTelefone("999999999");
        e.setStatusAssinatura(true);
        e.setValidade(Instant.now().plus(30, ChronoUnit.DAYS));
        return empresaRepository.save(e);
    }

    private Usuario salvarUsuario(String nome, String email, String senha, PerfilUsuario perfil, Empresa empresa) {
        Usuario u = new Usuario();
        u.setNome(nome);
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode(senha));
        u.setPerfil(perfil);
        u.setEmpresa(empresa);
        return usuarioRepository.save(u);
    }
}
