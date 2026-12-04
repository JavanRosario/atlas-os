package com.atlasos.atlas_os_backend.application.empresa.management;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import com.atlasos.atlas_os_backend.domain.model.empresa.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CadastroEmpresaService")
class CadastroEmpresaServiceTest {

    @Mock
    private EmpresaRepository empresaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CadastroEmpresaService service;

    @Test
    @DisplayName("deve cadastrar empresa e gerente inicial atomicamente normalizando CNPJ e aplicando BCrypt")
    void deveCadastrarEmpresaEGerenteInicial() {
        Instant validade = Instant.now().plus(30, ChronoUnit.DAYS);
        when(empresaRepository.findByCnpj("12345678000199")).thenReturn(Optional.empty());
        when(usuarioRepository.existePorEmailNormalizado("gerente@loja.com")).thenReturn(false);
        when(passwordEncoder.encode("SenhaForte123!")).thenReturn("$2a$10$hashGerente");
        when(empresaRepository.save(any(Empresa.class))).thenAnswer(inv -> {
            Empresa e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        var res = service.cadastrarComGerenteInicial(
                "Loja Central", "12.345.678/0001-99", "(11) 98888-7777", null,
                true, validade, "Ana Gerente", "gerente@loja.com", "SenhaForte123!");

        assertThat(res.empresa().getId()).isEqualTo(1L);
        assertThat(res.empresa().getCnpj()).isEqualTo("12345678000199");
        assertThat(res.gerenteInicial().getPerfil()).isEqualTo(PerfilUsuario.GERENTE);
        assertThat(res.gerenteInicial().getEmpresa()).isEqualTo(res.empresa());
        assertThat(res.gerenteInicial().getSenha()).isEqualTo("$2a$10$hashGerente");
    }

    @Test
    @DisplayName("deve rejeitar CNPJ duplicado com NegocioException sem persistir empresa nem gerente")
    void deveRejeitarCnpjDuplicado() {
        Empresa existente = new Empresa();
        existente.setId(5L);
        existente.setCnpj("12345678000199");

        when(empresaRepository.findByCnpj("12345678000199")).thenReturn(Optional.of(existente));

        assertThatThrownBy(() -> service.cadastrarComGerenteInicial(
                "Outra Loja", "12.345.678/0001-99", null, null,
                true, Instant.now().plus(10, ChronoUnit.DAYS),
                "Gerente", "g@loja.com", "Senha12345!"))
                .isInstanceOf(NegocioException.class)
                .hasMessageContaining("CNPJ");

        verify(empresaRepository, never()).save(any());
        verify(usuarioRepository, never()).save(any());
    }
}
