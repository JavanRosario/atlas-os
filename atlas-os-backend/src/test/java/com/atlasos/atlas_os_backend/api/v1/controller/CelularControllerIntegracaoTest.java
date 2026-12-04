package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.core.security.JwtTokenService;
import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.repository.CelularRepository;
import com.atlasos.atlas_os_backend.utils.CelularTestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:celulares_it_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-celulares-atlas-os-2026-hs256"
})
@DisplayName("CelularController — Catálogo e Marcas (Integração)")
class CelularControllerIntegracaoTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private CelularRepository celularRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        celularRepository.deleteAll();
    }

    @Nested
    @DisplayName("GET /api/v1/celulares/marcas")
    class ListarMarcas {

        @Test
        @DisplayName("401: deve exigir autenticação ao listar marcas")
        void deveRetornar401_QuandoNaoAutenticado() throws Exception {
            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/marcas")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value("/errors/nao-autenticado"));
        }

        @Test
        @DisplayName("200: deve retornar marcas distintas ordenadas alfabeticamente quando autenticado")
        void deveRetornar200ComMarcasDistintasOrdenadas_QuandoAutenticado() throws Exception {
            celularRepository.saveAllAndFlush(List.of(
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy S24").construir(),
                    CelularTestDataBuilder.umCelularApple().comId(null).comModelo("iPhone 15").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comModelo("Galaxy A55").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comFabricante("Xiaomi").comModelo("14 Ultra").construir(),
                    CelularTestDataBuilder.umCelularSamsung().comId(null).comFabricante("Motorola").comModelo("Edge 50").construir()
            ));

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/marcas")
                            .with(jwtAutenticado("10", 1L, "ROLE_TECNICO"))
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(4))
                    .andExpect(jsonPath("$[0]").value("Apple"))
                    .andExpect(jsonPath("$[1]").value("Motorola"))
                    .andExpect(jsonPath("$[2]").value("Samsung"))
                    .andExpect(jsonPath("$[3]").value("Xiaomi"));
        }
    }

    @Nested
    @DisplayName("GET /api/v1/celulares/fabricante-paginado")
    class BuscarPaginado {

        @Test
        @DisplayName("401: deve exigir autenticação ao buscar catálogo paginado")
        void deveRetornar401_QuandoNaoAutenticado() throws Exception {
            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/fabricante-paginado")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value("/errors/nao-autenticado"));
        }

        @Test
        @DisplayName("200: deve filtrar catálogo por fabricante, anoLancamentoMinimo e lancamentosRecentes")
        void deveRetornar200FiltradoPorAnoMinimoERecentes() throws Exception {
            LocalDate hojeUtc = LocalDate.now(ZoneOffset.UTC);
            Celular samsungAntigo = CelularTestDataBuilder.umCelularSamsung()
                    .comId(null)
                    .comModelo("Galaxy S21")
                    .comDataLancamento(hojeUtc.minusMonths(36))
                    .construir();
            Celular samsungRecente = CelularTestDataBuilder.umCelularSamsung()
                    .comId(null)
                    .comModelo("Galaxy S25")
                    .comDataLancamento(hojeUtc.minusMonths(3))
                    .construir();
            Celular appleRecente = CelularTestDataBuilder.umCelularApple()
                    .comId(null)
                    .comModelo("iPhone 16")
                    .comDataLancamento(hojeUtc.minusMonths(2))
                    .construir();
            celularRepository.saveAllAndFlush(List.of(samsungAntigo, samsungRecente, appleRecente));

            int anoMinimo = hojeUtc.minusMonths(12).getYear();

            mockMvc.perform(get(ApiBasePaths.CELULAR_ROOT + "/fabricante-paginado")
                            .with(jwtAutenticado("10", 1L, "ROLE_TECNICO"))
                            .param("fabricante", "Samsung")
                            .param("anoLancamentoMinimo", String.valueOf(anoMinimo))
                            .param("lancamentosRecentes", "true")
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].modelo").value("Galaxy S25"))
                    .andExpect(jsonPath("$.content[0].fabricante").value("Samsung"));
        }
    }

    private JwtRequestPostProcessor jwtAutenticado(String sub, Long empresaId, String role) {
        return jwt()
                .jwt(builder -> {
                    builder.subject(sub)
                            .claim(JwtTokenService.CLAIM_TOKEN_TYPE, JwtTokenService.TIPO_ACCESS)
                            .claim(JwtTokenService.CLAIM_AUTHORITIES, List.of(role));
                    if (empresaId != null) {
                        builder.claim(JwtTokenService.CLAIM_EMPRESA_ID, empresaId);
                    }
                })
                .authorities(new SimpleGrantedAuthority(role));
    }
}
