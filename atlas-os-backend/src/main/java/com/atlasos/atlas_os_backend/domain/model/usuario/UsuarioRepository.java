package com.atlasos.atlas_os_backend.domain.model.usuario;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "empresa")
    Optional<Usuario> findByEmail(String email);

    @EntityGraph(attributePaths = "empresa")
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarComEmpresaPorId(@Param("id") Long id);

    boolean existsByEmail(String email);
}
