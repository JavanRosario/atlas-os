package com.atlasos.atlas_os_backend.domain.model.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca por igualdade exata para aproveitar diretamente o índice B-Tree {@code uk_usuario_email}
     * (evitando funções SQL como {@code LOWER(nm_email)} que invalidam o índice) e carrega a associação
     * {@code empresa} antecipadamente via {@link EntityGraph} para prevenir N+1 e {@code LazyInitializationException}
     * durante autenticação e validação de tenant.
     * <p>
     * Para entradas externas ainda não normalizadas, utilize {@link #buscarPorEmailNormalizado(String)}.
     *
     * @param email e-mail já em forma canônica
     * @return usuário com {@code empresa} inicializada, ou vazio se inexistente
     */
    @EntityGraph(attributePaths = "empresa")
    Optional<Usuario> findByEmail(String email);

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

    Optional<Usuario> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByIdAndEmpresaId(Long id, Long empresaId);

    Page<Usuario> findAllByEmpresaId(Long empresaId, Pageable pageable);
}
