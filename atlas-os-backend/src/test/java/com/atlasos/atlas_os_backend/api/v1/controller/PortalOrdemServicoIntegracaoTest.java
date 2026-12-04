package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.domain.model.Aparelho;
import com.atlasos.atlas_os_backend.domain.model.ChecklistEntrada;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.model.HistoricoOrdemServico;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import com.atlasos.atlas_os_backend.domain.repository.AparelhoRepository;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import com.atlasos.atlas_os_backend.domain.repository.OrdemServicoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:portal_os_it_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.ddl-auto=create-drop",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.issuer=atlas-os-api-test",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-portal-os-atlas-os-2026-hs256"
})
@DisplayName("PortalOrdemServicoController — Endpoints Públicos PORTAL-01 e PORTAL-02 (Integração)")
class PortalOrdemServicoIntegracaoTest {

    private static final String RESPONSAVEL_PORTAL = "Cliente (Portal Público)";
    private static final String CPF_CLIENTE_SENSIVEL = "98765432100";
    private static final String EMAIL_CLIENTE_SENSIVEL = "maria.silva.privado@cliente.com";
    private static final String TELEFONE_CLIENTE_SENSIVEL = "11987654321";
    private static final String IMEI_SENSIVEL = "356938035643809";
    private static final String SERIE_SENSIVEL = "SN-APPLE-99887766";

    @Autowired
    private WebApplicationContext webApplicationContext;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private AparelhoRepository aparelhoRepository;
    @Autowired
    private OrdemServicoRepository ordemServicoRepository;
    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private Empresa empresa;
    private Cliente cliente;
    private Aparelho aparelho;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();

        ordemServicoRepository.deleteAll();
        aparelhoRepository.deleteAll();
        clienteRepository.deleteAll();
        empresaRepository.deleteAll();

