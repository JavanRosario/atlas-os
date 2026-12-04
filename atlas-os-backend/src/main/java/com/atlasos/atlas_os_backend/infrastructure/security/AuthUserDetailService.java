package com.atlasos.atlas_os_backend.infrastructure.security;

import com.atlasos.atlas_os_backend.domain.model.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthUserDetailService implements UserDetailsService {

    private static final Pattern ESPACOS_EXTREMOS = Pattern.compile("^[\\s\\p{Z}\\uFEFF]+|[\\s\\p{Z}\\uFEFF]+$");

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String emailNormalizado = normalizarEmail(username);
        if (emailNormalizado.isEmpty()) {
            throw new UsernameNotFoundException("Credenciais inválidas.");
        }
        return usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
    }

    public static String normalizarEmail(String email) {
        if (email == null) {
            return "";
        }
        return ESPACOS_EXTREMOS.matcher(email).replaceAll("").toLowerCase(Locale.ROOT);
    }
}
