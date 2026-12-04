package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.model.EnderecoCliente;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.repository.EmpresaRepository;
import com.atlasos.atlas_os_backend.utils.ClienteTestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CadastroClienteService")
class CadastroClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private EmpresaRepository empresaRepository;

    @Mock
    private SecurityChecks securityChecks;

    @InjectMocks
    private CadastroClienteService service;

    @Nested
    @DisplayName("Cadastro de cliente com endereço (CLI-06)")
    class CadastrarComEndereco {

        @Test
        @DisplayName("deve cadastrar cliente com endereço completo normalizando CEP sem hífen e UF para maiúsculas")
        void deveCadastrarClienteComEnderecoCompletoNormalizandoCepEUf() {
            Empresa empresa = criarEmpresa(10L);
            EnderecoCliente enderecoBruto = ClienteTestDataBuilder.umEnderecoBruto();

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(empresaRepository.findById(10L)).thenReturn(Optional.of(empresa));
            when(clienteRepository.findByEmpresaIdAndCpfCnpj(10L, "12345678901")).thenReturn(Optional.empty());
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
                Cliente c = inv.getArgument(0);
                c.setId(100L);
                return c;
            });

            Cliente salvo = service.cadastrar(
                    "Maria Silva",
                    "123.456.789-01",
                    "(11) 98888-1111",
                    "MARIA@CLIENTE.COM",
                    "  Observação  ",
                    enderecoBruto
            );

            assertThat(salvo.getId()).isEqualTo(100L);
            assertThat(salvo.getEmpresa()).isEqualTo(empresa);
            assertThat(salvo.getEndereco()).isNotNull();
            assertThat(salvo.getEndereco().getCep()).isEqualTo("01310100");
            assertThat(salvo.getEndereco().getLogradouro()).isEqualTo("Avenida Paulista");
            assertThat(salvo.getEndereco().getNumero()).isEqualTo("1578");
            assertThat(salvo.getEndereco().getComplemento()).isEqualTo("Sala 42");
            assertThat(salvo.getEndereco().getBairro()).isEqualTo("Bela Vista");
            assertThat(salvo.getEndereco().getCidade()).isEqualTo("São Paulo");
            assertThat(salvo.getEndereco().getUf()).isEqualTo("SP");
        }

        @Test
        @DisplayName("deve definir endereco como null sem erro quando endereço for nulo ou todo em branco")
        void deveDefinirEnderecoComoNull_QuandoEnderecoForNuloOuTodoEmBranco() {
            Empresa empresa = criarEmpresa(10L);

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(empresaRepository.findById(10L)).thenReturn(Optional.of(empresa));
            when(clienteRepository.findByEmpresaIdAndCpfCnpj(10L, "12345678901")).thenReturn(Optional.empty());
            when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

            Cliente comEnderecoNulo = service.cadastrar(
                    "Maria Silva", "12345678901", "(11) 98888-1111", null, null, null);
            Cliente comEnderecoEmBranco = service.cadastrar(
                    "Maria Silva", "12345678901", "(11) 98888-1111", null, null,
                    ClienteTestDataBuilder.umEnderecoEmBranco());

            assertThat(comEnderecoNulo.getEndereco()).isNull();
            assertThat(comEnderecoEmBranco.getEndereco()).isNull();
        }

        @Test
        @DisplayName("deve lançar NegocioException ao cadastrar com CEP inválido sem persistir")
        void deveLancarNegocioException_QuandoCepForInvalidoNoCadastro() {
            Empresa empresa = criarEmpresa(10L);
            EnderecoCliente enderecoCepInvalido = new EnderecoCliente(
                    "01310-10", "Avenida Paulista", "1578", null, "Bela Vista", "São Paulo", "SP");

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(empresaRepository.findById(10L)).thenReturn(Optional.of(empresa));

            assertThatThrownBy(() -> service.cadastrar(
                    "Maria Silva", null, "(11) 98888-1111", null, null, enderecoCepInvalido))
                    .isInstanceOf(NegocioException.class)
                    .hasMessageContaining("CEP");

            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar NegocioException ao cadastrar com UF inválida sem persistir")
        void deveLancarNegocioException_QuandoUfForInvalidaNoCadastro() {
            Empresa empresa = criarEmpresa(10L);
            EnderecoCliente enderecoUfInvalida = new EnderecoCliente(
                    "01310-100", "Avenida Paulista", "1578", null, "Bela Vista", "São Paulo", "S1");

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(empresaRepository.findById(10L)).thenReturn(Optional.of(empresa));

            assertThatThrownBy(() -> service.cadastrar(
                    "Maria Silva", null, "(11) 98888-1111", null, null, enderecoUfInvalida))
                    .isInstanceOf(NegocioException.class)
                    .hasMessageContaining("UF");

            verify(clienteRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Atualização de cliente e isolamento multi-tenant (CLI-06)")
    class AtualizarComEndereco {

        @Test
        @DisplayName("deve atualizar cliente da própria empresa com endereço normalizando CEP e UF")
        void deveAtualizarClienteComEnderecoNormalizandoCepEUf() {
            Cliente existente = ClienteTestDataBuilder.umClientePadrao()
                    .comId(5L)
                    .comEmpresaId(10L)
                    .construir();

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 10L)).thenReturn(Optional.of(existente));
            when(clienteRepository.findByEmpresaIdAndCpfCnpj(10L, "12345678901")).thenReturn(Optional.of(existente));
            when(clienteRepository.save(existente)).thenReturn(existente);

            Cliente atualizado = service.atualizar(
                    5L,
                    "Maria Atualizada",
                    "123.456.789-01",
                    "(11) 97777-2222",
                    "maria.nova@cliente.com",
                    null,
                    ClienteTestDataBuilder.umEnderecoBruto()
            );

            assertThat(atualizado.getNome()).isEqualTo("Maria Atualizada");
            assertThat(atualizado.getEndereco()).isNotNull();
            assertThat(atualizado.getEndereco().getCep()).isEqualTo("01310100");
            assertThat(atualizado.getEndereco().getUf()).isEqualTo("SP");
            assertThat(atualizado.getEndereco().getLogradouro()).isEqualTo("Avenida Paulista");
        }

        @Test
        @DisplayName("deve limpar endereço existente quando atualização enviar endereço nulo ou todo em branco")
        void deveLimparEndereco_QuandoAtualizacaoEnviarEnderecoEmBrancoOuNulo() {
            Cliente existente = ClienteTestDataBuilder.umClienteComEndereco()
                    .comId(5L)
                    .comEmpresaId(10L)
                    .construir();

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 10L)).thenReturn(Optional.of(existente));
            when(clienteRepository.findByEmpresaIdAndCpfCnpj(10L, "12345678901")).thenReturn(Optional.of(existente));
            when(clienteRepository.save(existente)).thenReturn(existente);

            Cliente atualizado = service.atualizar(
                    5L,
                    "Maria Silva",
                    "12345678901",
                    "(11) 98888-1111",
                    null,
                    null,
                    ClienteTestDataBuilder.umEnderecoEmBranco()
            );

            assertThat(atualizado.getEndereco()).isNull();
        }

        @Test
        @DisplayName("deve lançar NegocioException ao atualizar com CEP ou UF inválidos sem persistir")
        void deveLancarNegocioException_QuandoCepOuUfInvalidosNaAtualizacao() {
            Cliente existente = ClienteTestDataBuilder.umClientePadrao()
                    .comId(5L)
                    .comEmpresaId(10L)
                    .construir();

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 10L)).thenReturn(Optional.of(existente));

            EnderecoCliente cepInvalido = new EnderecoCliente(
                    "1234", "Rua A", "10", null, "Centro", "São Paulo", "SP");
            assertThatThrownBy(() -> service.atualizar(
                    5L, "Maria", null, "(11) 98888-1111", null, null, cepInvalido))
                    .isInstanceOf(NegocioException.class)
                    .hasMessageContaining("CEP");

            EnderecoCliente ufInvalida = new EnderecoCliente(
                    "01310-100", "Rua A", "10", null, "Centro", "São Paulo", "SPO");
            assertThatThrownBy(() -> service.atualizar(
                    5L, "Maria", null, "(11) 98888-1111", null, null, ufInvalida))
                    .isInstanceOf(NegocioException.class)
                    .hasMessageContaining("UF");

            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve preservar isolamento multi-tenant lançando ClienteNaoEncontradoException ao tentar atualizar cliente de outra empresa")
        void devePreservarIsolamentoMultiTenant_AoAtualizarClienteDeOutraEmpresa() {
            when(securityChecks.getEmpresaId()).thenReturn(20L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 20L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.atualizar(
                    5L,
                    "Invasor",
                    null,
                    "(11) 99999-0000",
                    null,
                    null,
                    ClienteTestDataBuilder.umEnderecoBruto()
            ))
                    .isInstanceOf(ClienteNaoEncontradoException.class);

            verify(clienteRepository).findByIdAndEmpresaId(5L, 20L);
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar AccessDeniedException quando usuário não possuir empresa vinculada")
        void deveLancarAccessDeniedException_QuandoUsuarioSemEmpresa() {
            when(securityChecks.getEmpresaId()).thenReturn(null);

            assertThatThrownBy(() -> service.atualizar(
                    5L,
                    "Maria",
                    null,
                    "(11) 98888-1111",
                    null,
                    null,
                    ClienteTestDataBuilder.umEnderecoBruto()
            ))
                    .isInstanceOf(AccessDeniedException.class);

            verify(clienteRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Avaliação interna do cliente (CLI-07)")
    class AtualizarAvaliacao {

        @ParameterizedTest
        @ValueSource(ints = {1, 3, 5})
        @DisplayName("deve atualizar avaliação interna quando nota estiver entre 1 e 5 e normalizar observação")
        void deveAtualizarAvaliacao_QuandoNotaValidaEntreUmECinco(int nota) {
            Cliente existente = ClienteTestDataBuilder.umClientePadrao()
                    .comId(5L)
                    .comEmpresaId(10L)
                    .construir();

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 10L)).thenReturn(Optional.of(existente));
            when(clienteRepository.save(existente)).thenReturn(existente);

            Cliente atualizado = service.atualizarAvaliacao(5L, nota, "  Cliente recorrente  ");

            assertThat(atualizado.getAvaliacaoGeral()).isEqualTo(nota);
            assertThat(atualizado.getObservacaoAvaliacao()).isEqualTo("Cliente recorrente");
            verify(clienteRepository).save(existente);
        }

        @Test
        @DisplayName("deve limpar avaliação e observação quando nota for nula e observação estiver em branco")
        void deveLimparAvaliacao_QuandoNotaNulaEObservacaoEmBranco() {
            Cliente existente = ClienteTestDataBuilder.umClientePadrao()
                    .comId(5L)
                    .comEmpresaId(10L)
                    .comAvaliacaoGeral(4)
                    .comObservacaoAvaliacao("Observação antiga")
                    .construir();

            when(securityChecks.getEmpresaId()).thenReturn(10L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 10L)).thenReturn(Optional.of(existente));
            when(clienteRepository.save(existente)).thenReturn(existente);

            Cliente atualizado = service.atualizarAvaliacao(5L, null, "   ");

            assertThat(atualizado.getAvaliacaoGeral()).isNull();
            assertThat(atualizado.getObservacaoAvaliacao()).isNull();
            verify(clienteRepository).save(existente);
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 0, 6})
        @DisplayName("deve lançar NegocioException quando avaliação estiver fora de 1..5 sem persistir")
        void deveLancarNegocioException_QuandoAvaliacaoForaDeUmACinco(int notaInvalida) {
            when(securityChecks.getEmpresaId()).thenReturn(10L);

            assertThatThrownBy(() -> service.atualizarAvaliacao(5L, notaInvalida, "Obs"))
                    .isInstanceOf(NegocioException.class)
                    .hasMessageContaining("1 e 5 estrelas");

            verify(clienteRepository, never()).findByIdAndEmpresaId(any(), any());
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar ClienteNaoEncontradoException ao tentar avaliar cliente de outra empresa")
        void deveLancarClienteNaoEncontradoException_QuandoAvaliarClienteCrossTenant() {
            when(securityChecks.getEmpresaId()).thenReturn(20L);
            when(clienteRepository.findByIdAndEmpresaId(5L, 20L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.atualizarAvaliacao(5L, 5, "Tentativa indevida"))
                    .isInstanceOf(ClienteNaoEncontradoException.class);

            verify(clienteRepository).findByIdAndEmpresaId(5L, 20L);
            verify(clienteRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve lançar AccessDeniedException ao avaliar cliente sem empresaId vinculado")
        void deveLancarAccessDeniedException_QuandoAvaliarSemEmpresaId() {
            when(securityChecks.getEmpresaId()).thenReturn(null);

            assertThatThrownBy(() -> service.atualizarAvaliacao(5L, 5, "Obs"))
                    .isInstanceOf(AccessDeniedException.class);

            verify(clienteRepository, never()).findByIdAndEmpresaId(any(), any());
            verify(clienteRepository, never()).save(any());
        }
    }

    private static Empresa criarEmpresa(Long id) {
        Empresa empresa = new Empresa();
        empresa.setId(id);
        empresa.setNomeFantasia("Loja " + id);
        return empresa;
    }
}
