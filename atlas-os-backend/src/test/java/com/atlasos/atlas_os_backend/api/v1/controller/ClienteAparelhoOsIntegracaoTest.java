package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway;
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
import static org.hamcrest.Matchers.nullValue;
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

    @Test
    @DisplayName("CLI-07: deve retornar perfil 360 com indicadores reais, atualizar avaliação (200/400) e isolar cross-tenant (404)")
    void deveConsultarPerfil360EAtualizarAvaliacaoComIsolamentoCrossTenant() throws Exception {
        // Sem autenticacao -> 401 nos dois endpoints
        mockMvc.perform(get(ApiBasePaths.CLIENTE_ROOT + "/1/perfil-360"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/1/avaliacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "avaliacaoGeral": 5 }
                                """))
                .andExpect(status().isUnauthorized());

        // 1. Cadastrar cliente na Empresa A
        MvcResult cliRes = mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Perfil 360",
                                  "telefone": "(11) 98765-4321",
                                  "email": "carlos@cliente.com"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long clienteId = objectMapper.readTree(cliRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Cadastrar 2 aparelhos para o cliente
        long aparelho1Id = cadastrarAparelho(empresaA.getId(), clienteId, "356938035643809", "Preto");
        long aparelho2Id = cadastrarAparelho(empresaA.getId(), clienteId, "490154203237518", "Branco");

        // 3. Criar 3 OS: 1 ENTREGUE (250.00), 1 CONCLUIDA (150.00) e 1 AGUARDANDO_APROVACAO (900.00 - nao deve somar)
        long osEntregueId = abrirOrdemServico(empresaA.getId(), clienteId, aparelho1Id, "Troca de tela");
        avancarParaOrcamento(empresaA.getId(), osEntregueId, "Troca frontal", "280.00", "30.00");
        concluirOrdemServico(empresaA.getId(), osEntregueId, 90);
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osEntregueId + "/entrega")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk());

        long osConcluidaId = abrirOrdemServico(empresaA.getId(), clienteId, aparelho2Id, "Troca de bateria");
        avancarParaOrcamento(empresaA.getId(), osConcluidaId, "Bateria substituida", "150.00", "0.00");
        concluirOrdemServico(empresaA.getId(), osConcluidaId, 60);

        long osAguardandoId = abrirOrdemServico(empresaA.getId(), clienteId, aparelho1Id, "Placa nao liga");
        avancarParaOrcamento(empresaA.getId(), osAguardandoId, "Reparo em placa", "900.00", "0.00");

        // 4. PUT /avaliacao -> 400 para nota 6 (fora de 1..5)
        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId + "/avaliacao")
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "avaliacaoGeral": 6,
                                  "observacaoAvaliacao": "Nota acima do permitido"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields['avaliacaoGeral']").exists());

        // 5. PUT /avaliacao -> 200 com nota 5 e observacao normalizada
        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId + "/avaliacao")
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "avaliacaoGeral": 5,
                                  "observacaoAvaliacao": "  Cliente recorrente, aprova rápido  "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avaliacaoGeral").value(5))
                .andExpect(jsonPath("$.observacaoAvaliacao").value("Cliente recorrente, aprova rápido"));

        // 6. GET /perfil-360 na Empresa A -> contadores reais, soma apenas CONCLUIDA+ENTREGUE e historico das 3 OS
        mockMvc.perform(get(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId + "/perfil-360")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cliente.id").value(clienteId))
                .andExpect(jsonPath("$.cliente.avaliacaoGeral").value(5))
                .andExpect(jsonPath("$.cliente.observacaoAvaliacao").value("Cliente recorrente, aprova rápido"))
                .andExpect(jsonPath("$.totalAparelhosCadastrados").value(2))
                .andExpect(jsonPath("$.totalOrdensServico").value(3))
                .andExpect(jsonPath("$.totalReparosConcluidos").value(2))
                .andExpect(jsonPath("$.valorTotalGasto").value(400.0))
                .andExpect(jsonPath("$.ordensServico.length()").value(3))
                .andExpect(jsonPath("$.ordensServico[0].codigoPublico").isNotEmpty())
                .andExpect(jsonPath("$.ordensServico[0].descricaoAparelho").value("Apple iPhone 15 Pro"));

        // 7. Isolamento cross-tenant: Empresa B recebe 404 em perfil-360 e avaliacao
        mockMvc.perform(get(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId + "/perfil-360")
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());

        mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/" + clienteId + "/avaliacao")
                        .with(jwtEmpresa(empresaB.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "avaliacaoGeral": 1,
                                  "observacaoAvaliacao": "Tentativa cross-tenant"
                                }
                                """))
                .andExpect(status().isNotFound());

        var clienteEmpresaA = clienteRepository.findByIdAndEmpresaId(clienteId, empresaA.getId()).orElseThrow();
        assertThat(clienteEmpresaA.getAvaliacaoGeral()).isEqualTo(5);
        assertThat(clienteEmpresaA.getObservacaoAvaliacao()).isEqualTo("Cliente recorrente, aprova rápido");
    }

    @Test
    @DisplayName("deve validar IMEI via GET /validar-imei exigindo JWT e diferenciando IMEI válido e inválido")
    void deveValidarImeiNoEndpointDedicado() throws Exception {
        mockMvc.perform(get(ApiBasePaths.APARELHO_ROOT + "/validar-imei")
                        .param("imei", "356938035643809"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get(ApiBasePaths.APARELHO_ROOT + "/validar-imei")
                        .param("imei", "356938-03-564380-9")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imei").value("356938035643809"))
                .andExpect(jsonPath("$.luhnValido").value(true))
                .andExpect(jsonPath("$.situacao").value("NAO_VERIFICADO"))
                .andExpect(jsonPath("$.bloqueado").value(false))
                .andExpect(jsonPath("$.urlVerificacaoManual").value(ConsultaImeiGateway.URL_CONSULTA_ANATEL));

        mockMvc.perform(get(ApiBasePaths.APARELHO_ROOT + "/validar-imei")
                        .param("imei", "356938035643800")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imei").value("356938035643800"))
                .andExpect(jsonPath("$.luhnValido").value(false))
                .andExpect(jsonPath("$.situacao").value("NAO_VERIFICADO"))
                .andExpect(jsonPath("$.bloqueado").value(false));
    }

    @Test
    @DisplayName("deve retornar 422 ao cadastrar aparelho via POST /aparelhos com IMEI inválido")
    void deveRetornar422AoCadastrarAparelhoComImeiInvalido() throws Exception {
        MvcResult cliRes = mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Pereira",
                                  "telefone": "(11) 97777-3333"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long clienteId = objectMapper.readTree(cliRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post(ApiBasePaths.APARELHO_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "celularId": %d,
                                  "imei": "356938035643800",
                                  "cor": "Preto"
                                }
                                """.formatted(clienteId, celularCatalogo.getId())))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"));
    }

    @Test
    @DisplayName("OS-13: deve emitir OS com checklist funcional completo, retornar todos os itens no GET e gerar PDF válido (200)")
    void deveEmitirOsComChecklistFuncionalCompletoRetornarNoDetalheEGerarPdf() throws Exception {
        long clienteId = cadastrarCliente(empresaA.getId(), "Fernanda Checklist", "(11) 96666-1111");
        long aparelhoId = cadastrarAparelho(empresaA.getId(), clienteId, "356938035643809", "Azul");

        // Valor de enum inválido no checklist -> 400 Bad Request
        mockMvc.perform(post(ApiBasePaths.ORDEM_SERVICO_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "aparelhoId": %d,
                                  "relatoCliente": "Teste de validação de enum",
                                  "checklistEntrada": {
                                    "liga": true,
                                    "telaQuebrada": false,
                                    "carregadorIncluso": false,
                                    "chipIncluso": false,
                                    "somAltoFalante": "INVALIDO"
                                  }
                                }
                                """.formatted(clienteId, aparelhoId)))
                .andExpect(status().isBadRequest());

        // Emissão com os 4 booleanos + observação + todos os 9 itens funcionais (OK, DEFEITO, NAO_TESTADO)
        MvcResult osRes = mockMvc.perform(post(ApiBasePaths.ORDEM_SERVICO_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "aparelhoId": %d,
                                  "relatoCliente": "Lanterna não acende e câmera traseira desfocada",
                                  "checklistEntrada": {
                                    "liga": true,
                                    "telaQuebrada": false,
                                    "carregadorIncluso": true,
                                    "chipIncluso": false,
                                    "observacoesChecklist": "  Aparelho com marcas leves na lateral  ",
                                    "somAltoFalante": "OK",
                                    "microfone": "OK",
                                    "conectorCarga": "NAO_TESTADO",
                                    "lanternaFlash": "DEFEITO",
                                    "cameraFrontal": "OK",
                                    "cameraTraseira": "DEFEITO",
                                    "biometriaFaceId": "NAO_TESTADO",
                                    "wifiSinal": "OK",
                                    "botoesFisicos": "OK"
                                  }
                                }
                                """.formatted(clienteId, aparelhoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andReturn();

        long osId = objectMapper.readTree(osRes.getResponse().getContentAsString()).get("id").asLong();

        // GET /api/v1/ordens-servico/{id} retorna todos os campos do checklist corretamente
        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId)
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checklistEntrada.liga").value(true))
                .andExpect(jsonPath("$.checklistEntrada.telaQuebrada").value(false))
                .andExpect(jsonPath("$.checklistEntrada.carregadorIncluso").value(true))
                .andExpect(jsonPath("$.checklistEntrada.chipIncluso").value(false))
                .andExpect(jsonPath("$.checklistEntrada.observacoesChecklist").value("Aparelho com marcas leves na lateral"))
                .andExpect(jsonPath("$.checklistEntrada.somAltoFalante").value("OK"))
                .andExpect(jsonPath("$.checklistEntrada.microfone").value("OK"))
                .andExpect(jsonPath("$.checklistEntrada.conectorCarga").value("NAO_TESTADO"))
                .andExpect(jsonPath("$.checklistEntrada.lanternaFlash").value("DEFEITO"))
                .andExpect(jsonPath("$.checklistEntrada.cameraFrontal").value("OK"))
                .andExpect(jsonPath("$.checklistEntrada.cameraTraseira").value("DEFEITO"))
                .andExpect(jsonPath("$.checklistEntrada.biometriaFaceId").value("NAO_TESTADO"))
                .andExpect(jsonPath("$.checklistEntrada.wifiSinal").value("OK"))
                .andExpect(jsonPath("$.checklistEntrada.botoesFisicos").value("OK"));

        // GET /api/v1/ordens-servico/{id}/pdf (tipo padrão ENTRADA) gera PDF válido (HTTP 200)
        byte[] pdfBytes = mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/pdf")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(pdfBytes.length).isGreaterThan(500);
        assertThat(new String(pdfBytes, 0, 5)).isEqualTo("%PDF-");

        // Isolamento cross-tenant (Empresa B recebe 404)
        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId)
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/pdf")
                        .with(jwtEmpresa(empresaB.getId())))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("OS-13: deve manter retrocompatibilidade emitindo OS apenas com os 4 campos booleanos originais do checklist e 9 itens nulos")
    void deveManterRetrocompatibilidadeComChecklistApenasCamposBooleanosOriginais() throws Exception {
        long clienteId = cadastrarCliente(empresaA.getId(), "Roberto Legado", "(11) 95555-2222");
        long aparelhoId = cadastrarAparelho(empresaA.getId(), clienteId, "490154203237518", "Cinza");

        MvcResult osRes = mockMvc.perform(post(ApiBasePaths.ORDEM_SERVICO_ROOT)
                        .with(jwtEmpresa(empresaA.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "aparelhoId": %d,
                                  "relatoCliente": "Troca preventiva de bateria",
                                  "checklistEntrada": {
                                    "liga": true,
                                    "telaQuebrada": false,
                                    "carregadorIncluso": true,
                                    "chipIncluso": false
                                  }
                                }
                                """.formatted(clienteId, aparelhoId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andReturn();

        long osId = objectMapper.readTree(osRes.getResponse().getContentAsString()).get("id").asLong();

        // GET detalhe confirma os 4 booleanos originais e os 9 novos itens opcionais como null
        mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId)
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checklistEntrada.liga").value(true))
                .andExpect(jsonPath("$.checklistEntrada.telaQuebrada").value(false))
                .andExpect(jsonPath("$.checklistEntrada.carregadorIncluso").value(true))
                .andExpect(jsonPath("$.checklistEntrada.chipIncluso").value(false))
                .andExpect(jsonPath("$.checklistEntrada.observacoesChecklist").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.somAltoFalante").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.microfone").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.conectorCarga").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.lanternaFlash").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.cameraFrontal").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.cameraTraseira").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.biometriaFaceId").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.wifiSinal").value(nullValue()))
                .andExpect(jsonPath("$.checklistEntrada.botoesFisicos").value(nullValue()));

        var osPersistida = ordemServicoRepository.findByIdAndEmpresaId(osId, empresaA.getId()).orElseThrow();
        assertThat(osPersistida.getChecklistEntrada()).isNotNull();
        assertThat(osPersistida.getChecklistEntrada().getSomAltoFalante()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getMicrofone()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getConectorCarga()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getLanternaFlash()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getCameraFrontal()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getCameraTraseira()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getBiometriaFaceId()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getWifiSinal()).isNull();
        assertThat(osPersistida.getChecklistEntrada().getBotoesFisicos()).isNull();

        // PDF com os 9 itens opcionais nulos deve continuar gerando normalmente (HTTP 200)
        byte[] pdfBytes = mockMvc.perform(get(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/pdf")
                        .with(jwtEmpresa(empresaA.getId())))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(pdfBytes.length).isGreaterThan(500);
        assertThat(new String(pdfBytes, 0, 5)).isEqualTo("%PDF-");
    }

    private long cadastrarCliente(Long empresaId, String nome, String telefone) throws Exception {
        MvcResult res = mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                        .with(jwtEmpresa(empresaId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "%s",
                                  "telefone": "%s"
                                }
                                """.formatted(nome, telefone)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long cadastrarAparelho(Long empresaId, long clienteId, String imei, String cor) throws Exception {
        MvcResult res = mockMvc.perform(post(ApiBasePaths.APARELHO_ROOT)
                        .with(jwtEmpresa(empresaId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "celularId": %d,
                                  "imei": "%s",
                                  "cor": "%s"
                                }
                                """.formatted(clienteId, celularCatalogo.getId(), imei, cor)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private long abrirOrdemServico(Long empresaId, long clienteId, long aparelhoId, String relato) throws Exception {
        MvcResult res = mockMvc.perform(post(ApiBasePaths.ORDEM_SERVICO_ROOT)
                        .with(jwtEmpresa(empresaId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": %d,
                                  "aparelhoId": %d,
                                  "relatoCliente": "%s"
                                }
                                """.formatted(clienteId, aparelhoId, relato)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private void avancarParaOrcamento(Long empresaId, long osId, String laudo, String maoDeObra, String desconto) throws Exception {
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/analise")
                        .with(jwtEmpresa(empresaId)))
                .andExpect(status().isOk());
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/orcamento")
                        .with(jwtEmpresa(empresaId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "laudoTecnico": "%s",
                                  "valorMaoDeObra": %s,
                                  "valorDesconto": %s
                                }
                                """.formatted(laudo, maoDeObra, desconto)))
                .andExpect(status().isOk());
    }

    private void concluirOrdemServico(Long empresaId, long osId, int garantiaDias) throws Exception {
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/aprovacao")
                        .with(jwtEmpresa(empresaId)))
                .andExpect(status().isOk());
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/reparo")
                        .with(jwtEmpresa(empresaId)))
                .andExpect(status().isOk());
        mockMvc.perform(put(ApiBasePaths.ORDEM_SERVICO_ROOT + "/" + osId + "/conclusao")
                        .with(jwtEmpresa(empresaId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "garantiaDias": %d }
                                """.formatted(garantiaDias)))
                .andExpect(status().isOk());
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
