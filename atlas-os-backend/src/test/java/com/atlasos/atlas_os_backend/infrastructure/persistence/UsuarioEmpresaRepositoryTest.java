package com.atlasos.atlas_os_backend.infrastructure.persistence;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:atlas_os_flyway_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=none",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=atlas_os",
        "spring.flyway.enabled=true",
        "spring.flyway.create-schema=true",
        "spring.flyway.schemas=atlas_os",
        "spring.flyway.default-schema=atlas_os",
        "spring.flyway.locations=classpath:db/migration"
})
@DisplayName("UsuarioEmpresaRepository — Migrations V003..V005, catálogo, persistência e isolamento multi-tenant")
class UsuarioEmpresaRepositoryTest {

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void limparBanco() {
        usuarioRepository.deleteAll();
        empresaRepository.deleteAll();
    }

    @Nested
    @DisplayName("Schema Flyway V003, V004 e V005")
    class SchemaFlyway {

        @Test
        @DisplayName("Deve criar tabelas empresa e usuario com todas as colunas esperadas no schema atlas_os")
        void deveCriarTabelasEmpresaEUsuarioComColunasEsperadasViaFlyway() {
            List<String> colunasEmpresa = jdbcTemplate.queryForList(
                    "SELECT LOWER(column_name) FROM information_schema.columns " +
                            "WHERE LOWER(table_schema) = 'atlas_os' AND LOWER(table_name) = 'empresa'",
                    String.class
            );

            List<String> colunasUsuario = jdbcTemplate.queryForList(
                    "SELECT LOWER(column_name) FROM information_schema.columns " +
                            "WHERE LOWER(table_schema) = 'atlas_os' AND LOWER(table_name) = 'usuario'",
                    String.class
            );

            assertThat(colunasEmpresa).containsExactlyInAnyOrder(
                    "cd_empresa",
                    "nm_nome_fantasia",
                    "nm_cnpj",
                    "nm_telefone",
                    "nm_logo_url",
                    "bo_assinatura",
                    "dt_validade"
            );

            assertThat(colunasUsuario).containsExactlyInAnyOrder(
                    "cd_usuario",
                    "nm_nome",
                    "nm_email",
                    "nm_password",
                    "nm_role",
                    "empresa_id"
            );
        }

        @Test
        @DisplayName("Deve criar constraint única uk_usuario_email em nm_email e FK fk_usuario_empresa")
        void deveCriarConstraintUnicaUkUsuarioEmailEFkUsuarioEmpresa() {
            List<String> constraintsUnicas = jdbcTemplate.queryForList(
                    "SELECT LOWER(constraint_name) FROM information_schema.table_constraints " +
                            "WHERE LOWER(table_schema) = 'atlas_os' " +
                            "AND LOWER(table_name) = 'usuario' " +
                            "AND UPPER(constraint_type) = 'UNIQUE'",
                    String.class
            );

            List<String> colunasUkUsuarioEmail = jdbcTemplate.queryForList(
                    "SELECT LOWER(column_name) FROM information_schema.key_column_usage " +
                            "WHERE LOWER(table_schema) = 'atlas_os' " +
                            "AND LOWER(table_name) = 'usuario' " +
                            "AND LOWER(constraint_name) = 'uk_usuario_email'",
                    String.class
            );

            List<String> constraintsFk = jdbcTemplate.queryForList(
                    "SELECT LOWER(constraint_name) FROM information_schema.table_constraints " +
                            "WHERE LOWER(table_schema) = 'atlas_os' " +
                            "AND LOWER(table_name) = 'usuario' " +
                            "AND UPPER(constraint_type) = 'FOREIGN KEY'",
                    String.class
            );

            assertThat(constraintsUnicas).contains("uk_usuario_email");
            assertThat(colunasUkUsuarioEmail).containsExactly("nm_email");
            assertThat(constraintsFk).contains("fk_usuario_empresa");
        }

        @Test
        @DisplayName("Deve criar índice idx_usuario_empresa_id sobre a coluna empresa_id")
        void deveCriarIndiceIdxUsuarioEmpresaId() {
            List<String> indicesUsuario = jdbcTemplate.queryForList(
                    "SELECT LOWER(index_name) FROM information_schema.indexes " +
                            "WHERE LOWER(table_schema) = 'atlas_os' AND LOWER(table_name) = 'usuario'",
                    String.class
            );

            List<String> colunasIndice = jdbcTemplate.queryForList(
                    "SELECT LOWER(column_name) FROM information_schema.index_columns " +
                            "WHERE LOWER(table_schema) = 'atlas_os' " +
                            "AND LOWER(table_name) = 'usuario' " +
                            "AND LOWER(index_name) = 'idx_usuario_empresa_id'",
                    String.class
            );

            assertThat(indicesUsuario).contains("idx_usuario_empresa_id");
            assertThat(colunasIndice).containsExactly("empresa_id");
        }
    }

