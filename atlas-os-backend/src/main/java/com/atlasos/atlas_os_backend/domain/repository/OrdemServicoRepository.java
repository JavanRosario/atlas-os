package com.atlasos.atlas_os_backend.domain.repository;

import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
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

    @EntityGraph(attributePaths = {"aparelho"})
    List<OrdemServico> findTop50ByClienteIdAndEmpresaIdOrderByCriadoEmDesc(Long clienteId, Long empresaId);

    long countByClienteIdAndEmpresaId(Long clienteId, Long empresaId);

    long countByClienteIdAndEmpresaIdAndStatusIn(
            Long clienteId,
            Long empresaId,
            Collection<StatusOrdemServico> statuses
    );

    @Query("""
            SELECT COALESCE(SUM(o.valorTotal), 0)
            FROM OrdemServico o
            WHERE o.cliente.id = :clienteId
              AND o.empresa.id = :empresaId
              AND o.status IN :statuses
            """)
    BigDecimal somarValorTotalPorClienteEmpresaEStatus(
            @Param("clienteId") Long clienteId,
            @Param("empresaId") Long empresaId,
            @Param("statuses") Collection<StatusOrdemServico> statuses
    );
}
