package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.TokenRedefinicaoSenha;
import com.atlasos.atlas_os_backend.domain.model.Usuario;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface TokenRedefinicaoSenhaRepository extends JpaRepository<TokenRedefinicaoSenha, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "usuario")
    Optional<TokenRedefinicaoSenha> findByTokenHash(String tokenHash);

    void deleteAllByUsuarioIdAndUsadoEmIsNull(Long usuarioId);
}
