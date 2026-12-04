package com.atlasos.atlas_os_backend.application.auth.management;

import com.atlasos.atlas_os_backend.application.auth.NotificadorRedefinicaoSenha;
import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.domain.exception.TokenInvalidoException;
import com.atlasos.atlas_os_backend.domain.model.usuario.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.TokenRedefinicaoSenha;
import com.atlasos.atlas_os_backend.domain.model.usuario.TokenRedefinicaoSenhaRepository;
import com.atlasos.atlas_os_backend.domain.model.usuario.Usuario;
import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import com.atlasos.atlas_os_backend.infrastructure.security.JwtProperties;
import com.atlasos.atlas_os_backend.infrastructure.security.JwtTokenService;
import com.atlasos.atlas_os_backend.infrastructure.security.VerificationTokenHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AutenticacaoService")
class AutenticacaoServiceTest {

    private static final Instant AGORA = Instant.parse("2026-12-03T12:00:00Z");

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtTokenService jwtTokenService;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private TokenRedefinicaoSenhaRepository tokenRedefinicaoSenhaRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private NotificadorRedefinicaoSenha notificadorRedefinicaoSenha;

    private final VerificationTokenHasher hasher = new VerificationTokenHasher();
    private final JwtProperties jwtProperties = new JwtProperties(
            "atlas-os-test",
            "chave-secreta-de-testes-unitarios-atlas-os-2026-hs256",
            Duration.ofMinutes(15),
            Duration.ofDays(7),
            Duration.ofMinutes(30)
    );
    private final Clock clockFixo = Clock.fixed(AGORA, ZoneOffset.UTC);

    private AutenticacaoService autenticacaoService;

    @BeforeEach
    void setUp() {
        autenticacaoService = new AutenticacaoService(
                authenticationManager,
                jwtTokenService,
                jwtProperties,
                usuarioRepository,
                tokenRedefinicaoSenhaRepository,
                hasher,
                passwordEncoder,
                notificadorRedefinicaoSenha,
                clockFixo
        );
    }

    @Test
    @DisplayName("deve autenticar usuario com credenciais validas e emitir access e refresh tokens")
    void deveAutenticarComSucesso() {
        Usuario usuario = criarUsuario(10L, "admin@atlasos.com");
        var auth = UsernamePasswordAuthenticationToken.authenticated(usuario, null, usuario.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtTokenService.gerarAccessToken(usuario)).thenReturn("access-jwt");
        when(jwtTokenService.gerarRefreshToken(usuario)).thenReturn("refresh-jwt");
        when(jwtTokenService.getAccessTokenExpirationSegundos()).thenReturn(900L);

        var resultado = autenticacaoService.autenticar("Admin@AtlasOS.com", "SenhaForte123");

        assertThat(resultado.accessToken()).isEqualTo("access-jwt");
        assertThat(resultado.refreshToken()).isEqualTo("refresh-jwt");
        assertThat(resultado.tokenType()).isEqualTo("Bearer");
        assertThat(resultado.expiresIn()).isEqualTo(900L);
    }

