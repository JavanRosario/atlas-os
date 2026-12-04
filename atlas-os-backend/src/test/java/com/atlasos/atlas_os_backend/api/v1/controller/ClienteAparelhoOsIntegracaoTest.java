package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.domain.model.Celular;
import com.atlasos.atlas_os_backend.domain.repository.CelularRepository;
import com.atlasos.atlas_os_backend.domain.repository.AparelhoRepository;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.repository.OrdemServicoRepository;
import com.atlasos.atlas_os_backend.core.security.JwtTokenService;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.utils.CelularTestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:cli_os_it_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-cli-os-atlas-os-2026-hs256"
})
@DisplayName("Fluxo Integrado Multi-Tenant: Cliente -> Aparelho (Catalogo) -> OrdemServico CQRS")
class ClienteAparelhoOsIntegracaoTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private AparelhoRepository aparelhoRepository;
    @Autowired
    private CelularRepository celularRepository;
    @Autowired
    private OrdemServicoRepository ordemServicoRepository;
    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private Empresa empresaA;
    private Empresa empresaB;
    private Celular celularCatalogo;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        ordemServicoRepository.deleteAll();
        aparelhoRepository.deleteAll();
        clienteRepository.deleteAll();
        celularRepository.deleteAll();
        empresaRepository.deleteAll();

        empresaA = salvarEmpresa("Loja A", "11111111000101");
        empresaB = salvarEmpresa("Loja B", "22222222000102");

        Celular c = CelularTestDataBuilder.umCelularApple()
                .comId(null)
                .construir();
        celularCatalogo = celularRepository.save(c);
    }

    @Test
    @DisplayName("deve cadastrar cliente, vincular aparelho ao catalogo, emitir OS com UUID v7, consultar CQRS e isolar cross-tenant")
    void deveExecutarFluxoCompletoComIsolamentoMultiTenant() throws Exception {
        // 1. Cadastrar Cliente na Empresa A
        MvcResult cliRes = mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Maria Silva",
                                  "cpfCnpj": "123.456.789-01",
                                  "telefone": "(11) 98888-1111",
                                  "email": "maria@cliente.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cpfCnpj").value("12345678901"))
                .andReturn();
        long clienteId = objectMapper.readTree(cliRes.getResponse().getContentAsString()).get("id").asLong();

        // Empresa B nao enxerga cliente da Empresa A
        mockMvc.perform(get(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId)
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());

        // 2. Cadastrar Aparelho vinculado ao cliente e ao catalogo global de Celular (herda marca/modelo)
        MvcResult apRes = mockMvc.perform(post(ApiBasePaths.APARELHO_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "celularId": %d,
                                  "imei": "356938035643809",
                                  "cor": "Titânio Natural"
                                }
                                """.formatted(clienteId, celularCatalogo.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.marca").value("Apple"))
                .andExpect(jsonPath("$.modelo").value("iPhone 15 Pro"))
                .andReturn();
        long aparelhoId = objectMapper.readTree(apRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Emitir Ordem de Servico
        MvcResult osRes = mockMvc.perform(post(ApiBasePaths.ORDEM_SERVICO_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "aparelhoId": %d,
                                  "relatoCliente": "Tela trincada e touch falhando",
                                  "checklistEntrada": {
                                    "liga": true,
                                    "telaQuebrada": true,
                                    "carregadorIncluso": false,
                                    "chipIncluso": false
                                  }
                                }
                                """.formatted(clienteId, aparelhoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andExpect(jsonPath("$.codigoPublico").isNotEmpty())
                .andExpect(jsonPath("$.historico.length()").value(1))
                .andReturn();
        long osId = objectMapper.readTree(osRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Consulta CQRS paginada na Empresa A retorna a OS; na Empresa B retorna vazio
        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT)
                        .param("status", "ABERTA")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].nomeCliente").value("Maria Silva"));

        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId)
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());

        // 5. Ciclo de vida OS-03: analise -> orcamento -> aprovacao -> reparo -> conclusao (garantia 90d) -> entrega
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/analise")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_ANALISE"));

        // Empresa B nao pode transicionar OS da Empresa A (anti-BOLA)
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/aprovacao")
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());

        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/orcamento")
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "laudoTecnico": "Modulo frontal danificado, necessaria troca do display",
                                  "valorMaoDeObra": 280.00,
                                  "valorDesconto": 30.00
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AGUARDANDO_APROVACAO"))
                .andExpect(jsonPath("$.valorTotal").value(250.0));

        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/aprovacao")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADA"));

        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/reparo")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EM_REPARO"));

        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/conclusao")
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "garantiaDias": 90 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.garantiaDias").value(90))
                .andExpect(jsonPath("$.garantiaAte").isNotEmpty());

        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/entrega")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"))
                .andExpect(jsonPath("$.entregueEm").isNotEmpty());

        // 6. OS-04: Geracao de PDF (OpenPDF + QR Code) e isolamento cross-tenant
        byte[] pdfBytes = mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/pdf")
                        .param("tipo", "GARANTIA")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(pdfBytes.length).isGreaterThan(500);
        assertThat(new String(pdfBytes, 0, 5)).isEqualTo("%PDF-");

        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/pdf")
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("CLI-06: deve cadastrar/atualizar cliente com endereço normalizado, aceitar endereço em branco, validar 400/401 e isolar cross-tenant")
    void deveGerenciarEnderecoClienteComValidacaoEIsolamentoMultiTenant() throws Exception {
        // Sem autenticacao -> 401
        mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "nome": "Anonimo", "telefone": "(11) 99999-0000" }
                                """))
                .andExpect(status().isUnauthorized());

        // Validacao 400 para CEP e UF invalidos
        mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Joao Teste",
                                  "telefone": "(11) 98888-1111",
                                  "endereco": {
                                    "cep": "01310-10",
                                    "uf": "S1"
                                  }
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields['endereco.cep']").exists())
                .andExpect(jsonPath("$.fields['endereco.uf']").exists());

        // Cadastro com endereco completo (CEP com hifen e UF minuscula) -> normalizado
        MvcResult criadoRes = mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Joao Endereco",
                                  "telefone": "(11) 98888-1111",
                                  "endereco": {
                                    "cep": "01310-100",
                                    "logradouro": "Avenida Paulista",
                                    "numero": "1578",
                                    "complemento": "Sala 42",
                                    "bairro": "Bela Vista",
                                    "cidade": "São Paulo",
                                    "uf": "sp"
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.endereco.cep").value("01310100"))
                .andExpect(jsonPath("$.endereco.uf").value("SP"))
                .andReturn();

        long clienteId = objectMapper.readTree(criadoRes.getResponse().getContentAsString()).get("id").asLong();

        // Isolamento multi-tenant no PUT com endereco: Empresa B nao pode atualizar cliente da Empresa A
        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId)
                        .with(jwtEmpresa(empresaB.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Alterado Cross Tenant",
                                  "telefone": "(21) 97777-0000",
                                  "endereco": {
                                    "cep": "20040-002",
                                    "logradouro": "Avenida Rio Branco",
                                    "uf": "rj"
                                  }
                                }
                                """))
                .andExpect(status().isNotFound());

        var clienteIntacto = clienteRepository.findByIdAndEmpresaId(clienteId, empresaA.getId()).orElseThrow();
        assertThat(clienteIntacto.getNome()).isEqualTo("Joao Endereco");
        assertThat(clienteIntacto.getEndereco()).isNotNull();
        assertThat(clienteIntacto.getEndereco().getCep()).isEqualTo("01310100");
        assertThat(clienteIntacto.getEndereco().getUf()).isEqualTo("SP");

        // Atualizacao na propria empresa com novo endereco completo
        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Joao Atualizado",
                                  "telefone": "(11) 98888-1111",
                                  "endereco": {
                                    "cep": "30130-000",
                                    "logradouro": "Avenida Afonso Pena",
                                    "numero": "100",
                                    "bairro": "Centro",
                                    "cidade": "Belo Horizonte",
                                    "uf": "mg"
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endereco.cep").value("30130000"))
                .andExpect(jsonPath("$.endereco.uf").value("MG"));

        // Atualizacao com endereco todo em branco resulta em endereco == null sem erro
        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Joao Sem Endereco",
                                  "telefone": "(11) 98888-1111",
                                  "endereco": {
                                    "cep": "",
                                    "logradouro": "   ",
                                    "numero": "",
                                    "complemento": null,
                                    "bairro": "",
                                    "cidade": " ",
                                    "uf": ""
                                  }
                                }
                                """))
                .andExpect(status().isOk());

        var clienteSemEndereco = clienteRepository.findByIdAndEmpresaId(clienteId, empresaA.getId()).orElseThrow();
        assertThat(clienteSemEndereco.getEndereco()).isNull();
    }

    private JwtRequestPostProcessor jwtEmpresa(Long empresaId) {
        return jwt()
                .jwt(b -> b.subject("10")
                        .claim(JwtTokenService.CLAIM_TOKEN_TYPE, JwtTokenService.TIPO_ACCESS)
                        .claim(JwtTokenService.CLAIM_EMPRESA_ID, empresaId)
                        .claim(JwtTokenService.CLAIM_AUTHORITIES, List.of("ROLE_GERENTE")))
                .authorities(new SimpleGrantedAuthority("ROLE_GERENTE"));
    }

    private Empresa salvarEmpresa(String nome, String cnpj) {
        Empresa e = new Empresa();
        e.setNomeFantasia(nome);
        e.setCnpj(cnpj);
        e.setStatusAssinatura(true);
        e.setValidade(Instant.now().plus(30, ChronoUnit.DAYS));
        return empresaRepository.save(e);
    }
}
