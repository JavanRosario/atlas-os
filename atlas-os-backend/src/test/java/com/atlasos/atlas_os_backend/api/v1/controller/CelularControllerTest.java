package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.model.CelularDto;
import com.atlasos.atlas_os_backend.api.v1.mapper.CelularMapper;

import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.service.CelularQueryService;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.exception.CelularNaoEncontradoException;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.utils.CelularTestDataBuilder;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("CelularController")
class CelularControllerTest {

    @Mock
    private CelularQueryService celularQueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        CelularMapper celularMapper = Mappers.getMapper(CelularMapper.class);
        CelularController controller = new CelularController(celularQueryService, celularMapper);

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Nested
    @DisplayName("GET /api/v1/celulares")
    class ListarPorFabricante {

        @Test
        @DisplayName("Deve retornar 200 OK com lista de CelularDto quando fabricante for informado")
        void deveRetornar200ComListaDeCelulares_QuandoFabricanteInformado() throws Exception {
            Celular iphone = CelularTestDataBuilder.umCelularApple()
                    .comId(1L)
                    .construir();

            when(celularQueryService.buscarPorFabricante("Apple")).thenReturn(List.of(iphone));

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT)
                            .param("fabricante", "Apple")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$[0].modelo").value("iPhone 15 Pro"))
                    .andExpect(jsonPath("$[0].fabricante").value("Apple"))
                    .andExpect(jsonPath("$[0].tem5g").value(true));

            verify(celularQueryService).buscarPorFabricante("Apple");
            verifyNoMoreInteractions(celularQueryService);
        }

