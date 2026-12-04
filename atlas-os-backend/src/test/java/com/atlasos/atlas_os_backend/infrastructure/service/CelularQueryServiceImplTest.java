package com.atlasos.atlas_os_backend.infrastructure.service;

import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.exception.EntidadeNaoEncontradaException;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.exception.CelularNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.CelularRepository;
import com.atlasos.atlas_os_backend.utils.CelularTestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CelularQueryServiceImpl")
class CelularQueryServiceImplTest {

    @Mock
    private CelularRepository celularRepository;

    @InjectMocks
    private CelularQueryServiceImpl celularQueryService;

    @Captor
    private ArgumentCaptor<Specification<Celular>> specificationCaptor;

    @Nested
    @DisplayName("buscarOuFalhar")
    class BuscarOuFalhar {

        @Test
        @DisplayName("Deve retornar o celular quando o ID existir")
        void deveRetornarCelular_QuandoIdExistir() {
            Celular celularEsperado = CelularTestDataBuilder.umCelularApple()
                    .comId(10L)
                    .construir();

            when(celularRepository.findById(10L)).thenReturn(Optional.of(celularEsperado));

            Celular resultado = celularQueryService.buscarOuFalhar(10L);

            assertThat(resultado)
                    .isNotNull()
                    .isEqualTo(celularEsperado);
            assertThat(resultado.getId()).isEqualTo(10L);
            assertThat(resultado.getModelo()).isEqualTo("iPhone 15 Pro");
            assertThat(resultado.getFabricante()).isEqualTo("Apple");

            verify(celularRepository).findById(10L);
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve lançar CelularNaoEncontradoException com o ID na mensagem quando o ID não existir")
        void deveLancarCelularNaoEncontradoException_QuandoIdNaoExistir() {
            Long idInexistente = 999L;
            when(celularRepository.findById(idInexistente)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> celularQueryService.buscarOuFalhar(idInexistente))
                    .isInstanceOf(CelularNaoEncontradoException.class)
                    .isInstanceOf(EntidadeNaoEncontradaException.class)
                    .hasMessageContaining("999");

            verify(celularRepository).findById(idInexistente);
            verifyNoMoreInteractions(celularRepository);
        }
    }

    @Nested
    @DisplayName("buscarPorFabricante")
    class BuscarPorFabricante {

        @Test
        @DisplayName("Deve delegar ao repositório e retornar a lista ordenada por data de lançamento")
        void deveDelegarAoRepositorioERetornarListaOrdenada() {
            Celular iphone14 = CelularTestDataBuilder.umCelularApple()
                    .comId(1L)
                    .comModelo("iPhone 14")
                    .comDataLancamento(LocalDate.of(2022, 9, 16))
                    .construir();
            Celular iphone15 = CelularTestDataBuilder.umCelularApple()
                    .comId(2L)
                    .comModelo("iPhone 15 Pro")
                    .comDataLancamento(LocalDate.of(2023, 9, 22))
                    .construir();

            when(celularRepository.findByFabricanteOrderByDataLancamentoAsc("Apple"))
                    .thenReturn(List.of(iphone14, iphone15));

            List<Celular> resultado = celularQueryService.buscarPorFabricante("Apple");

            assertThat(resultado)
                    .isNotNull()
                    .containsExactly(iphone14, iphone15);

            verify(celularRepository).findByFabricanteOrderByDataLancamentoAsc("Apple");
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não houver celulares para o fabricante")
        void deveRetornarListaVazia_QuandoNaoHouverCelularesDoFabricante() {
            when(celularRepository.findByFabricanteOrderByDataLancamentoAsc("Motorola"))
                    .thenReturn(List.of());

            List<Celular> resultado = celularQueryService.buscarPorFabricante("Motorola");

            assertThat(resultado)
                    .isNotNull()
                    .isEmpty();

            verify(celularRepository).findByFabricanteOrderByDataLancamentoAsc("Motorola");
            verifyNoMoreInteractions(celularRepository);
        }
    }

    @Nested
    @DisplayName("listar")
    class Listar {

        @Test
        @DisplayName("Deve retornar a lista completa de celulares cadastrados")
        void deveRetornarListaCompletaDeCelulares() {
            Celular apple = CelularTestDataBuilder.umCelularApple().construir();
            Celular samsung = CelularTestDataBuilder.umCelularSamsung().construir();

            when(celularRepository.findAll()).thenReturn(List.of(apple, samsung));

            List<Celular> resultado = celularQueryService.listar();

            assertThat(resultado)
                    .isNotNull()
                    .containsExactly(apple, samsung);

            verify(celularRepository).findAll();
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve retornar lista vazia e nunca nula quando não houver registros")
        void deveRetornarListaVaziaENaoNula_QuandoNaoExistiremCelulares() {
            when(celularRepository.findAll()).thenReturn(List.of());

            List<Celular> resultado = celularQueryService.listar();

            assertThat(resultado)
                    .isNotNull()
                    .isEmpty();

            verify(celularRepository).findAll();
            verifyNoMoreInteractions(celularRepository);
        }
    }

    @Nested
    @DisplayName("buscarPaginado")
    class BuscarPaginado {

