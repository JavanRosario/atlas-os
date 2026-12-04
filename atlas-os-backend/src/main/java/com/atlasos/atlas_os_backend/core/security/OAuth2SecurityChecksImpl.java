package com.atlasos.atlas_os_backend.core.security;

import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.model.PerfilUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigInteger;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Service("securityChecks")
@RequiredArgsConstructor
public class OAuth2SecurityChecksImpl implements SecurityChecks {

    public static final String HEADER_EMPRESA_ID = "X-Empresa-Id";

    private static final String ROLE_SUPER_ADMIN = PerfilUsuario.SUPER_ADMIN.paraAutoridade().getAuthority();
    private static final String ROLE_GERENTE = PerfilUsuario.GERENTE.paraAutoridade().getAuthority();

    private final EmpresaRepository empresaRepository;
    private final Clock clock;

    @Override
    public boolean isAutenticado() {
        Authentication auth = getAuthentication();
        return auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Jwt;
    }

    @Override
    public Long getUsuarioId() {
        return extrairJwt()
                .map(Jwt::getSubject)
                .map(this::converterLongSeguro)
                .orElse(null);
    }

    @Override
    public Long getEmpresaId() {
        Long empresaDoToken = extrairJwt()
                .map(jwt -> jwt.getClaim(JwtTokenService.CLAIM_EMPRESA_ID))
                .map(this::converterObjetoParaLong)
                .orElse(null);

        if (empresaDoToken != null) {
            return empresaDoToken;
        }

        if (isSuperAdmin()) {
            return extrairEmpresaIdDoHeader();
        }

        return null;
    }

    @Override
    public boolean isSuperAdmin() {
        return temAutoridade(ROLE_SUPER_ADMIN);
    }

    @Override
    public boolean isGerente() {
        return temAutoridade(ROLE_GERENTE);
    }

    @Override
    public boolean temAutoridade(String autoridade) {
        if (!isAutenticado() || autoridade == null || autoridade.isBlank()) {
            return false;
        }
        return getAuthentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(autoridade::equals);
    }

    @Override
    public boolean pertenceAEmpresa(Long empresaId) {
        if (empresaId == null) {
            return false;
        }
        Long empresaDoToken = getEmpresaId();
        return empresaDoToken != null && empresaId.equals(empresaDoToken);
    }

    @Override
    public boolean podeAcessarRecursoDaEmpresa(Long empresaId) {
        if (!isAutenticado()) {
            return false;
        }
        if (isSuperAdmin()) {
            return true;
        }
        return pertenceAEmpresa(empresaId);
    }

    @Override
    public boolean podeGerenciarUsuarios() {
        return isAutenticado() && (isSuperAdmin() || isGerente());
    }

    @Override
    public boolean podeGerenciarUsuariosDaEmpresa(Long empresaId) {
        if (!isAutenticado()) {
            return false;
        }
        if (isSuperAdmin()) {
            return true;
        }
        return isGerente() && pertenceAEmpresa(empresaId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean assinaturaEmpresaAtiva() {
        if (!isAutenticado()) {
            return false;
        }
        if (isSuperAdmin()) {
            return true;
        }
        Long empresaId = getEmpresaId();
        if (empresaId == null) {
            return false;
        }
        Instant agora = Instant.now(clock);
        return empresaRepository.findById(empresaId)
                .map(empresa -> empresa.isAssinaturaAtiva(agora))
                .orElse(false);
    }

    @Override
    public boolean isProprioUsuario(Long usuarioId) {
        if (!isAutenticado() || usuarioId == null) {
            return false;
        }
        Long autenticadoId = getUsuarioId();
        return autenticadoId != null && usuarioId.equals(autenticadoId);
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private Optional<Jwt> extrairJwt() {
        Authentication auth = getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof Jwt jwt) {
            return Optional.of(jwt);
        }
        return Optional.empty();
    }

    private Long converterObjetoParaLong(Object valor) {
        return switch (valor) {
            case Long l -> l;
            case Integer i -> i.longValue();
            case Short s -> s.longValue();
            case Byte b -> b.longValue();
            case BigInteger bi -> converterBigIntegerExato(bi);
            case String s -> converterLongSeguro(s);
            case null, default -> null;
        };
    }

    private Long converterBigIntegerExato(BigInteger valor) {
        try {
            return valor.longValueExact();
        } catch (ArithmeticException ex) {
            return null;
        }
    }

    private Long extrairEmpresaIdDoHeader() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return null;
        }
        String header = attrs.getRequest().getHeader(HEADER_EMPRESA_ID);
        Long id = converterLongSeguro(header);
        return (id != null && id > 0) ? id : null;
    }

    private Long converterLongSeguro(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(valor.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
