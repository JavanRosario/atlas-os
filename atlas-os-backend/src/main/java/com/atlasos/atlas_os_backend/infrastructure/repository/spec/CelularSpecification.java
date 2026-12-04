package com.atlasos.atlas_os_backend.infrastructure.repository.spec;

import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Locale;

public final class CelularSpecification {

    private static final long MESES_LANCAMENTOS_RECENTES = 24L;

    private CelularSpecification() {
    }

    /**
     * Compõe dinamicamente a {@link Specification} de busca de celulares a partir do filtro informado.
     * Campos nulos ou em branco não adicionam predicados.
     *
     * @param filtro critérios opcionais de pesquisa
     * @return especificação JPA pronta para composição ou execução paginada
     */
    public static Specification<Celular> comFiltro(CelularFiltro filtro) {
        if (filtro == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return porFabricante(filtro.fabricante())
                .and(porAnoLancamentoMinimo(filtro.anoLancamentoMinimo()))
                .and(porLancamentosRecentes(filtro.lancamentosRecentes()));
    }

    private static Specification<Celular> porFabricante(String fabricante) {
        return (root, query, cb) -> {
            if (fabricante == null || fabricante.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("fabricante")), "%" + fabricante.trim().toLowerCase(Locale.ROOT) + "%");
        };
    }

    private static Specification<Celular> porAnoLancamentoMinimo(Integer anoMinimo) {
        return (root, query, cb) -> {
            if (anoMinimo == null || anoMinimo < 1990 || anoMinimo > 2100) {
                return cb.conjunction();
            }
            return cb.greaterThanOrEqualTo(root.get("dataLancamento"), LocalDate.of(anoMinimo, 1, 1));
        };
    }

    private static Specification<Celular> porLancamentosRecentes(Boolean lancamentosRecentes) {
        return (root, query, cb) -> {
            if (!Boolean.TRUE.equals(lancamentosRecentes)) {
                return cb.conjunction();
            }
            LocalDate limite = LocalDate.now(ZoneOffset.UTC).minusMonths(MESES_LANCAMENTOS_RECENTES);
            return cb.greaterThanOrEqualTo(root.get("dataLancamento"), limite);
        };
    }
}
