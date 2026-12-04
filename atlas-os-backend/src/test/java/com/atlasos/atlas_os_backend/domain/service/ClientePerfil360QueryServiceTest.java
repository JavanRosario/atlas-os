package com.atlasos.atlas_os_backend.domain.service;

import com.atlasos.atlas_os_backend.api.v1.mapper.ClienteMapper;
import com.atlasos.atlas_os_backend.api.v1.model.ClientePerfil360Model;
import com.atlasos.atlas_os_backend.core.security.SecurityChecks;
import com.atlasos.atlas_os_backend.domain.exception.ClienteNaoEncontradoException;
import com.atlasos.atlas_os_backend.domain.model.Aparelho;
import com.atlasos.atlas_os_backend.domain.model.ChecklistEntrada;
import com.atlasos.atlas_os_backend.domain.model.Cliente;
import com.atlasos.atlas_os_backend.domain.model.Empresa;
import com.atlasos.atlas_os_backend.domain.model.OrdemServico;
import com.atlasos.atlas_os_backend.domain.model.StatusOrdemServico;
import com.atlasos.atlas_os_backend.domain.repository.AparelhoRepository;
import com.atlasos.atlas_os_backend.domain.repository.ClienteRepository;
import com.atlasos.atlas_os_backend.domain.repository.OrdemServicoRepository;
import com.atlasos.atlas_os_backend.utils.ClienteTestDataBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClientePerfil360QueryService")
class ClientePerfil360QueryServiceTest {

    private static final Set<StatusOrdemServico> STATUS_REPAROS_CONCLUIDOS =
            EnumSet.of(StatusOrdemServico.CONCLUIDA, StatusOrdemServico.ENTREGUE);

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private AparelhoRepository aparelhoRepository;

    @Mock
    private OrdemServicoRepository ordemServicoRepository;

    @Spy
    private ClienteMapper clienteMapper = Mappers.getMapper(ClienteMapper.class);

    @Mock
    private SecurityChecks securityChecks;

    @InjectMocks
    private ClientePerfil360QueryService service;

    @Test
    @DisplayName("deve retornar perfil 360 completo com indicadores, soma financeira e histórico de OS")
    void deveRetornarPerfil360Completo_QuandoClienteExistirNaEmpresa() {
        Long empresaId = 10L;
        Long clienteId = 5L;
        OffsetDateTime agora = OffsetDateTime.of(2026, 4, 15, 14, 30, 0, 0, ZoneOffset.UTC);

        Cliente cliente = ClienteTestDataBuilder.umClienteComEndereco()
                .comId(clienteId)
                .comEmpresaId(empresaId)
                .comAvaliacaoGeral(5)
                .comObservacaoAvaliacao("Cliente fiel e pontual")
                .construir();

        Aparelho aparelho = criarAparelho(100L, cliente.getEmpresa(), cliente, "Apple", "iPhone 15 Pro");
        OrdemServico osEntregue = criarOsConcluidaOuEntregue(201L, cliente, aparelho, agora, true, new BigDecimal("250.00"));
        OrdemServico osAberta = criarOsAberta(202L, cliente, aparelho, agora.plusHours(1));

        when(securityChecks.getEmpresaId()).thenReturn(empresaId);
        when(clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)).thenReturn(Optional.of(cliente));
        when(aparelhoRepository.countByClienteIdAndEmpresaId(clienteId, empresaId)).thenReturn(2L);
        when(ordemServicoRepository.countByClienteIdAndEmpresaId(clienteId, empresaId)).thenReturn(3L);
        when(ordemServicoRepository.countByClienteIdAndEmpresaIdAndStatusIn(
                clienteId, empresaId, STATUS_REPAROS_CONCLUIDOS)).thenReturn(2L);
        when(ordemServicoRepository.somarValorTotalPorClienteEmpresaEStatus(
                clienteId, empresaId, STATUS_REPAROS_CONCLUIDOS)).thenReturn(new BigDecimal("450.00"));
        when(ordemServicoRepository.findTop50ByClienteIdAndEmpresaIdOrderByCriadoEmDesc(clienteId, empresaId))
                .thenReturn(List.of(osAberta, osEntregue));

        ClientePerfil360Model perfil = service.buscarPerfil360(clienteId);

        assertThat(perfil.cliente().id()).isEqualTo(clienteId);
        assertThat(perfil.cliente().nome()).isEqualTo("Maria Silva");
        assertThat(perfil.cliente().avaliacaoGeral()).isEqualTo(5);
        assertThat(perfil.cliente().observacaoAvaliacao()).isEqualTo("Cliente fiel e pontual");
        assertThat(perfil.totalAparelhosCadastrados()).isEqualTo(2L);
        assertThat(perfil.totalOrdensServico()).isEqualTo(3L);
        assertThat(perfil.totalReparosConcluidos()).isEqualTo(2L);
        assertThat(perfil.valorTotalGasto()).isEqualByComparingTo("450.00");

        assertThat(perfil.ordensServico()).hasSize(2);
        assertThat(perfil.ordensServico().get(0).id()).isEqualTo(202L);
        assertThat(perfil.ordensServico().get(0).status()).isEqualTo(StatusOrdemServico.ABERTA);
        assertThat(perfil.ordensServico().get(0).descricaoAparelho()).isEqualTo("Apple iPhone 15 Pro");
        assertThat(perfil.ordensServico().get(1).id()).isEqualTo(201L);
        assertThat(perfil.ordensServico().get(1).status()).isEqualTo(StatusOrdemServico.ENTREGUE);
        assertThat(perfil.ordensServico().get(1).valorTotal()).isEqualByComparingTo("250.00");
        assertThat(perfil.ordensServico().get(1).concluidaEm()).isEqualTo(agora);
        assertThat(perfil.ordensServico().get(1).entregueEm()).isEqualTo(agora);

