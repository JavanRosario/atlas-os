package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.domain.model.PerfilUsuario;
import com.atlasos.atlas_os_backend.domain.model.Usuario;
import com.atlasos.atlas_os_backend.domain.exception.UsuarioNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioAutenticadoQueryService {

    private final UsuarioRepository usuarioRepository;

    public PerfilUsuarioAutenticadoOutput buscarPerfilPorId(Long usuarioId) {
        Usuario usuario = usuarioRepository.buscarComEmpresaPorId(usuarioId)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));

        Long empresaId = usuario.getEmpresa() != null ? usuario.getEmpresa().getId() : null;
        String nomeEmpresa = usuario.getEmpresa() != null ? usuario.getEmpresa().getNomeFantasia() : null;
        List<String> authorities = usuario.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new PerfilUsuarioAutenticadoOutput(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                empresaId,
                nomeEmpresa,
                authorities
        );
    }

    public record PerfilUsuarioAutenticadoOutput(
            Long id,
            String nome,
            String email,
            PerfilUsuario perfil,
            Long empresaId,
            String nomeEmpresa,
            List<String> authorities
    ) {
    }
}
