package com.atlasos.atlas_os_backend.infrastructure.service;

import com.atlasos.atlas_os_backend.domain.filter.CelularFiltro;
import com.atlasos.atlas_os_backend.domain.service.CelularQueryService;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.exception.CelularNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.repository.CelularRepository;
import com.atlasos.atlas_os_backend.utils.CelularTestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:atlas_os_flyway_test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=none",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=atlas_os",
        "spring.flyway.enabled=true",
        "spring.flyway.create-schema=true",
        "spring.flyway.schemas=atlas_os",
        "spring.flyway.default-schema=atlas_os",
        "spring.flyway.locations=classpath:db/migration"
})
@DisplayName("CelularQueryService (Integração H2/PostgreSQL)")
class CelularQueryServiceIntegracaoTest {

    @Autowired
    private CelularQueryService celularQueryService;

    @Autowired
    private CelularRepository celularRepository;

    @BeforeEach
    void limparBanco() {
        celularRepository.deleteAll();
    }

    @Nested
    @DisplayName("buscarPorFabricante")
    class BuscarPorFabricante {

        @Test
        @DisplayName("Deve retornar celulares do fabricante ordenados por dataLancamento crescente")
        void deveRetornarCelularesOrdenadosPorDataLancamentoAsc() {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 15 Pro")
                            .comDataLancamento(LocalDate.of(2023, 9, 22))
                            .construir(),
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 13")
                            .comDataLancamento(LocalDate.of(2021, 9, 24))
                            .construir(),
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 14")
                            .comDataLancamento(LocalDate.of(2022, 9, 16))
                            .construir(),
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy S24 Ultra")
                            .comDataLancamento(LocalDate.of(2024, 1, 17))
                            .construir()
            ));

            List<Celular> resultado = celularQueryService.buscarPorFabricante("Apple");

