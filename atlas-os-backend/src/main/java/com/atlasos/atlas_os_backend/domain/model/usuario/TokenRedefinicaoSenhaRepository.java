package com.atlasos.atlas_os_backend.domain.model.usuario;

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
