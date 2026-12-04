package com.atlasos.atlas_os_backend.infrastructure.security;

import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthUserDetailService")
class AuthUserDetailServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuthUserDetailService authUserDetailService;

    @Test
    @DisplayName("deve normalizar email com espacos Unicode e maiusculas antes de buscar")
    void deveNormalizarEmailAntesDeBuscar() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("admin@atlasos.com");
        usuario.setSenha("$2a$10$hash");
        usuario.setPerfil(PerfilUsuario.ADMINISTRADOR);

        when(usuarioRepository.findByEmail("admin@atlasos.com")).thenReturn(Optional.of(usuario));

        UserDetails resultado = authUserDetailService.loadUserByUsername("\u00A0  Admin@AtlasOS.COM  \uFEFF");

        assertThat(resultado.getUsername()).isEqualTo("admin@atlasos.com");
        verify(usuarioRepository).findByEmail("admin@atlasos.com");
    }

    @Test
    @DisplayName("deve lancar UsernameNotFoundException com mensagem generica quando usuario nao existir")
    void deveLancarExcecaoGenericaQuandoUsuarioNaoExistir() {
        when(usuarioRepository.findByEmail("naoexiste@atlasos.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authUserDetailService.loadUserByUsername("naoexiste@atlasos.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Credenciais inválidas.");
    }
}
