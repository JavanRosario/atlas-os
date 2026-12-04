package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.OrdemServico;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface OrdemServicoRepository
        extends JpaRepository<OrdemServico, Long>, JpaSpecificationExecutor<OrdemServico> {

    @Override
    @EntityGraph(attributePaths = {"cliente", "aparelho", "tecnico"})
    Page<OrdemServico> findAll(Specification<OrdemServico> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "aparelho", "tecnico", "historico"})
    Optional<OrdemServico> findByIdAndEmpresaId(Long id, Long empresaId);

    @EntityGraph(attributePaths = {"empresa", "cliente", "aparelho"})
    Optional<OrdemServico> findParaPdfByIdAndEmpresaId(Long id, Long empresaId);

    @EntityGraph(attributePaths = {"cliente", "aparelho", "tecnico", "historico"})
    Optional<OrdemServico> findByCodigoPublico(String codigoPublico);

    @EntityGraph(attributePaths = {"empresa", "cliente", "aparelho", "historico"})
    Optional<OrdemServico> findDetalhadaByCodigoPublico(String codigoPublico);
}