        verify(ordemServicoRepository).countByClienteIdAndEmpresaIdAndStatusIn(
                eq(clienteId), eq(empresaId), eq(STATUS_REPAROS_CONCLUIDOS));
        verify(ordemServicoRepository).somarValorTotalPorClienteEmpresaEStatus(
                eq(clienteId), eq(empresaId), eq(STATUS_REPAROS_CONCLUIDOS));
    }

    @Test
    @DisplayName("deve retornar valorTotalGasto zerado e histórico vazio quando soma retornar null")
    void deveRetornarValorTotalZeradoEHistoricoVazio_QuandoSomaForNula() {
        Long empresaId = 10L;
        Long clienteId = 7L;
        Cliente cliente = ClienteTestDataBuilder.umClientePadrao()
                .comId(clienteId)
                .comEmpresaId(empresaId)
                .construir();

        when(securityChecks.getEmpresaId()).thenReturn(empresaId);
        when(clienteRepository.findByIdAndEmpresaId(clienteId, empresaId)).thenReturn(Optional.of(cliente));
        when(aparelhoRepository.countByClienteIdAndEmpresaId(clienteId, empresaId)).thenReturn(0L);
        when(ordemServicoRepository.countByClienteIdAndEmpresaId(clienteId, empresaId)).thenReturn(0L);
        when(ordemServicoRepository.countByClienteIdAndEmpresaIdAndStatusIn(
                eq(clienteId), eq(empresaId), any())).thenReturn(0L);
        when(ordemServicoRepository.somarValorTotalPorClienteEmpresaEStatus(
                eq(clienteId), eq(empresaId), any())).thenReturn(null);
        when(ordemServicoRepository.findTop50ByClienteIdAndEmpresaIdOrderByCriadoEmDesc(clienteId, empresaId))
                .thenReturn(List.of());

        ClientePerfil360Model perfil = service.buscarPerfil360(clienteId);

        assertThat(perfil.totalAparelhosCadastrados()).isZero();
        assertThat(perfil.totalOrdensServico()).isZero();
        assertThat(perfil.totalReparosConcluidos()).isZero();
        assertThat(perfil.valorTotalGasto()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(perfil.ordensServico()).isEmpty();
    }

    @Test
    @DisplayName("deve lançar ClienteNaoEncontradoException (404) quando cliente não existir ou for de outra empresa")
    void deveLancarClienteNaoEncontradoException_QuandoClienteNaoExistirOuCrossTenant() {
        when(securityChecks.getEmpresaId()).thenReturn(20L);
        when(clienteRepository.findByIdAndEmpresaId(5L, 20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPerfil360(5L))
                .isInstanceOf(ClienteNaoEncontradoException.class);

        verifyNoInteractions(aparelhoRepository, ordemServicoRepository);
    }

    @Test
    @DisplayName("deve lançar AccessDeniedException quando usuário não possuir empresaId vinculado")
    void deveLancarAccessDeniedException_QuandoUsuarioSemEmpresaId() {
        when(securityChecks.getEmpresaId()).thenReturn(null);

        assertThatThrownBy(() -> service.buscarPerfil360(5L))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(clienteRepository, aparelhoRepository, ordemServicoRepository);
    }

    private static Aparelho criarAparelho(Long id, Empresa empresa, Cliente cliente, String marca, String modelo) {
        Aparelho aparelho = new Aparelho();
        aparelho.setId(id);
        aparelho.setEmpresa(empresa);
        aparelho.setCliente(cliente);
        aparelho.setMarca(marca);
        aparelho.setModelo(modelo);
        return aparelho;
    }

    private static OrdemServico criarOsAberta(Long id, Cliente cliente, Aparelho aparelho, OffsetDateTime criadoEm) {
        OrdemServico os = OrdemServico.abrir(
                cliente.getEmpresa(),
                cliente,
                aparelho,
                null,
                "Aparelho não carrega",
                new ChecklistEntrada(),
                null,
                "atendente@loja.com",
                criadoEm
        );
        ReflectionTestUtils.setField(os, "id", id);
        ReflectionTestUtils.setField(os, "criadoEm", criadoEm);
        return os;
    }

    private static OrdemServico criarOsConcluidaOuEntregue(
            Long id,
            Cliente cliente,
            Aparelho aparelho,
            OffsetDateTime dataBase,
            boolean entregue,
            BigDecimal valorTotal
    ) {
        OrdemServico os = criarOsAberta(id, cliente, aparelho, dataBase.minusDays(1));
        os.iniciarAnalise("tecnico@loja.com", dataBase);
        os.aguardarAprovacao("Troca de tela", valorTotal, BigDecimal.ZERO, "tecnico@loja.com", dataBase);
        os.aprovar("cliente", dataBase);
        os.iniciarReparo("tecnico@loja.com", dataBase);
        os.concluir(90, "tecnico@loja.com", dataBase);
        if (entregue) {
            os.entregar("atendente@loja.com", dataBase);
        }
        return os;
    }
}
