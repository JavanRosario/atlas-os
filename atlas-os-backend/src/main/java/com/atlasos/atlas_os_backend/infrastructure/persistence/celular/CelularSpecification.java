package com.atlasos.atlas_os_backend.infrastructure.persistence.celular;

import com.atlasos.atlas_os_backend.application.celular.query.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.model.celular.Celular;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class CelularSpecification {

    private CelularSpecification() {
    }

    /**
     * Compõe dinamicamente a {@link Specification} de busca de celulares a partir do filtro informado.
     * Campos nulos ou em branco (bem como filtro nulo) não adicionam predicados (retornam conjunção neutra);
     * quando informado, {@code fabricante} aplica correspondência parcial ({@code LIKE %valor%})
     * sem distinção entre maiúsculas e minúsculas normalizada via {@link Locale#ROOT}.
     *
     * @param filtro critérios opcionais de pesquisa
     * @return especificação JPA pronta para composição ou execução paginada
     */
    public static Specification<Celular> comFiltro(CelularFiltro filtro) {
        if (filtro == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return porFabricante(filtro.fabricante());
    }

    private static Specification<Celular> porFabricante(String fabricante) {
        return (root, query, cb) -> {
            if (fabricante == null || fabricante.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("fabricante")), "%" + fabricante.trim().toLowerCase(Locale.ROOT) + "%");
        };
    }
}
