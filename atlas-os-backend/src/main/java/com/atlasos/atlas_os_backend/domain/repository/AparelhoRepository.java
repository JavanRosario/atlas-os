package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.Aparelho;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AparelhoRepository extends JpaRepository<Aparelho, Long> {

    @EntityGraph(attributePaths = {"cliente", "celularCatalogo"})
    Optional<Aparelho> findByIdAndEmpresaId(Long id, Long empresaId);

    @EntityGraph(attributePaths = {"cliente", "celularCatalogo"})
    List<Aparelho> findAllByClienteIdAndEmpresaIdOrderByIdDesc(Long clienteId, Long empresaId);

    long countByClienteIdAndEmpresaId(Long clienteId, Long empresaId);
}
