package com.atlasos.atlas_os_backend.infrastructure.persistence;

import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.util.List;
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

    @Test
    void deveCriarTabelasEmpresaEUsuarioComColunasEsperadasViaFlyway() {
        List<String> colunasEmpresa = jdbcTemplate.queryForList(
                "SELECT column_name FROM information_schema.columns " +
                        "WHERE table_schema = 'atlas_os' AND table_name = 'empresa'",
                String.class
        );

        List<String> colunasUsuario = jdbcTemplate.queryForList(
                "SELECT column_name FROM information_schema.columns " +
                        "WHERE table_schema = 'atlas_os' AND table_name = 'usuario'",
                String.class
        );

        assertThat(colunasEmpresa).containsExactlyInAnyOrder(
                "cd_empresa",
                "nm_nome_fantasia",
                "nm_cnpj",
                "nm_telefone",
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
    void devePersistirEmpresaEUsuarioEBuscarUsuarioPorEmail() {
        Empresa empresa = criarEmpresa("Atlas Tech", "12345678000199");
        Empresa empresaSalva = empresaRepository.saveAndFlush(empresa);

        assertThat(empresaSalva.getId()).isNotNull();
        assertThat(empresaRepository.findByCnpj("12345678000199")).isPresent();

        Usuario usuario = criarUsuario(
                "Javan", "javan@atlasos.com", "senha-hash", PerfilUsuario.ADMINISTRADOR, empresaSalva);
        Usuario usuarioSalvo = usuarioRepository.saveAndFlush(usuario);

        assertThat(usuarioSalvo.getId()).isNotNull();

        Optional<Usuario> encontrado = usuarioRepository.findByEmail("javan@atlasos.com");
        assertThat(encontrado).isPresent();
        assertThat(encontrado.get().getNome()).isEqualTo("Javan");
        assertThat(encontrado.get().getEmail()).isEqualTo("javan@atlasos.com");
        assertThat(encontrado.get().getUsername()).isEqualTo("javan@atlasos.com");
        assertThat(encontrado.get().getPerfil()).isEqualTo(PerfilUsuario.ADMINISTRADOR);
        assertThat(encontrado.get().getEmpresa().getId()).isEqualTo(empresaSalva.getId());
        assertThat(usuarioRepository.existsByEmail("javan@atlasos.com")).isTrue();
    }

    @Test
    void deveRetornarVazioQuandoEmailNaoExistir() {
        assertThat(usuarioRepository.findByEmail("inexistente@atlasos.com")).isEmpty();
        assertThat(usuarioRepository.existsByEmail("inexistente@atlasos.com")).isFalse();
    }

    @Test
    void deveRejeitarEmailDuplicado() {
        Empresa empresa = empresaRepository.saveAndFlush(criarEmpresa("Atlas Tech", "11111111000100"));
        usuarioRepository.saveAndFlush(
                criarUsuario("Primeiro", "duplicado@atlasos.com", "hash1", PerfilUsuario.USUARIO, empresa));

        Usuario duplicado = criarUsuario(
                "Segundo", "duplicado@atlasos.com", "hash2", PerfilUsuario.GERENTE, empresa);

        assertThatThrownBy(() -> usuarioRepository.saveAndFlush(duplicado))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void devePermitirUsuarioSemEmpresaQuandoFkForNulavel() {
        Usuario adminPlataforma = criarUsuario(
                "Root", "root@atlasos.com", "hash-root", PerfilUsuario.ADMINISTRADOR, null);

        Usuario salvo = usuarioRepository.saveAndFlush(adminPlataforma);

        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getEmpresa()).isNull();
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