    @Nested
    @DisplayName("Persistência, busca por e-mail e papéis")
    class PersistenciaEBusca {

        @ParameterizedTest(name = "Deve persistir e recuperar usuário com papel {0} e autoridade ROLE_{0}")
        @EnumSource(PerfilUsuario.class)
        @DisplayName("Deve salvar e buscar via findByEmail retornando getUsername() e ROLE_<PERFIL> para os 4 papéis")
        void devePersistirEBuscarUsuarioPorEmailParaTodosOsPerfis(PerfilUsuario perfil) {
            Empresa empresa = perfil.exigeEmpresa()
                    ? empresaRepository.saveAndFlush(criarEmpresa("Atlas Tech", "12345678000199"))
                    : null;

            if (empresa != null) {
                assertThat(empresa.getId()).isNotNull();
                assertThat(empresaRepository.findByCnpj("12345678000199")).isPresent();
                assertThat(empresaRepository.existsByCnpj("12345678000199")).isTrue();
            }

            String email = perfil.name().toLowerCase(Locale.ROOT) + "@atlasos.com";
            Usuario usuarioSalvo = usuarioRepository.saveAndFlush(
                    criarUsuario("Operador " + perfil.name(), email, "{bcrypt}hash-seguro", perfil, empresa)
            );

            assertThat(usuarioSalvo.getId()).isNotNull();

            Optional<Usuario> encontrado = usuarioRepository.findByEmail(email);
            assertThat(encontrado).isPresent();
            assertThat(encontrado.get().getNome()).isEqualTo("Operador " + perfil.name());
            assertThat(encontrado.get().getEmail()).isEqualTo(email);
            assertThat(encontrado.get().getUsername()).isEqualTo(email);
            assertThat(encontrado.get().getPerfil()).isEqualTo(perfil);
            assertThat(encontrado.get().getAuthorities())
                    .extracting(GrantedAuthority::getAuthority)
                    .containsExactly("ROLE_" + perfil.name());
            if (empresa != null) {
                assertThat(encontrado.get().getEmpresa()).isNotNull();
                assertThat(encontrado.get().getEmpresa().getId()).isEqualTo(empresa.getId());
            } else {
                assertThat(encontrado.get().getEmpresa()).isNull();
            }
            assertThat(usuarioRepository.existsByEmail(email)).isTrue();
        }

        @Test
        @DisplayName("Deve persistir e buscar e-mail normalizado ignorando caixa e espaços Unicode")
        void devePersistirEBuscarEmailNormalizadoEmMinusculasESemEspacos() {
            Empresa empresa = empresaRepository.saveAndFlush(criarEmpresa("Atlas Tech", "22222222000199"));

            Usuario usuarioSalvo = usuarioRepository.saveAndFlush(
                    criarUsuario("Maria Técnica", "\u00A0 Maria.Tecnica@AtlasOS.COM \u00A0", "hash-maria", PerfilUsuario.TECNICO, empresa)
            );

            String emailNoBanco = jdbcTemplate.queryForObject(
                    "SELECT nm_email FROM atlas_os.usuario WHERE cd_usuario = ?",
                    String.class,
                    usuarioSalvo.getId()
            );

            assertThat(emailNoBanco).isEqualTo("maria.tecnica@atlasos.com");
            assertThat(usuarioRepository.buscarPorEmailNormalizado("  MARIA.TECNICA@ATLASOS.COM\u00A0")).isPresent();
            assertThat(usuarioRepository.existePorEmailNormalizado("  Maria.Tecnica@AtlasOS.com ")).isTrue();
            assertThat(usuarioRepository.buscarPorEmailNormalizado("   ")).isEmpty();
            assertThat(usuarioRepository.existePorEmailNormalizado(null)).isFalse();
        }

        @Test
        @DisplayName("Deve retornar vazio quando e-mail ou CNPJ não existir")
        void deveRetornarVazioQuandoEmailOuCnpjNaoExistir() {
            assertThat(usuarioRepository.findByEmail("inexistente@atlasos.com")).isEmpty();
            assertThat(usuarioRepository.existsByEmail("inexistente@atlasos.com")).isFalse();
            assertThat(empresaRepository.findByCnpj("00000000000000")).isEmpty();
            assertThat(empresaRepository.existsByCnpj("00000000000000")).isFalse();
        }