        empresa = criarEmpresa("TechFix Assistência", "11111111000101", "1133334444");
        cliente = criarCliente(empresa, "Maria Aparecida Silva");
        aparelho = criarAparelho(empresa, cliente, "Apple", "iPhone 15 Pro");
    }

    @Test
    @DisplayName("PORTAL-01: GET público sem JWT deve retornar 200 com Cache-Control no-store e sem vazar PII")
    void deveConsultarOsPublicaSemJwtSemExporPii() throws Exception {
        OrdemServico os = criarOsAguardandoAprovacao();

        MvcResult result = mockMvc.perform(get(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + os.getCodigoPublico()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigoPublico").value(os.getCodigoPublico()))
                .andExpect(jsonPath("$.nomeEmpresa").value("TechFix Assistência"))
                .andExpect(jsonPath("$.telefoneEmpresa").value("1133334444"))
                .andExpect(jsonPath("$.primeiroNomeCliente").value("Maria"))
                .andExpect(jsonPath("$.marcaAparelho").value("Apple"))
                .andExpect(jsonPath("$.modeloAparelho").value("iPhone 15 Pro"))
                .andExpect(jsonPath("$.status").value("AGUARDANDO_APROVACAO"))
                .andExpect(jsonPath("$.valorMaoDeObra").value(280.0))
                .andExpect(jsonPath("$.valorDesconto").value(30.0))
                .andExpect(jsonPath("$.valorTotal").value(250.0))
                .andExpect(jsonPath("$.podeAprovarOuReprovar").value(true))
                .andExpect(jsonPath("$.historico.length()").value(3))
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.clienteId").doesNotExist())
                .andExpect(jsonPath("$.empresaId").doesNotExist())
                .andExpect(jsonPath("$.aparelhoId").doesNotExist())
                .andExpect(jsonPath("$.cpfCnpj").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.telefoneCliente").doesNotExist())
                .andExpect(jsonPath("$.imei").doesNotExist())
                .andExpect(jsonPath("$.numeroSerie").doesNotExist())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        assertThat(json.get("primeiroNomeCliente").asText()).isEqualTo("Maria");
        assertThat(body).doesNotContain(
                "Aparecida",
                "Silva",
                CPF_CLIENTE_SENSIVEL,
                EMAIL_CLIENTE_SENSIVEL,
                TELEFONE_CLIENTE_SENSIVEL,
                IMEI_SENSIVEL,
                SERIE_SENSIVEL
        );
    }

    @Test
    @DisplayName("PORTAL-01: GET público com UUID inexistente deve retornar 404 ProblemDetail")
    void deveRetornar404QuandoCodigoPublicoInexistente() throws Exception {
        String uuidInexistente = UUID.randomUUID().toString();

        mockMvc.perform(get(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + uuidInexistente))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.type").value("/errors/recurso-nao-encontrado"));
    }

    @Test
    @DisplayName("PORTAL-01: GET público com formato inválido (não UUID) deve retornar 404 anti-enumeração")
    void deveRetornar404QuandoCodigoPublicoFormatoInvalido() throws Exception {
        mockMvc.perform(get(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/invalido-123"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.type").value("/errors/recurso-nao-encontrado"));
    }

    @Test
    @DisplayName("PORTAL-02: POST /aprovar sem JWT deve aprovar OS AGUARDANDO_APROVACAO e registrar responsável no histórico")
    void deveAprovarOrcamentoViaPortalPublicoSemJwt() throws Exception {
        OrdemServico os = criarOsAguardandoAprovacao();

        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + os.getCodigoPublico() + "/aprovar"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(jsonPath("$.status").value("APROVADA"))
                .andExpect(jsonPath("$.podeAprovarOuReprovar").value(false))
                .andExpect(jsonPath("$.historico.length()").value(4))
                .andExpect(jsonPath("$.historico[3].status").value("APROVADA"))
                .andExpect(jsonPath("$.historico[3].observacao").value("Orçamento aprovado."));

        OrdemServico atualizada = ordemServicoRepository.findDetalhadaByCodigoPublico(os.getCodigoPublico())
                .orElseThrow();
        assertThat(atualizada.getStatus()).isEqualTo(StatusOrdemServico.APROVADA);
        HistoricoOrdemServico ultimoHistorico = atualizada.getHistorico().getLast();
        assertThat(ultimoHistorico.getStatusNovo()).isEqualTo(StatusOrdemServico.APROVADA);
        assertThat(ultimoHistorico.getResponsavel()).isEqualTo(RESPONSAVEL_PORTAL);
    }

    @Test
    @DisplayName("PORTAL-02: POST /aprovar deve retornar 422 ProblemDetail quando OS não está AGUARDANDO_APROVACAO")
    void deveRetornar422AoAprovarOsForaDeAguardandoAprovacao() throws Exception {
        OrdemServico osAberta = criarOsAberta();

        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + osAberta.getCodigoPublico() + "/aprovar"))
                .andExpect(status().is(422))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"));

        OrdemServico osJaAprovada = criarOsAguardandoAprovacao();
        osJaAprovada.aprovar("Técnico", OffsetDateTime.now(ZoneOffset.UTC));
        ordemServicoRepository.save(osJaAprovada);

        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + osJaAprovada.getCodigoPublico() + "/aprovar"))
                .andExpect(status().is(422))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"));
    }

    @Test
    @DisplayName("PORTAL-02: POST /reprovar sem JWT com motivo deve cancelar OS e registrar motivo e responsável")
    void deveReprovarOrcamentoComMotivoViaPortalPublicoSemJwt() throws Exception {
        OrdemServico os = criarOsAguardandoAprovacao();

        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + os.getCodigoPublico() + "/reprovar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "motivo": "Valor acima do orçamento previsto."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, containsString("no-store")))
                .andExpect(jsonPath("$.status").value("CANCELADA"))
                .andExpect(jsonPath("$.podeAprovarOuReprovar").value(false))
                .andExpect(jsonPath("$.historico.length()").value(4))
                .andExpect(jsonPath("$.historico[3].status").value("CANCELADA"))
                .andExpect(jsonPath("$.historico[3].observacao")
                        .value("Orçamento reprovado pelo cliente: Valor acima do orçamento previsto."));

        OrdemServico atualizada = ordemServicoRepository.findDetalhadaByCodigoPublico(os.getCodigoPublico())
                .orElseThrow();
        assertThat(atualizada.getStatus()).isEqualTo(StatusOrdemServico.CANCELADA);
        HistoricoOrdemServico ultimoHistorico = atualizada.getHistorico().getLast();
        assertThat(ultimoHistorico.getResponsavel()).isEqualTo(RESPONSAVEL_PORTAL);
        assertThat(ultimoHistorico.getObservacao()).contains("Valor acima do orçamento previsto.");
    }

    @Test
    @DisplayName("PORTAL-02: POST /reprovar com motivo em branco aceita motivo opcional e valida erro 400 (>450 chars) e 422 (status inválido)")
    void deveTratarMotivoEmBrancoValidacaoDeTamanhoEStatusInvalidoNaReprovacao() throws Exception {
        // 1. Motivo vazio/em branco é opcional no DTO -> cancela usando mensagem padrão do portal público
        OrdemServico osAguardando = criarOsAguardandoAprovacao();
        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + osAguardando.getCodigoPublico() + "/reprovar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "motivo": "   "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADA"))
                .andExpect(jsonPath("$.historico[3].observacao")
                        .value("Orçamento reprovado pelo cliente via portal público."));

        // 2. Motivo acima de 450 caracteres -> 400 Bad Request (Bean Validation)
        OrdemServico osMotivoLongo = criarOsAguardandoAprovacao();
        String motivoExcedente = "a".repeat(451);
        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + osMotivoLongo.getCodigoPublico() + "/reprovar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "motivo": "%s"
                                }
                                """.formatted(motivoExcedente)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.type").value("/errors/dados-invalidos"))
                .andExpect(jsonPath("$.fields.motivo").exists());

        // 3. OS fora de AGUARDANDO_APROVACAO -> 422 Unprocessable Entity
        OrdemServico osAberta = criarOsAberta();
        mockMvc.perform(post(ApiBasePaths.PUBLICO_ORDEM_SERVICO_ROOT + "/" + osAberta.getCodigoPublico() + "/reprovar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "motivo": "Não quero aguardar"
                                }
                                """))
                .andExpect(status().is(422))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"));
    }

    private OrdemServico criarOsAberta() {
        OffsetDateTime agoraUtc = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MILLIS);
        OrdemServico os = OrdemServico.abrir(
                empresa,
                cliente,
                aparelho,
                null,
                "Tela trincada e touch falhando",
                new ChecklistEntrada(true, true, false, false, null),
                null,
                "Atendente",
                agoraUtc
        );
        return ordemServicoRepository.save(os);
    }

    private OrdemServico criarOsAguardandoAprovacao() {
        OffsetDateTime agoraUtc = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MILLIS);
        OrdemServico os = OrdemServico.abrir(
                empresa,
                cliente,
                aparelho,
                null,
                "Tela trincada e touch falhando",
                new ChecklistEntrada(true, true, false, false, null),
                null,
                "Atendente",
                agoraUtc.minusMinutes(20)
        );
        os.iniciarAnalise("Técnico", agoraUtc.minusMinutes(10));
        os.aguardarAprovacao(
                "Troca do módulo frontal completo",
                new BigDecimal("280.00"),
                new BigDecimal("30.00"),
                "Técnico",
                agoraUtc.minusMinutes(5)
        );
        return ordemServicoRepository.save(os);
    }

    private Empresa criarEmpresa(String nomeFantasia, String cnpj, String telefone) {
        Empresa e = new Empresa();
        e.setNomeFantasia(nomeFantasia);
        e.setCnpj(cnpj);
        e.setTelefone(telefone);
        e.setStatusAssinatura(true);
        e.setValidade(Instant.now().plus(30, ChronoUnit.DAYS));
        return empresaRepository.save(e);
    }

    private Cliente criarCliente(Empresa empresa, String nome) {
        Cliente c = new Cliente();
        c.setEmpresa(empresa);
        c.setNome(nome);
        c.setCpfCnpj(CPF_CLIENTE_SENSIVEL);
        c.setTelefone(TELEFONE_CLIENTE_SENSIVEL);
        c.setEmail(EMAIL_CLIENTE_SENSIVEL);
        return clienteRepository.save(c);
    }

    private Aparelho criarAparelho(Empresa empresa, Cliente cliente, String marca, String modelo) {
        Aparelho a = new Aparelho();
        a.setEmpresa(empresa);
        a.setCliente(cliente);
        a.setMarca(marca);
        a.setModelo(modelo);
        a.setImei(IMEI_SENSIVEL);
        a.setNumeroSerie(SERIE_SENSIVEL);
        a.setCor("Titânio Natural");
        return aparelhoRepository.save(a);
    }
}