        @Test
        @DisplayName("Deve retornar 400 Bad Request quando o parâmetro obrigatório fabricante for omitido")
        void deveRetornar400_QuandoFabricanteForOmitido() throws Exception {
            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(celularQueryService);
        }
    }

    @Nested
    @DisplayName("GET /api/v1/celulares/{id}")
    class BuscarPorId {

        @Test
        @DisplayName("Deve retornar 200 OK com CelularDto quando o ID existir")
        void deveRetornar200ComCelularDto_QuandoIdExistir() throws Exception {
            Celular celular = CelularTestDataBuilder.umCelularApple()
                    .comId(10L)
                    .construir();

            when(celularQueryService.buscarOuFalhar(10L)).thenReturn(celular);

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/{id}", 10L)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(10))
                    .andExpect(jsonPath("$.modelo").value("iPhone 15 Pro"))
                    .andExpect(jsonPath("$.fabricante").value("Apple"))
                    .andExpect(jsonPath("$.memoriaRam").value(8))
                    .andExpect(jsonPath("$.armazenamento").value(256))
                    .andExpect(jsonPath("$.processador").value("Apple A17 Pro"))
                    .andExpect(jsonPath("$.tem5g").value(true));

            verify(celularQueryService).buscarOuFalhar(10L);
            verifyNoMoreInteractions(celularQueryService);
        }

        @Test
        @DisplayName("Deve propagar CelularNaoEncontradoException quando o ID não existir")
        void devePropagarCelularNaoEncontradoException_QuandoIdNaoExistir() {
            when(celularQueryService.buscarOuFalhar(999L))
                    .thenThrow(new CelularNaoEncontradoException(999L));

            assertThatThrownBy(() -> mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/{id}", 999L)
                    .accept(MediaType.APPLICATION_JSON)))
                    .isInstanceOf(ServletException.class)
                    .rootCause()
                    .isInstanceOf(CelularNaoEncontradoException.class)
                    .hasMessageContaining("999");

            verify(celularQueryService).buscarOuFalhar(999L);
            verifyNoMoreInteractions(celularQueryService);
        }
    }

    @Nested
    @DisplayName("GET /api/v1/celulares/fabricante-paginado")
    class BuscarPaginado {

        @Test
        @DisplayName("Deve retornar 200 OK com página de CelularDto vinculando filtro e paginação")
        void deveRetornar200ComPaginaDeCelulares_QuandoFiltroEPaginacaoInformados() throws Exception {
            Celular samsung = CelularTestDataBuilder.umCelularSamsung()
                    .comId(2L)
                    .construir();
            Page<Celular> pagina = new PageImpl<>(List.of(samsung), PageRequest.of(0, 5), 1);

            when(celularQueryService.buscarPaginado(any(CelularFiltro.class), any(Pageable.class)))
                    .thenReturn(pagina);

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/fabricante-paginado")
                            .param("fabricante", "Samsung")
                            .param("page", "0")
                            .param("size", "5")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].id").value(2))
                    .andExpect(jsonPath("$.content[0].modelo").value("Galaxy S24 Ultra"))
                    .andExpect(jsonPath("$.content[0].fabricante").value("Samsung"))
                    .andExpect(jsonPath("$.content[0].tem5g").value(true))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.size").value(5))
                    .andExpect(jsonPath("$.number").value(0));

            ArgumentCaptor<CelularFiltro> filtroCaptor = ArgumentCaptor.forClass(CelularFiltro.class);
            ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

            verify(celularQueryService).buscarPaginado(filtroCaptor.capture(), pageableCaptor.capture());
            assertThat(filtroCaptor.getValue().fabricante()).isEqualTo("Samsung");
            assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(0);
            assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(5);
            verifyNoMoreInteractions(celularQueryService);
        }

        @Test
        @DisplayName("Deve vincular anoLancamentoMinimo e lancamentosRecentes ao CelularFiltro")
        void deveVincularAnoMinimoELancamentosRecentesAoFiltro() throws Exception {
            Celular samsung = CelularTestDataBuilder.umCelularSamsung()
                    .comId(2L)
                    .construir();
            Page<Celular> pagina = new PageImpl<>(List.of(samsung), PageRequest.of(0, 10), 1);

            when(celularQueryService.buscarPaginado(any(CelularFiltro.class), any(Pageable.class)))
                    .thenReturn(pagina);

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/fabricante-paginado")
                            .param("fabricante", "Samsung")
                            .param("anoLancamentoMinimo", "2024")
                            .param("lancamentosRecentes", "true")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1));

            ArgumentCaptor<CelularFiltro> filtroCaptor = ArgumentCaptor.forClass(CelularFiltro.class);
            verify(celularQueryService).buscarPaginado(filtroCaptor.capture(), any(Pageable.class));
            assertThat(filtroCaptor.getValue().fabricante()).isEqualTo("Samsung");
            assertThat(filtroCaptor.getValue().anoLancamentoMinimo()).isEqualTo(2024);
            assertThat(filtroCaptor.getValue().lancamentosRecentes()).isTrue();
            verifyNoMoreInteractions(celularQueryService);
        }
    }

    @Nested
    @DisplayName("GET /api/v1/celulares/marcas")
    class ListarMarcas {

        @Test
        @DisplayName("Deve retornar 200 OK com lista ordenada de marcas distintas")
        void deveRetornar200ComListaDeMarcasOrdenadas() throws Exception {
            when(celularQueryService.listarMarcas())
                    .thenReturn(List.of("Apple", "Motorola", "Samsung"));

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/marcas")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0]").value("Apple"))
                    .andExpect(jsonPath("$[1]").value("Motorola"))
                    .andExpect(jsonPath("$[2]").value("Samsung"));

            verify(celularQueryService).listarMarcas();
            verifyNoMoreInteractions(celularQueryService);
        }

        @Test
        @DisplayName("Deve retornar 200 OK com lista vazia quando não houver marcas")
        void deveRetornar200ComListaVazia_QuandoNaoHouverMarcas() throws Exception {
            when(celularQueryService.listarMarcas()).thenReturn(List.of());

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/marcas")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(celularQueryService).listarMarcas();
            verifyNoMoreInteractions(celularQueryService);
        }
    }
}