        @Test
        @DisplayName("Deve rejeitar e-mail duplicado exato violando uk_usuario_email")
        void deveRejeitarEmailDuplicado() {
            Empresa empresa = empresaRepository.saveAndFlush(criarEmpresa("Atlas Tech", "11111111000100"));
            usuarioRepository.saveAndFlush(
                    criarUsuario("Primeiro", "duplicado@atlasos.com", "hash1", PerfilUsuario.ATENDENTE, empresa));

            Usuario duplicado = criarUsuario(
                    "Segundo", "duplicado@atlasos.com", "hash2", PerfilUsuario.GERENTE, empresa);

            assertThatThrownBy(() -> usuarioRepository.saveAndFlush(duplicado))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        @DisplayName("Deve rejeitar e-mail duplicado mesmo variando maiúsculas e espaços Unicode")
        void deveRejeitarEmailDuplicadoComVariacaoDeMaiusculasEEspacos() {
            Empresa empresa = empresaRepository.saveAndFlush(criarEmpresa("Atlas Tech", "33333333000100"));
            usuarioRepository.saveAndFlush(
                    criarUsuario("Original", "contato@atlasos.com", "hash1", PerfilUsuario.GERENTE, empresa));

            Usuario duplicadoComVariacao = criarUsuario(
                    "Clone", "\u00A0 CONTATO@AtlasOS.COM \u00A0", "hash2", PerfilUsuario.TECNICO, empresa);

            assertThatThrownBy(() -> usuarioRepository.saveAndFlush(duplicadoComVariacao))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @DisplayName("Invariantes multi-tenant e proteção anti-BOLA/IDOR")
    class IsolamentoMultiTenant {

        @ParameterizedTest(name = "Perfil de loja {0} sem empresa deve ser rejeitado na persistência")
        @EnumSource(value = PerfilUsuario.class, mode = EnumSource.Mode.EXCLUDE, names = "SUPER_ADMIN")
        @DisplayName("Deve rejeitar persistência de GERENTE, TECNICO e ATENDENTE sem empresa")
        void deveRejeitarPapelDeLojaSemEmpresa(PerfilUsuario perfilDeLoja) {
            Usuario semEmpresa = criarUsuario(
                    "Orfão", perfilDeLoja.name().toLowerCase(Locale.ROOT) + "@orfao.com", "hash", perfilDeLoja, null);

            assertThatThrownBy(() -> usuarioRepository.saveAndFlush(semEmpresa))
                    .hasRootCauseInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("Deve rejeitar persistência de SUPER_ADMIN vinculado a uma empresa")
        void deveRejeitarSuperAdminVinculadoAEmpresa() {
            Empresa empresa = empresaRepository.saveAndFlush(criarEmpresa("Loja A", "44444444000100"));
            Usuario superAdminComEmpresa = criarUsuario(
                    "Root Inválido", "root.invalido@atlasos.com", "hash", PerfilUsuario.SUPER_ADMIN, empresa);

            assertThatThrownBy(() -> usuarioRepository.saveAndFlush(superAdminComEmpresa))
                    .hasRootCauseInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("Deve isolar consultas por empresaId bloqueando acesso cross-tenant (anti-BOLA/IDOR)")
        void deveIsolarConsultasPorEmpresaId() {
            Empresa empresaA = empresaRepository.saveAndFlush(criarEmpresa("Loja A", "55555555000100"));
            Empresa empresaB = empresaRepository.saveAndFlush(criarEmpresa("Loja B", "66666666000100"));

            Usuario usuarioA = usuarioRepository.saveAndFlush(
                    criarUsuario("Técnico A", "tecnico.a@loja.com", "hashA", PerfilUsuario.TECNICO, empresaA));
            usuarioRepository.saveAndFlush(
                    criarUsuario("Gerente B", "gerente.b@loja.com", "hashB", PerfilUsuario.GERENTE, empresaB));
            usuarioRepository.saveAndFlush(
                    criarUsuario("Root", "root@plataforma.com", "hashRoot", PerfilUsuario.SUPER_ADMIN, null));

            assertThat(usuarioRepository.findByIdAndEmpresaId(usuarioA.getId(), empresaA.getId())).isPresent();
            assertThat(usuarioRepository.findByIdAndEmpresaId(usuarioA.getId(), empresaB.getId())).isEmpty();
            assertThat(usuarioRepository.existsByIdAndEmpresaId(usuarioA.getId(), empresaA.getId())).isTrue();
            assertThat(usuarioRepository.existsByIdAndEmpresaId(usuarioA.getId(), empresaB.getId())).isFalse();

            Page<Usuario> paginaEmpresaA = usuarioRepository.findAllByEmpresaId(empresaA.getId(), PageRequest.of(0, 10));
            assertThat(paginaEmpresaA.getContent())
                    .extracting(Usuario::getEmail)
                    .containsExactly("tecnico.a@loja.com");
        }
    }

    private Empresa criarEmpresa(String nomeFantasia, String cnpj) {
        Empresa empresa = new Empresa();
        empresa.setNomeFantasia(nomeFantasia);
        empresa.setCnpj(cnpj);
        empresa.setTelefone("999999999");
        empresa.setStatusAssinatura(true);
        empresa.setValidade(Instant.parse("2027-12-31T23:59:59Z"));
        return empresa;
    }

    private Usuario criarUsuario(
            String nome, String email, String senha, PerfilUsuario perfil, Empresa empresa) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome);
        usuario.setEmail(email);
        usuario.setSenha(senha);
        usuario.setPerfil(perfil);
        usuario.setEmpresa(empresa);
        return usuario;
    }
}
