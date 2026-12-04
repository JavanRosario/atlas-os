package com.atlasos.atlas_os_backend.application.usuario.management;

import com.atlasos.atlas_os_backend.application.seguranca.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CadastroUsuarioService")
class CadastroUsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private EmpresaRepository empresaRepository;
    @Mock
    private SecurityChecks securityChecks;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CadastroUsuarioService service;

    @Test
    @DisplayName("deve cadastrar tecnico vinculado a empresa do gerente com senha BCrypt")
    void deveCadastrarTecnicoVinculadoAEmpresaDoGerente() {
        Empresa empresaDoGerente = criarEmpresa(10L, "Loja A");

        when(securityChecks.isSuperAdmin()).thenReturn(false);
        when(securityChecks.getEmpresaId()).thenReturn(10L);
        when(empresaRepository.findById(10L)).thenReturn(Optional.of(empresaDoGerente));
        when(usuarioRepository.buscarPorEmailNormalizado("Tecnico@AtlasOS.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("SenhaForte123!")).thenReturn("$2a$10$hashBcrypt");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(50L);
            return u;
        });

        Usuario salvo = service.cadastrar("Joao Tecnico", "Tecnico@AtlasOS.com", "SenhaForte123!", PerfilUsuario.TECNICO, null);

        assertThat(salvo.getId()).isEqualTo(50L);
        assertThat(salvo.getEmail()).isEqualTo("tecnico@atlasos.com");
        assertThat(salvo.getSenha()).isEqualTo("$2a$10$hashBcrypt");
        assertThat(salvo.getEmpresa()).isEqualTo(empresaDoGerente);
        assertThat(salvo.getPerfil()).isEqualTo(PerfilUsuario.TECNICO);
    }

    @Test
    @DisplayName("deve bloquear gerente tentando criar SUPER_ADMIN ou em outra empresa")
    void deveBloquearGerenteCriandoSuperAdminOuEmOutraEmpresa() {
        when(securityChecks.isSuperAdmin()).thenReturn(false);

        assertThatThrownBy(() -> service.cadastrar("Hacker", "h@atlasos.com", "Senha12345!", PerfilUsuario.SUPER_ADMIN, null))
                .isInstanceOf(AccessDeniedException.class);

        when(securityChecks.getEmpresaId()).thenReturn(10L);
        assertThatThrownBy(() -> service.cadastrar("Outro", "o@atlasos.com", "Senha12345!", PerfilUsuario.TECNICO, 999L))
                .isInstanceOf(AccessDeniedException.class);

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve lancar NegocioException quando email ja estiver cadastrado")
    void deveLancarNegocioExceptionParaEmailDuplicado() {
        Empresa empresa = criarEmpresa(10L, "Loja A");
        Usuario existente = criarUsuario(1L, "existente@atlasos.com", PerfilUsuario.ATENDENTE, empresa);

        when(securityChecks.isSuperAdmin()).thenReturn(false);
        when(securityChecks.getEmpresaId()).thenReturn(10L);
        when(empresaRepository.findById(10L)).thenReturn(Optional.of(empresa));
        when(usuarioRepository.buscarPorEmailNormalizado("EXISTENTE@atlasos.com")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.cadastrar("Outro", "EXISTENTE@atlasos.com", "Senha12345!", PerfilUsuario.TECNICO, null))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("e-mail");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve validar duplicidade antes de mutar entidade gerenciada na atualizacao")
    void deveAtualizarUsuarioDaPropriaEmpresa() {
        Empresa empresa = criarEmpresa(10L, "Loja A");
        Usuario alvo = criarUsuario(5L, "antigo@atlasos.com", PerfilUsuario.ATENDENTE, empresa);

        when(securityChecks.isSuperAdmin()).thenReturn(false);
        when(securityChecks.getEmpresaId()).thenReturn(10L);
        when(usuarioRepository.findByIdAndEmpresaId(5L, 10L)).thenReturn(Optional.of(alvo));
        when(usuarioRepository.buscarPorEmailNormalizado("novo@atlasos.com")).thenReturn(Optional.empty());
        when(usuarioRepository.save(alvo)).thenReturn(alvo);

        Usuario atualizado = service.atualizar(5L, "Nome Atualizado", "novo@atlasos.com", PerfilUsuario.TECNICO);

        assertThat(atualizado.getNome()).isEqualTo("Nome Atualizado");
        assertThat(atualizado.getEmail()).isEqualTo("novo@atlasos.com");
        assertThat(atualizado.getPerfil()).isEqualTo(PerfilUsuario.TECNICO);
    }

    @Test
    @DisplayName("deve lancar UsuarioNaoEncontradoException ao buscar usuario de outra empresa")
    void deveFalharAoBuscarUsuarioDeOutraEmpresa() {
        when(securityChecks.isSuperAdmin()).thenReturn(false);
        when(securityChecks.getEmpresaId()).thenReturn(10L);
        when(usuarioRepository.findByIdAndEmpresaId(99L, 10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarOuFalhar(99L))
                .isInstanceOf(UsuarioNaoEncontradoException.class);
    }

    @Test
    @DisplayName("deve alterar propria senha quando senha atual for valida e rejeitar quando invalida")
    void deveValidarAlteracaoDeSenha() {
        Empresa empresa = criarEmpresa(10L, "Loja A");
        Usuario usuario = criarUsuario(7L, "tec@atlasos.com", PerfilUsuario.TECNICO, empresa);
        usuario.setSenha("$2a$10$hashAtual");

        when(usuarioRepository.findById(7L)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("SenhaErrada", "$2a$10$hashAtual")).thenReturn(false);

        assertThatThrownBy(() -> service.alterarSenha(7L, "SenhaErrada", "NovaSenha123!"))
                .isInstanceOf(NegocioException.class);

        when(passwordEncoder.matches("SenhaAtual123!", "$2a$10$hashAtual")).thenReturn(true);
        when(passwordEncoder.encode("NovaSenha123!")).thenReturn("$2a$10$hashNovo");

        service.alterarSenha(7L, "SenhaAtual123!", "NovaSenha123!");

        assertThat(usuario.getSenha()).isEqualTo("$2a$10$hashNovo");
        verify(usuarioRepository).save(usuario);
    }

    private Empresa criarEmpresa(Long id, String nome) {
        Empresa empresa = new Empresa();
        empresa.setId(id);
        empresa.setNomeFantasia(nome);
        return empresa;
    }

    private Usuario criarUsuario(Long id, String email, PerfilUsuario perfil, Empresa empresa) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNome("Usuario");
        u.setEmail(email);
        u.setSenha("$2a$10$hash");
        u.setPerfil(perfil);
        u.setEmpresa(empresa);
        return u;
    }
}
