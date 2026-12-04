package com.atlasos.atlas_os_backend.infrastructure.persistence.ordemservico;

import com.atlasos.atlas_os_backend.application.ordemservico.query.OrdemServicoFiltro;
import com.atlasos.atlas_os_backend.domain.model.ordemservico.OrdemServico;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class OrdemServicoSpecification {

    private OrdemServicoSpecification() {
    }

    public static Specification<OrdemServico> porEmpresaEFiltro(Long empresaId, OrdemServicoFiltro filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("empresa").get("id"), empresaId));

            if (filtro != null) {
                if (filtro.status() != null) {
                    predicates.add(cb.equal(root.get("status"), filtro.status()));
                }
                if (filtro.clienteId() != null) {
                    predicates.add(cb.equal(root.get("cliente").get("id"), filtro.clienteId()));
                }
                if (filtro.tecnicoId() != null) {
                    predicates.add(cb.equal(root.get("tecnico").get("id"), filtro.tecnicoId()));
                }
                if (filtro.codigoPublico() != null && !filtro.codigoPublico().isBlank()) {
                    predicates.add(cb.equal(root.get("codigoPublico"), filtro.codigoPublico().strip()));
                }
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