    @Test
    @DisplayName("deve lancar CredenciaisInvalidasException sem vazar detalhe quando autenticacao falhar")
    void deveLancarCredenciaisInvalidasQuandoFalhar() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> autenticacaoService.autenticar("admin@atlasos.com", "errada"))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Credenciais inválidas.");
    }

    @Test
    @DisplayName("deve salvar apenas o hash do token de redefinicao e notificar com o token puro")
    void deveSalvarApenasHashDoTokenDeRedefinicao() {
        Usuario usuario = criarUsuario(10L, "admin@atlasos.com");
        when(usuarioRepository.findByEmail("admin@atlasos.com")).thenReturn(Optional.of(usuario));

        autenticacaoService.solicitarRedefinicaoSenha("admin@atlasos.com");

        verify(tokenRedefinicaoSenhaRepository).deleteAllByUsuarioIdAndUsadoEmIsNull(10L);

        ArgumentCaptor<TokenRedefinicaoSenha> registroCaptor = ArgumentCaptor.forClass(TokenRedefinicaoSenha.class);
        verify(tokenRedefinicaoSenhaRepository).save(registroCaptor.capture());

        ArgumentCaptor<String> tokenPuroCaptor = ArgumentCaptor.forClass(String.class);
        verify(notificadorRedefinicaoSenha).notificar(
                eq(10L),
                eq("admin@atlasos.com"),
                tokenPuroCaptor.capture(),
                eq(OffsetDateTime.ofInstant(AGORA, ZoneOffset.UTC).plusMinutes(30))
        );

        String tokenPuro = tokenPuroCaptor.getValue();
        TokenRedefinicaoSenha salvo = registroCaptor.getValue();
        assertThat(salvo.getTokenHash()).isNotEqualTo(tokenPuro);
        assertThat(hasher.corresponde(tokenPuro, salvo.getTokenHash())).isTrue();
    }

    @Test
    @DisplayName("deve ignorar silenciosamente solicitacao de reset para email inexistente")
    void deveIgnorarSilenciosamenteEmailInexistenteNoReset() {
        when(usuarioRepository.findByEmail("desconhecido@atlasos.com")).thenReturn(Optional.empty());

        autenticacaoService.solicitarRedefinicaoSenha("desconhecido@atlasos.com");

        verifyNoInteractions(tokenRedefinicaoSenhaRepository, notificadorRedefinicaoSenha);
    }

    @Test
    @DisplayName("deve redefinir senha com token valido e marca-lo como usado")
    void deveRedefinirSenhaComTokenValido() {
        Usuario usuario = criarUsuario(10L, "admin@atlasos.com");
        String tokenPuro = hasher.gerarTokenSeguro();
        String hash = hasher.hash(tokenPuro);
        OffsetDateTime agoraUtc = OffsetDateTime.ofInstant(AGORA, ZoneOffset.UTC);
        TokenRedefinicaoSenha registro = TokenRedefinicaoSenha.criar(
                usuario, hash, agoraUtc.plusMinutes(20), agoraUtc.minusMinutes(10));

        when(tokenRedefinicaoSenhaRepository.findByTokenHash(hash)).thenReturn(Optional.of(registro));
        when(passwordEncoder.encode("NovaSenha123!")).thenReturn("$2a$10$novoHash");

        autenticacaoService.redefinirSenha(tokenPuro, "NovaSenha123!");

        assertThat(registro.foiUsado()).isTrue();
        assertThat(usuario.getSenha()).isEqualTo("$2a$10$novoHash");
        verify(usuarioRepository).save(usuario);
        verify(tokenRedefinicaoSenhaRepository).save(registro);
    }

    @Test
    @DisplayName("deve rejeitar redefinicao quando token estiver expirado")
    void deveRejeitarTokenExpirado() {
        Usuario usuario = criarUsuario(10L, "admin@atlasos.com");
        String tokenPuro = hasher.gerarTokenSeguro();
        String hash = hasher.hash(tokenPuro);
        OffsetDateTime agoraUtc = OffsetDateTime.ofInstant(AGORA, ZoneOffset.UTC);
        TokenRedefinicaoSenha expirado = TokenRedefinicaoSenha.criar(
                usuario, hash, agoraUtc.minusSeconds(1), agoraUtc.minusMinutes(30));

        when(tokenRedefinicaoSenhaRepository.findByTokenHash(hash)).thenReturn(Optional.of(expirado));

        assertThatThrownBy(() -> autenticacaoService.redefinirSenha(tokenPuro, "NovaSenha123!"))
                .isInstanceOf(TokenInvalidoException.class);

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve rejeitar redefinicao quando token ja tiver sido usado")
    void deveRejeitarTokenJaUsado() {
        Usuario usuario = criarUsuario(10L, "admin@atlasos.com");
        String tokenPuro = hasher.gerarTokenSeguro();
        String hash = hasher.hash(tokenPuro);
        OffsetDateTime agoraUtc = OffsetDateTime.ofInstant(AGORA, ZoneOffset.UTC);
        TokenRedefinicaoSenha usado = TokenRedefinicaoSenha.criar(
                usuario, hash, agoraUtc.plusMinutes(20), agoraUtc.minusMinutes(10));
        usado.marcarComoUsado(agoraUtc.minusMinutes(1));

        when(tokenRedefinicaoSenhaRepository.findByTokenHash(hash)).thenReturn(Optional.of(usado));

        assertThatThrownBy(() -> autenticacaoService.redefinirSenha(tokenPuro, "NovaSenha123!"))
                .isInstanceOf(TokenInvalidoException.class);

        verify(usuarioRepository, never()).save(any());
    }

    private Usuario criarUsuario(Long id, String email) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Javan Admin");
        usuario.setEmail(email);
        usuario.setSenha("$2a$10$hashAtual");
        usuario.setPerfil(PerfilUsuario.ADMINISTRADOR);
        return usuario;
    }
}