        @Test
        @DisplayName("Deve delegar Specification e Pageable ao repositório quando o filtro estiver preenchido")
        void deveDelegarSpecificationEPageable_QuandoFiltroPreenchido() {
            CelularFiltro filtro = new CelularFiltro("Apple");
            Pageable pageable = PageRequest.of(0, 10);
            Celular apple = CelularTestDataBuilder.umCelularApple().construir();
            Page<Celular> paginaEsperada = new PageImpl<>(List.of(apple), pageable, 1);

            when(celularRepository.findAll(ArgumentMatchers.<Specification<Celular>>any(), eq(pageable)))
                    .thenReturn(paginaEsperada);

            Page<Celular> resultado = celularQueryService.buscarPaginado(filtro, pageable);

            assertThat(resultado)
                    .isNotNull()
                    .isEqualTo(paginaEsperada);
            assertThat(resultado.getContent()).containsExactly(apple);
            assertThat(resultado.getTotalElements()).isEqualTo(1L);

            verify(celularRepository).findAll(specificationCaptor.capture(), eq(pageable));
            assertThat(specificationCaptor.getValue()).isNotNull();
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve delegar Specification e Pageable ao repositório quando o filtro for nulo")
        void deveDelegarSpecificationEPageable_QuandoFiltroNulo() {
            Pageable pageable = PageRequest.of(0, 20);
            Celular apple = CelularTestDataBuilder.umCelularApple().construir();
            Celular samsung = CelularTestDataBuilder.umCelularSamsung().construir();
            Page<Celular> paginaEsperada = new PageImpl<>(List.of(apple, samsung), pageable, 2);

            when(celularRepository.findAll(ArgumentMatchers.<Specification<Celular>>any(), eq(pageable)))
                    .thenReturn(paginaEsperada);

            Page<Celular> resultado = celularQueryService.buscarPaginado(null, pageable);

            assertThat(resultado)
                    .isNotNull()
                    .isEqualTo(paginaEsperada);
            assertThat(resultado.getContent()).containsExactly(apple, samsung);

            verify(celularRepository).findAll(specificationCaptor.capture(), eq(pageable));
            assertThat(specificationCaptor.getValue()).isNotNull();
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve delegar Specification e Pageable ao repositório quando o fabricante do filtro estiver em branco")
        void deveDelegarSpecificationEPageable_QuandoFabricanteEmBranco() {
            CelularFiltro filtroEmBranco = new CelularFiltro("   ");
            Pageable pageable = PageRequest.of(1, 5);
            Page<Celular> paginaVazia = Page.empty(pageable);

            when(celularRepository.findAll(ArgumentMatchers.<Specification<Celular>>any(), eq(pageable)))
                    .thenReturn(paginaVazia);

            Page<Celular> resultado = celularQueryService.buscarPaginado(filtroEmBranco, pageable);

            assertThat(resultado)
                    .isNotNull()
                    .isEmpty();

            verify(celularRepository).findAll(specificationCaptor.capture(), eq(pageable));
            assertThat(specificationCaptor.getValue()).isNotNull();
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve delegar Specification e Pageable quando filtro possui anoLancamentoMinimo e lancamentosRecentes")
        void deveDelegarSpecificationEPageable_QuandoFiltroCompleto() {
            CelularFiltro filtro = new CelularFiltro("Samsung", 2023, Boolean.TRUE);
            Pageable pageable = PageRequest.of(0, 10);
            Celular samsung = CelularTestDataBuilder.umCelularSamsung().construir();
            Page<Celular> paginaEsperada = new PageImpl<>(List.of(samsung), pageable, 1);

            when(celularRepository.findAll(ArgumentMatchers.<Specification<Celular>>any(), eq(pageable)))
                    .thenReturn(paginaEsperada);

            Page<Celular> resultado = celularQueryService.buscarPaginado(filtro, pageable);

            assertThat(resultado)
                    .isNotNull()
                    .isEqualTo(paginaEsperada);
            assertThat(resultado.getContent()).containsExactly(samsung);

            verify(celularRepository).findAll(specificationCaptor.capture(), eq(pageable));
            assertThat(specificationCaptor.getValue()).isNotNull();
            verifyNoMoreInteractions(celularRepository);
        }
    }

    @Nested
    @DisplayName("listarMarcas")
    class ListarMarcas {

        @Test
        @DisplayName("Deve delegar para CelularRepository.listarFabricantesDistintos e retornar marcas ordenadas")
        void deveDelegarParaListarFabricantesDistintosERetornarMarcas() {
            List<String> marcasEsperadas = List.of("Apple", "Motorola", "Samsung");
            when(celularRepository.listarFabricantesDistintos()).thenReturn(marcasEsperadas);

            List<String> resultado = celularQueryService.listarMarcas();

            assertThat(resultado)
                    .isNotNull()
                    .containsExactly("Apple", "Motorola", "Samsung");

            verify(celularRepository).listarFabricantesDistintos();
            verifyNoMoreInteractions(celularRepository);
        }

        @Test
        @DisplayName("Deve retornar lista vazia e nunca nula quando repositório não possuir fabricantes")
        void deveRetornarListaVazia_QuandoNaoHouverFabricantes() {
            when(celularRepository.listarFabricantesDistintos()).thenReturn(List.of());

            List<String> resultado = celularQueryService.listarMarcas();

            assertThat(resultado)
                    .isNotNull()
                    .isEmpty();

            verify(celularRepository).listarFabricantesDistintos();
            verifyNoMoreInteractions(celularRepository);
        }
    }
}
