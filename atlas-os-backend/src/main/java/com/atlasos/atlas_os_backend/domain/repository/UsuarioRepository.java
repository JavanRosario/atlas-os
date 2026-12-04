package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.Usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    /**
     * Normaliza o e-mail via {@link Usuario#normalizarEmail(String)} antes de consultar {@link #findByEmail(String)},
     * evitando ida ao banco para entradas nulas/em branco e preservando o uso do índice B-Tree.
     */
    default Optional<Usuario> buscarPorEmailNormalizado(String email) {
        String normalizado = Usuario.normalizarEmail(email);
        return normalizado == null ? Optional.empty() : findByEmail(normalizado);
    }

    /**
     * Normaliza o e-mail antes de verificar existência, retornando {@code false} sem consultar o banco
     * quando a entrada for nula ou contiver apenas espaços.
     */
    default boolean existePorEmailNormalizado(String email) {
        String normalizado = Usuario.normalizarEmail(email);
        return normalizado != null && existsByEmail(normalizado);
    }

    @EntityGraph(attributePaths = "empresa")
    Optional<Usuario> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByIdAndEmpresaId(Long id, Long empresaId);

    @Override
    @EntityGraph(attributePaths = "empresa")
    Page<Usuario> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "empresa")
    Page<Usuario> findAllByEmpresaId(Long empresaId, Pageable pageable);
}