            assertThat(resultado)
                    .hasSize(3)
                    .extracting(Celular::getModelo)
                    .containsExactly("iPhone 13", "iPhone 14", "iPhone 15 Pro");
            assertThat(resultado)
                    .extracting(Celular::getFabricante)
                    .containsOnly("Apple");
        }
    }

    @Nested
    @DisplayName("buscarPaginado")
    class BuscarPaginado {

        @Test
        @DisplayName("Deve filtrar por fabricante parcial case-insensitive e respeitar paginação")
        void deveFiltrarPorFabricanteParcialCaseInsensitiveERespeitarPaginacao() {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy S22")
                            .comDataLancamento(LocalDate.of(2022, 2, 25))
                            .construir(),
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy S23")
                            .comDataLancamento(LocalDate.of(2023, 2, 17))
                            .construir(),
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy S24 Ultra")
                            .comDataLancamento(LocalDate.of(2024, 1, 17))
                            .construir(),
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 15 Pro")
                            .construir(),
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 14")
                            .construir()
            ));

            CelularFiltro filtro = new CelularFiltro("  sAmS  ");
            Sort ordenacao = Sort.by(Sort.Direction.ASC, "dataLancamento");

            Page<Celular> primeiraPagina = celularQueryService.buscarPaginado(filtro, PageRequest.of(0, 2, ordenacao));
            Page<Celular> segundaPagina = celularQueryService.buscarPaginado(filtro, PageRequest.of(1, 2, ordenacao));

            assertThat(primeiraPagina.getTotalElements()).isEqualTo(3L);
            assertThat(primeiraPagina.getTotalPages()).isEqualTo(2);
            assertThat(primeiraPagina.getContent())
                    .extracting(Celular::getModelo)
                    .containsExactly("Galaxy S22", "Galaxy S23");

            assertThat(segundaPagina.getTotalElements()).isEqualTo(3L);
            assertThat(segundaPagina.getContent())
                    .extracting(Celular::getModelo)
                    .containsExactly("Galaxy S24 Ultra");
        }

        @Test
        @DisplayName("Deve retornar todos os registros paginados quando o filtro for nulo")
        void deveRetornarTodosRegistrosPaginados_QuandoFiltroForNulo() {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularApple().comId(null).comModelo("iPhone 15 Pro").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy S24 Ultra").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy A55").construir()
            ));

            Page<Celular> pagina = celularQueryService.buscarPaginado(
                    null,
                    PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "modelo"))
            );

            assertThat(pagina.getTotalElements()).isEqualTo(3L);
            assertThat(pagina.getTotalPages()).isEqualTo(2);
            assertThat(pagina.getContent())
                    .extracting(Celular::getModelo)
                    .containsExactly("Galaxy A55", "Galaxy S24 Ultra");
        }

        @Test
        @DisplayName("Deve retornar todos os registros paginados quando o fabricante do filtro estiver em branco")
        void deveRetornarTodosRegistrosPaginados_QuandoFabricanteEmBranco() {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularApple().comId(null).comModelo("iPhone 15 Pro").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy S24 Ultra").construir()
            ));

            Page<Celular> pagina = celularQueryService.buscarPaginado(
                    new CelularFiltro("   "),
                    PageRequest.of(0, 10)
            );

            assertThat(pagina.getTotalElements()).isEqualTo(2L);
            assertThat(pagina.getContent()).hasSize(2);
        }

        @Test
        @DisplayName("Deve filtrar por anoLancamentoMinimo inclusive na virada do ano")
        void deveFiltrarPorAnoLancamentoMinimo() {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone Antigo")
                            .comDataLancamento(LocalDate.of(2022, 12, 31))
                            .construir(),
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy Borda")
                            .comDataLancamento(LocalDate.of(2023, 1, 1))
                            .construir(),
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 15 Pro")
                            .comDataLancamento(LocalDate.of(2023, 9, 22))
                            .construir()
            ));

            Page<Celular> pagina = celularQueryService.buscarPaginado(
                    new CelularFiltro(null, 2023, null),
                    PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "dataLancamento"))
            );

            assertThat(pagina.getTotalElements()).isEqualTo(2L);
            assertThat(pagina.getContent())
                    .extracting(Celular::getModelo)
                    .containsExactly("Galaxy Borda", "iPhone 15 Pro");
        }

        @Test
        @DisplayName("Deve filtrar apenas últimos 24 meses quando lancamentosRecentes=true e retornar todos quando false")
        void deveFiltrarPorLancamentosRecentes() {
            LocalDate hojeUtc = LocalDate.now(ZoneOffset.UTC);
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("Modelo Antigo")
                            .comDataLancamento(hojeUtc.minusMonths(25))
                            .construir(),
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Modelo Recente")
                            .comDataLancamento(hojeUtc.minusMonths(6))
                            .construir()
            ));

            Page<Celular> somenteRecentes = celularQueryService.buscarPaginado(
                    new CelularFiltro(null, null, Boolean.TRUE),
                    PageRequest.of(0, 10)
            );
            Page<Celular> recentesDesativado = celularQueryService.buscarPaginado(
                    new CelularFiltro(null, null, Boolean.FALSE),
                    PageRequest.of(0, 10)
            );

            assertThat(somenteRecentes.getTotalElements()).isEqualTo(1L);
            assertThat(somenteRecentes.getContent())
                    .extracting(Celular::getModelo)
                    .containsExactly("Modelo Recente");

            assertThat(recentesDesativado.getTotalElements()).isEqualTo(2L);
        }

        @Test
        @DisplayName("Deve combinar fabricante, anoLancamentoMinimo e lancamentosRecentes")
        void deveCombinarFabricanteAnoMinimoELancamentosRecentes() {
            LocalDate hojeUtc = LocalDate.now(ZoneOffset.UTC);
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy Antigo")
                            .comDataLancamento(hojeUtc.minusMonths(30))
                            .construir(),
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone Recente")
                            .comDataLancamento(hojeUtc.minusMonths(3))
                            .construir(),
                    CelularTestDataBuilder.umCelularSamsung()
                            .comId(null)
                            .comModelo("Galaxy Recente")
                            .comDataLancamento(hojeUtc.minusMonths(4))
                            .construir()
            ));

            int anoMinimo = hojeUtc.minusMonths(12).getYear();
            Page<Celular> pagina = celularQueryService.buscarPaginado(
                    new CelularFiltro("samsung", anoMinimo, Boolean.TRUE),
                    PageRequest.of(0, 10)
            );

            assertThat(pagina.getTotalElements()).isEqualTo(1L);
            assertThat(pagina.getContent())
                    .extracting(Celular::getModelo)
                    .containsExactly("Galaxy Recente");
        }
    }

    @Nested
    @DisplayName("listarMarcas")
    class ListarMarcas {

        @Test
        @DisplayName("Deve retornar marcas distintas em ordem alfabética ascendente")
        void deveRetornarMarcasDistintasEmOrdemAlfabetica() {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy S24").construir(),
                    CelularTestDataBuilder.umCelularApple().comId(null).comModelo("iPhone 15").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy A55").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comFabricante("Xiaomi").comModelo("14 Ultra").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comFabricante("Motorola").comModelo("Edge 50").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comFabricante("   ").comModelo("Sem Marca").construir()
            ));

            List<String> marcas = celularQueryService.listarMarcas();

            assertThat(marcas).containsExactly("Apple", "Motorola", "Samsung", "Xiaomi");
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não existirem celulares cadastrados")
        void deveRetornarListaVazia_QuandoNaoExistiremCelulares() {
            List<String> marcas = celularQueryService.listarMarcas();

            assertThat(marcas).isEmpty();
        }
    }

    @Nested
    @DisplayName("buscarOuFalhar")
    class BuscarOuFalhar {

        @Test
        @DisplayName("Deve retornar o celular persistido quando o ID existir")
        void deveRetornarCelularPersistido_QuandoIdExistir() {
            Celular salvo = celularRepository.saveAndFlush(
                    CelularTestDataBuilder.umCelularApple()
                            .comId(null)
                            .comModelo("iPhone 15 Pro")
                            .construir()
            );

            Celular encontrado = celularQueryService.buscarOuFalhar(salvo.getId());

            assertThat(encontrado).isNotNull();
            assertThat(encontrado.getId()).isEqualTo(salvo.getId());
            assertThat(encontrado.getModelo()).isEqualTo("iPhone 15 Pro");
            assertThat(encontrado.getFabricante()).isEqualTo("Apple");
            assertThat(encontrado.getTem5g()).isTrue();
        }

        @Test
        @DisplayName("Deve lançar CelularNaoEncontradoException quando o ID não existir")
        void deveLancarCelularNaoEncontradoException_QuandoIdNaoExistir() {
            Long idInexistente = 999_999L;

            assertThatThrownBy(() -> celularQueryService.buscarOuFalhar(idInexistente))
                    .isInstanceOf(CelularNaoEncontradoException.class)
                    .hasMessageContaining("999999");
        }
    }
}
