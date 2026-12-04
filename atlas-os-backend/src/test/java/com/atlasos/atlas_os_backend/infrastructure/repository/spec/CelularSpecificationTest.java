package com.atlasos.atlas_os_backend.infrastructure.repository.spec;

import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.model.Celular;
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

import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
    private Path<LocalDate> caminhoDataLancamento;

    @Mock
    private Expression<String> fabricanteMinusculo;

    @Mock
    private Predicate predicadoEsperado;

    @Mock
    private Predicate predicadoAuxiliar;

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
        @DisplayName("Deve retornar conjunction quando o fabricante for nulo e demais filtros nulos")
        void deveRetornarConjunction_QuandoFabricanteForNulo() {
            CelularFiltro filtro = new CelularFiltro(null);
            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder, times(3)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve retornar conjunction quando o fabricante estiver em branco e demais filtros nulos")
        void deveRetornarConjunction_QuandoFabricanteEstiverEmBranco() {
            CelularFiltro filtro = new CelularFiltro("   ");
            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder, times(3)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve aplicar lower e like com trim case-insensitive quando fabricante for informado")
        void deveAplicarLowerELikeComTrim_QuandoFabricanteInformado() {
            CelularFiltro filtro = new CelularFiltro("  ApPlE  ");

            when(root.<String>get("fabricante")).thenReturn(caminhoFabricante);
            when(criteriaBuilder.lower(caminhoFabricante)).thenReturn(fabricanteMinusculo);
            when(criteriaBuilder.like(fabricanteMinusculo, "%apple%")).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(root).get("fabricante");
            verify(root, never()).get("dataLancamento");
            verify(criteriaBuilder).lower(caminhoFabricante);
            verify(criteriaBuilder).like(fabricanteMinusculo, "%apple%");
            verify(criteriaBuilder, times(2)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(root, criteriaBuilder);
        }

        @Test
        @DisplayName("Deve aplicar filtro por anoLancamentoMinimo quando ano for maior ou igual a 1990")
        void deveAplicarFiltroPorAnoLancamentoMinimo_QuandoAnoValido() {
            CelularFiltro filtro = new CelularFiltro(null, 2024, null);

            when(root.<LocalDate>get("dataLancamento")).thenReturn(caminhoDataLancamento);
            when(criteriaBuilder.greaterThanOrEqualTo(caminhoDataLancamento, LocalDate.of(2024, 1, 1)))
                    .thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(root).get("dataLancamento");
            verify(root, never()).get("fabricante");
            verify(criteriaBuilder).greaterThanOrEqualTo(caminhoDataLancamento, LocalDate.of(2024, 1, 1));
            verify(criteriaBuilder, times(2)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(root, criteriaBuilder);
        }

        @Test
        @DisplayName("Deve aceitar anoLancamentoMinimo exatamente igual ao limite 1990")
        void deveAceitarAnoLancamentoMinimo_QuandoIgualA1990() {
            CelularFiltro filtro = new CelularFiltro(null, 1990, null);

            when(root.<LocalDate>get("dataLancamento")).thenReturn(caminhoDataLancamento);
            when(criteriaBuilder.greaterThanOrEqualTo(caminhoDataLancamento, LocalDate.of(1990, 1, 1)))
                    .thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(root).get("dataLancamento");
            verify(criteriaBuilder).greaterThanOrEqualTo(caminhoDataLancamento, LocalDate.of(1990, 1, 1));
            verify(criteriaBuilder, times(2)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(root, criteriaBuilder);
        }

        @Test
        @DisplayName("Deve ignorar anoLancamentoMinimo quando for menor que 1990")
        void deveIgnorarAnoLancamentoMinimo_QuandoMenorQue1990() {
            CelularFiltro filtro = new CelularFiltro(null, 1989, null);

            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder, times(3)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve filtrar por últimos 24 meses quando lancamentosRecentes for true")
        void deveFiltrarUltimos24Meses_QuandoLancamentosRecentesTrue() {
            CelularFiltro filtro = new CelularFiltro(null, null, Boolean.TRUE);
            LocalDate limiteEsperado = LocalDate.now(ZoneOffset.UTC).minusMonths(24);

            when(root.<LocalDate>get("dataLancamento")).thenReturn(caminhoDataLancamento);
            when(criteriaBuilder.greaterThanOrEqualTo(eq(caminhoDataLancamento), any(LocalDate.class)))
                    .thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            var dataCaptor = org.mockito.ArgumentCaptor.forClass(LocalDate.class);
            verify(root).get("dataLancamento");
            verify(criteriaBuilder).greaterThanOrEqualTo(eq(caminhoDataLancamento), dataCaptor.capture());
            assertThat(dataCaptor.getValue()).isBetween(limiteEsperado.minusDays(1), LocalDate.now(ZoneOffset.UTC).minusMonths(24).plusDays(1));
            verify(criteriaBuilder, times(2)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(root, criteriaBuilder);
        }

        @Test
        @DisplayName("Deve ignorar filtro de lançamentos recentes quando lancamentosRecentes for false")
        void deveIgnorarLancamentosRecentes_QuandoFalse() {
            CelularFiltro filtro = new CelularFiltro(null, null, Boolean.FALSE);

            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder, times(3)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve ignorar filtro de lançamentos recentes quando lancamentosRecentes for null")
        void deveIgnorarLancamentosRecentes_QuandoNull() {
            CelularFiltro filtro = new CelularFiltro(null, null, null);

            when(criteriaBuilder.conjunction()).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(criteriaBuilder, times(3)).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(criteriaBuilder);
            verifyNoInteractions(root);
        }

        @Test
        @DisplayName("Deve compor fabricante, anoLancamentoMinimo e lancamentosRecentes quando todos informados")
        void deveComporTodosFiltros_QuandoTodosInformados() {
            CelularFiltro filtro = new CelularFiltro("  SamSung ", 2023, Boolean.TRUE);
            LocalDate limiteEsperado = LocalDate.now(ZoneOffset.UTC).minusMonths(24);

            when(root.<String>get("fabricante")).thenReturn(caminhoFabricante);
            when(root.<LocalDate>get("dataLancamento")).thenReturn(caminhoDataLancamento);
            when(criteriaBuilder.lower(caminhoFabricante)).thenReturn(fabricanteMinusculo);
            when(criteriaBuilder.like(fabricanteMinusculo, "%samsung%")).thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.greaterThanOrEqualTo(eq(caminhoDataLancamento), any(LocalDate.class)))
                    .thenReturn(predicadoAuxiliar);
            when(criteriaBuilder.and(any(Predicate.class), any(Predicate.class))).thenReturn(predicadoEsperado);

            Specification<Celular> specification = CelularSpecification.comFiltro(filtro);
            Predicate resultado = specification.toPredicate(root, query, criteriaBuilder);

            assertThat(resultado).isSameAs(predicadoEsperado);

            verify(root).get("fabricante");
            verify(root, times(2)).get("dataLancamento");
            verify(criteriaBuilder).lower(caminhoFabricante);
            verify(criteriaBuilder).like(fabricanteMinusculo, "%samsung%");
            verify(criteriaBuilder).greaterThanOrEqualTo(caminhoDataLancamento, LocalDate.of(2023, 1, 1));
            var dataCaptor = org.mockito.ArgumentCaptor.forClass(LocalDate.class);
            verify(criteriaBuilder, times(2)).greaterThanOrEqualTo(eq(caminhoDataLancamento), dataCaptor.capture());
            assertThat(dataCaptor.getAllValues())
                    .anySatisfy(data -> assertThat(data).isEqualTo(LocalDate.of(2023, 1, 1)))
                    .anySatisfy(data -> assertThat(data).isBetween(limiteEsperado.minusDays(1), limiteEsperado.plusDays(1)));
            verify(criteriaBuilder, never()).conjunction();
            verify(criteriaBuilder, times(2)).and(any(Predicate.class), any(Predicate.class));
            verifyNoMoreInteractions(root, criteriaBuilder);
        }
    }
}
