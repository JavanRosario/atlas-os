package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.exception.CredenciaisInvalidasException;
import com.atlasos.atlas_os_backend.domain.exception.TokenInvalidoException;
import com.atlasos.atlas_os_backend.domain.model.TokenRedefinicaoSenha;
import com.atlasos.atlas_os_backend.domain.repository.TokenRedefinicaoSenhaRepository;
import com.atlasos.atlas_os_backend.domain.model.Usuario;
import com.atlasos.atlas_os_backend.domain.repository.UsuarioRepository;
import com.atlasos.atlas_os_backend.core.security.AuthUserDetailService;
import com.atlasos.atlas_os_backend.core.security.JwtProperties;
import com.atlasos.atlas_os_backend.core.security.JwtTokenService;
import com.atlasos.atlas_os_backend.core.security.VerificationTokenHasher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final JwtProperties jwtProperties;
    private final UsuarioRepository usuarioRepository;
    private final TokenRedefinicaoSenhaRepository tokenRedefinicaoSenhaRepository;
    private final VerificationTokenHasher verificationTokenHasher;
    private final PasswordEncoder passwordEncoder;
    private final NotificadorRedefinicaoSenha notificadorRedefinicaoSenha;
    private final Clock clock;

    public ResultadoAutenticacao autenticar(String email, String senha) {
        String emailNormalizado = AuthUserDetailService.normalizarEmail(email);
        try {
            Authentication autenticacao = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(emailNormalizado, senha));
            Usuario usuario = (Usuario) autenticacao.getPrincipal();
            log.info("Autenticação concluída: usuarioId={} perfil={} empresaId={}",
                    usuario.getId(), usuario.getPerfil(),
                    usuario.getEmpresa() != null ? usuario.getEmpresa().getId() : null);
            return emitirTokens(usuario);
        } catch (AuthenticationException ex) {
            log.warn("Tentativa de autenticação falhou por credenciais inválidas.");
            throw new CredenciaisInvalidasException();
        }
    }

    @Transactional(readOnly = true)
    public ResultadoAutenticacao renovar(String refreshToken) {
        Long usuarioId = jwtTokenService.validarRefreshTokenEExtrairUsuarioId(refreshToken);
        Usuario usuario = usuarioRepository.buscarComEmpresaPorId(usuarioId)
                .orElseThrow(TokenInvalidoException::refreshInvalido);
        log.info("Refresh token renovado: usuarioId={}", usuario.getId());
        return emitirTokens(usuario);
    }

    @Transactional
    public void solicitarRedefinicaoSenha(String email) {
        String emailNormalizado = AuthUserDetailService.normalizarEmail(email);
        if (emailNormalizado.isEmpty()) {
            return;
        }
        usuarioRepository.findByEmail(emailNormalizado).ifPresent(usuario -> {
            tokenRedefinicaoSenhaRepository.deleteAllByUsuarioIdAndUsadoEmIsNull(usuario.getId());

            String tokenPuro = verificationTokenHasher.gerarTokenSeguro();
            String tokenHash = verificationTokenHasher.hash(tokenPuro);
            OffsetDateTime agora = OffsetDateTime.now(clock).withOffsetSameInstant(ZoneOffset.UTC);
            OffsetDateTime expiraEm = agora.plus(jwtProperties.resetTokenExpiration());

            TokenRedefinicaoSenha registro = TokenRedefinicaoSenha.criar(usuario, tokenHash, expiraEm, agora);
            tokenRedefinicaoSenhaRepository.save(registro);

            notificadorRedefinicaoSenha.notificar(usuario.getId(), usuario.getEmail(), tokenPuro, expiraEm);
        });
    }

    @Transactional
    public void redefinirSenha(String tokenPuro, String novaSenha) {
        if (tokenPuro == null || tokenPuro.isBlank()) {
            throw TokenInvalidoException.redefinicaoInvalido();
        }
        String tokenHash = verificationTokenHasher.hash(tokenPuro);
        TokenRedefinicaoSenha registro = tokenRedefinicaoSenhaRepository.findByTokenHash(tokenHash)
                .orElseThrow(TokenInvalidoException::redefinicaoInvalido);

        OffsetDateTime agora = OffsetDateTime.now(clock).withOffsetSameInstant(ZoneOffset.UTC);
        if (!registro.estaValido(agora)) {
            throw TokenInvalidoException.redefinicaoInvalido();
        }

        registro.marcarComoUsado(agora);
        Usuario usuario = registro.getUsuario();
        usuario.setSenha(passwordEncoder.encode(novaSenha));

        tokenRedefinicaoSenhaRepository.save(registro);
        usuarioRepository.save(usuario);
    }

    private ResultadoAutenticacao emitirTokens(Usuario usuario) {
        String accessToken = jwtTokenService.gerarAccessToken(usuario);
        String refreshToken = jwtTokenService.gerarRefreshToken(usuario);
        return new ResultadoAutenticacao(
                accessToken,
                refreshToken,
                "Bearer",
                jwtTokenService.getAccessTokenExpirationSegundos()
        );
    }

    public record ResultadoAutenticacao(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn
    ) {
    }
}
