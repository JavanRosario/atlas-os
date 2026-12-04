package com.atlasos.atlas_os_backend.core.security;

import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OAuth2SecurityChecksImpl")
class OAuth2SecurityChecksImplTest {

    private static final Instant AGORA = Instant.parse("2026-12-03T12:00:00Z");

    @Mock
    private EmpresaRepository empresaRepository;

    private OAuth2SecurityChecksImpl securityChecks;

    @BeforeEach
    void setUp() {
        securityChecks = new OAuth2SecurityChecksImpl(empresaRepository, Clock.fixed(AGORA, ZoneOffset.UTC));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    @DisplayName("deve retornar falso quando nao houver usuario autenticado no contexto")
    void deveRetornarFalsoSemAutenticacao() {
        assertThat(securityChecks.isAutenticado()).isFalse();
        assertThat(securityChecks.getUsuarioId()).isNull();
        assertThat(securityChecks.getEmpresaId()).isNull();
        assertThat(securityChecks.isSuperAdmin()).isFalse();
        assertThat(securityChecks.podeAcessarRecursoDaEmpresa(1L)).isFalse();
        assertThat(securityChecks.podeGerenciarUsuariosDaEmpresa(1L)).isFalse();
        assertThat(securityChecks.assinaturaEmpresaAtiva()).isFalse();
    }

    @Test
    @DisplayName("deve permitir acesso apenas aos recursos da propria empresa para GERENTE e bloquear cross-tenant")
    void deveValidarIsolamentoMultiTenantParaGerente() {
        autenticar("10", 100L, "ROLE_GERENTE");

        assertThat(securityChecks.isAutenticado()).isTrue();
        assertThat(securityChecks.getUsuarioId()).isEqualTo(10L);
        assertThat(securityChecks.getEmpresaId()).isEqualTo(100L);
        assertThat(securityChecks.isGerente()).isTrue();
        assertThat(securityChecks.isSuperAdmin()).isFalse();
        assertThat(securityChecks.pertenceAEmpresa(100L)).isTrue();
        assertThat(securityChecks.pertenceAEmpresa(200L)).isFalse();
        assertThat(securityChecks.podeAcessarRecursoDaEmpresa(100L)).isTrue();
        assertThat(securityChecks.podeAcessarRecursoDaEmpresa(200L)).isFalse();
        assertThat(securityChecks.podeGerenciarUsuariosDaEmpresa(100L)).isTrue();
        assertThat(securityChecks.podeGerenciarUsuariosDaEmpresa(200L)).isFalse();
        assertThat(securityChecks.isProprioUsuario(10L)).isTrue();
        assertThat(securityChecks.isProprioUsuario(99L)).isFalse();
    }

    @Test
    @DisplayName("deve bloquear gerenciamento de usuarios para TECNICO mesmo na propria empresa")
    void deveBloquearGerenciamentoParaTecnico() {
        autenticar("20", 100L, "ROLE_TECNICO");

        assertThat(securityChecks.podeAcessarRecursoDaEmpresa(100L)).isTrue();
        assertThat(securityChecks.podeGerenciarUsuariosDaEmpresa(100L)).isFalse();
    }

    @Test
    @DisplayName("deve liberar acesso global e assinatura ativa para SUPER_ADMIN")
    void deveLiberarAcessoGlobalParaSuperAdmin() {
        autenticar("1", null, "ROLE_SUPER_ADMIN");

        assertThat(securityChecks.isSuperAdmin()).isTrue();
        assertThat(securityChecks.podeAcessarRecursoDaEmpresa(999L)).isTrue();
        assertThat(securityChecks.podeGerenciarUsuariosDaEmpresa(999L)).isTrue();
        assertThat(securityChecks.assinaturaEmpresaAtiva()).isTrue();
    }

    @Test
    @DisplayName("deve validar assinatura ativa, inativa e vencida corretamente")
    void deveValidarStatusEValidadeDaAssinatura() {
        autenticar("10", 100L, "ROLE_GERENTE");

        Empresa ativa = criarEmpresa(100L, true, AGORA.plus(5, ChronoUnit.DAYS));
        when(empresaRepository.findById(100L)).thenReturn(Optional.of(ativa));
        assertThat(securityChecks.assinaturaEmpresaAtiva()).isTrue();

        Empresa inativa = criarEmpresa(100L, false, AGORA.plus(5, ChronoUnit.DAYS));
        when(empresaRepository.findById(100L)).thenReturn(Optional.of(inativa));
        assertThat(securityChecks.assinaturaEmpresaAtiva()).isFalse();

        Empresa vencida = criarEmpresa(100L, true, AGORA.minus(1, ChronoUnit.SECONDS));
        when(empresaRepository.findById(100L)).thenReturn(Optional.of(vencida));
        assertThat(securityChecks.assinaturaEmpresaAtiva()).isFalse();
    }

    @Test
    @DisplayName("deve retornar empresaId do header X-Empresa-Id para SUPER_ADMIN sem empresaId no JWT")
    void deveRetornarEmpresaIdDoHeaderQuandoSuperAdminSemEmpresaNoJwt() {
        autenticar("1", null, "ROLE_SUPER_ADMIN");
        definirHeaderEmpresaId("42");

        assertThat(securityChecks.getEmpresaId()).isEqualTo(42L);
    }

    @Test
    @DisplayName("deve ignorar header X-Empresa-Id e manter empresaId do JWT para GERENTE e TECNICO")
    void deveIgnorarHeaderXEmpresaIdQuandoGerenteOuTecnicoPossuirEmpresaNoJwt() {
        definirHeaderEmpresaId("2");

        autenticar("10", 1L, "ROLE_GERENTE");
        assertThat(securityChecks.getEmpresaId()).isEqualTo(1L);

        autenticar("20", 1L, "ROLE_TECNICO");
        assertThat(securityChecks.getEmpresaId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("deve retornar null para ATENDENTE sem empresaId no JWT mesmo com header X-Empresa-Id")
    void deveRetornarNullQuandoAtendenteSemEmpresaNoJwtEnviarHeaderXEmpresaId() {
        autenticar("30", null, "ROLE_ATENDENTE");
        definirHeaderEmpresaId("2");

        assertThat(securityChecks.getEmpresaId()).isNull();
    }

    @Test
    @DisplayName("deve retornar null para SUPER_ADMIN com header X-Empresa-Id invalido ou ausente")
    void deveRetornarNullQuandoSuperAdminEnviarHeaderXEmpresaIdInvalido() {
        autenticar("1", null, "ROLE_SUPER_ADMIN");

        for (String valorInvalido : List.of("abc", "0", "-5", "", "   ")) {
            definirHeaderEmpresaId(valorInvalido);
            assertThat(securityChecks.getEmpresaId())
                    .as("Header X-Empresa-Id='%s' deveria resultar em null", valorInvalido)
                    .isNull();
        }

        RequestContextHolder.resetRequestAttributes();
        assertThat(securityChecks.getEmpresaId()).isNull();
    }

    private void definirHeaderEmpresaId(String valor) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (valor != null) {
            request.addHeader(OAuth2SecurityChecksImpl.HEADER_EMPRESA_ID, valor);
        }
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    private void autenticar(String sub, Long empresaId, String role) {
        Jwt.Builder builder = Jwt.withTokenValue("token-teste")
                .header("alg", "HS256")
                .subject(sub)
                .issuedAt(AGORA)
                .expiresAt(AGORA.plus(15, ChronoUnit.MINUTES))
                .claim(JwtTokenService.CLAIM_AUTHORITIES, List.of(role));
        if (empresaId != null) {
            builder.claim(JwtTokenService.CLAIM_EMPRESA_ID, empresaId);
        }
        Jwt jwt = builder.build();
        var auth = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority(role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private Empresa criarEmpresa(Long id, boolean ativa, Instant validade) {
        Empresa empresa = new Empresa();
        empresa.setId(id);
        empresa.setNomeFantasia("Loja Teste");
        empresa.setStatusAssinatura(ativa);
        empresa.setValidade(validade);
        return empresa;
    }
}
