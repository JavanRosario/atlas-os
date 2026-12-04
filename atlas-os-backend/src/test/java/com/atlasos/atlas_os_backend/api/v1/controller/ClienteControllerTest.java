package com.atlasos.atlas_os_backend.api.v1.controller;

import com.atlasos.atlas_os_backend.api.exceptionhandler.ApiExceptionHandler;
import com.atlasos.atlas_os_backend.api.v1.ApiBasePaths;
import com.atlasos.atlas_os_backend.api.v1.mapper.ClienteMapper;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.EnderecoCliente;
import com.atlasos.atlas_os_backend.domain.service.CadastroClienteService;
import com.atlasos.atlas_os_backend.domain.service.ClientePerfil360QueryService;
import com.atlasos.atlas_os_backend.utils.ClienteTestDataBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.StaticMessageSource;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteController")
class ClienteControllerTest {

    @Mock
    private CadastroClienteService cadastroClienteService;

    @Mock
    private ClientePerfil360QueryService clientePerfil360QueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        ClienteMapper clienteMapper = Mappers.getMapper(ClienteMapper.class);
        ClienteController controller = new ClienteController(
                cadastroClienteService, clientePerfil360QueryService, clienteMapper);

        this.mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler(new StaticMessageSource()))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Nested
    @DisplayName("POST /api/v1/clientes")
    class Cadastrar {

        @Test
        @DisplayName("Deve retornar 201 Created com endereço completo mapeado quando dados forem válidos")
        void deveRetornar201ComEnderecoCompleto_QuandoDadosValidos() throws Exception {
            Cliente salvo = ClienteTestDataBuilder.umClienteComEndereco()
                    .comId(15L)
                    .construir();

            when(cadastroClienteService.cadastrar(
                    eq("Maria Silva"),
                    eq("123.456.789-01"),
                    eq("(11) 98888-1111"),
                    eq("maria@cliente.com"),
                    eq("Prefere contato via WhatsApp"),
                    any(EnderecoCliente.class)
            )).thenReturn(salvo);

            mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "cpfCnpj": "123.456.789-01",
                                      "telefone": "(11) 98888-1111",
                                      "email": "maria@cliente.com",
                                      "observacoes": "Prefere contato via WhatsApp",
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
                    .andExpect(header().string("Location", "http://localhost" + ApiBasePaths.CLIENTE_ROOT + "/15"))
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(15))
                    .andExpect(jsonPath("$.endereco.cep").value("01310100"))
                    .andExpect(jsonPath("$.endereco.logradouro").value("Avenida Paulista"))
                    .andExpect(jsonPath("$.endereco.numero").value("1578"))
                    .andExpect(jsonPath("$.endereco.complemento").value("Sala 42"))
                    .andExpect(jsonPath("$.endereco.bairro").value("Bela Vista"))
                    .andExpect(jsonPath("$.endereco.cidade").value("São Paulo"))
                    .andExpect(jsonPath("$.endereco.uf").value("SP"));

            ArgumentCaptor<EnderecoCliente> enderecoCaptor = ArgumentCaptor.forClass(EnderecoCliente.class);
            verify(cadastroClienteService).cadastrar(
                    eq("Maria Silva"),
                    eq("123.456.789-01"),
                    eq("(11) 98888-1111"),
                    eq("maria@cliente.com"),
                    eq("Prefere contato via WhatsApp"),
                    enderecoCaptor.capture()
            );
            assertThat(enderecoCaptor.getValue().getCep()).isEqualTo("01310-100");
            assertThat(enderecoCaptor.getValue().getUf()).isEqualTo("sp");
            verifyNoMoreInteractions(cadastroClienteService);
        }

        @Test
        @DisplayName("Deve retornar 201 Created com endereco null quando endereço for omitido ou em branco")
        void deveRetornar201ComEnderecoNull_QuandoEnderecoEmBranco() throws Exception {
            Cliente salvo = ClienteTestDataBuilder.umClientePadrao()
                    .comId(16L)
                    .comEndereco(null)
                    .construir();

            when(cadastroClienteService.cadastrar(
                    eq("Maria Silva"),
                    isNull(),
                    eq("(11) 98888-1111"),
                    isNull(),
                    isNull(),
                    any(EnderecoCliente.class)
            )).thenReturn(salvo);

            mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "telefone": "(11) 98888-1111",
                                      "endereco": {
                                        "cep": "",
                                        "logradouro": "   ",
                                        "numero": "",
                                        "complemento": null,
                                        "bairro": " ",
                                        "cidade": "",
                                        "uf": ""
                                      }
                                    }
                                    """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(16))
                    .andExpect(jsonPath("$.endereco").value(nullValue()));

            verify(cadastroClienteService).cadastrar(
                    eq("Maria Silva"), isNull(), eq("(11) 98888-1111"), isNull(), isNull(), any(EnderecoCliente.class));
        }

        @Test
        @DisplayName("Deve retornar 400 Bad Request quando CEP do endereço for inválido (Bean Validation)")
        void deveRetornar400_QuandoCepForInvalido() throws Exception {
            mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "telefone": "(11) 98888-1111",
                                      "endereco": {
                                        "cep": "01310-10",
                                        "uf": "SP"
                                      }
                                    }
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value("/errors/dados-invalidos"))
                    .andExpect(jsonPath("$.fields['endereco.cep']").exists());

            verifyNoInteractions(cadastroClienteService);
        }

        @Test
        @DisplayName("Deve retornar 400 Bad Request quando UF do endereço for inválida (Bean Validation)")
        void deveRetornar400_QuandoUfForInvalida() throws Exception {
            mockMvc.perform(post(ApiBasePaths.CLIENTE_ROOT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "telefone": "(11) 98888-1111",
                                      "endereco": {
                                        "cep": "01310-100",
                                        "uf": "S1"
                                      }
                                    }
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value("/errors/dados-invalidos"))
                    .andExpect(jsonPath("$.fields['endereco.uf']").exists());

            verifyNoInteractions(cadastroClienteService);
        }
    }

    @Nested
    @DisplayName("PUT /api/v1/clientes/{clienteId}")
    class Atualizar {

        @Test
        @DisplayName("Deve retornar 200 OK com endereço atualizado quando dados forem válidos")
        void deveRetornar200ComEnderecoAtualizado_QuandoDadosValidos() throws Exception {
            Cliente atualizado = ClienteTestDataBuilder.umClienteComEndereco()
                    .comId(20L)
                    .construir();

            when(cadastroClienteService.atualizar(
                    eq(20L),
                    eq("Maria Silva"),
                    eq("123.456.789-01"),
                    eq("(11) 98888-1111"),
                    isNull(),
                    isNull(),
                    any(EnderecoCliente.class)
            )).thenReturn(atualizado);

            mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/{clienteId}", 20L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "cpfCnpj": "123.456.789-01",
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
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(20))
                    .andExpect(jsonPath("$.endereco.cep").value("01310100"))
                    .andExpect(jsonPath("$.endereco.uf").value("SP"));

            verify(cadastroClienteService).atualizar(
                    eq(20L), eq("Maria Silva"), eq("123.456.789-01"), eq("(11) 98888-1111"),
                    isNull(), isNull(), any(EnderecoCliente.class));
        }

        @Test
        @DisplayName("Deve retornar 400 Bad Request na atualização quando CEP ou UF forem inválidos")
        void deveRetornar400NaAtualizacao_QuandoCepOuUfForemInvalidos() throws Exception {
            mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/{clienteId}", 20L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "telefone": "(11) 98888-1111",
                                      "endereco": {
                                        "cep": "999999999",
                                        "uf": "SPO"
                                      }
                                    }
                                    """))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").value("/errors/dados-invalidos"))
                    .andExpect(jsonPath("$.fields['endereco.cep']").exists())
                    .andExpect(jsonPath("$.fields['endereco.uf']").exists());

            verifyNoInteractions(cadastroClienteService);
        }

        @Test
        @DisplayName("Deve retornar 422 Unprocessable Entity quando serviço lançar NegocioException")
        void deveRetornar422_QuandoServicoLancarNegocioException() throws Exception {
            when(cadastroClienteService.atualizar(
                    eq(20L), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new NegocioException("CEP deve conter exatamente 8 dígitos numéricos."));

            mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/{clienteId}", 20L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "telefone": "(11) 98888-1111",
                                      "endereco": {
                                        "cep": "01310-100",
                                        "uf": "SP"
                                      }
                                    }
                                    """))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.type").value("/errors/regra-de-negocio"));
        }

        @Test
        @DisplayName("Deve retornar 404 Not Found quando cliente não existir ou pertencer a outro tenant")
        void deveRetornar404_QuandoClienteNaoEncontrado() throws Exception {
            when(cadastroClienteService.atualizar(
                    eq(999L), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new ClienteNaoEncontradoException(999L));

            mockMvc.perform(put(ApiBasePaths.CLIENTE_ROOT + "/{clienteId}", 999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "nome": "Maria Silva",
                                      "telefone": "(11) 98888-1111"
                                    }
                                    """))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.type").value("/errors/recurso-nao-encontrado"));
        }
    }
}
