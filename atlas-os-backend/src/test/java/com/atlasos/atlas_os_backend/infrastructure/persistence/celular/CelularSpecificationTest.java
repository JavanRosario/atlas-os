package com.atlasos.atlas_os_backend.infrastructure.persistence.celular;

import com.atlasos.atlas_os_backend.application.celular.query.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.model.celular.Celular;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CelularSpecification")
class CelularSpecificationTest {

    @Mock
    private Root<Celular> root;

    @Mock
    private CriteriaQuery<?> query;

    @Mock
    private CriteriaBuilder criteriaBuilder;

    @Mock
    private Path<String> caminhoFabricante;

    @Mock
    private Expression<String> fabricanteMinusculo;

    @Mock
    private Predicate predicadoEsperado;

    @Nested
    @DisplayName("comFiltro")
    class ComFiltro {

        @Test
        @DisplayName("Deve retornar conjunction quando o filtro for nulo")
        void deveRetornarConjunction_QuandoFiltroForNulo() {
            when(criteriaBuilder.conjunction()).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(null);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder).conjunction();
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve retornar conjunction quando o fabricante for nulo")
        void deveRetornarConjunction_QuandoFabricanteForNulo() {
            CelularFiltro filtro = new CelularFiltro(null);
            when(criteriaBuilder.conjunction()).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder).conjunction();
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve retornar conjunction quando o fabricante estiver em branco")
        void deveRetornarConjunction_QuandoFabricanteEstiverEmBranco() {
            CelularFiltro filtro = new CelularFiltro("   ");
            when(criteriaBuilder.conjunction()).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder).conjunction();
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve aplicar lower e like com trim case-insensitive quando fabricante for informado")
        void deveAplicarLowerELikeComTrim_QuandoFabricanteInformado() {
            CelularFiltro filtro = new CelularFiltro("  ApPlE  ");

            when(root.<String>get("fabricante")).thenReturn(caminhoFabricante);
            when(criteriaBuilder.lower(caminhoFabricante)).thenReturn(fabricanteMinusculo);
            when(criteriaBuilder.like(fabricanteMinusculo, "%apple%")).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(root).get("fabricante");
            verify(criteriaBuilder).lower(caminhoFabricante);
            verify(criteriaBuilder).like(fabricanteMinusculo, "%apple%");
            verifyNoMoreInteractions(root, criteriaBuilder);
        }
    }
}
