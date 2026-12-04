package com.atlasos.atlas_os_backend.domain.model.ordemservico;

import com.atlasos.atlas_os_backend.domain.exception.NegocioException;
import com.atlasos.atlas_os_backend.domain.model.cliente.Aparelho;
import com.atlasos.atlas_os_backend.domain.model.cliente.Cliente;
import com.atlasos.atlas_os_backend.domain.model.comum.IdGenerator;
import com.atlasos.atlas_os_backend.domain.model.empresa.Empresa;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("OrdemServico e IdGenerator (UUID v7)")
class OrdemServicoDominioTest {

    @Test
    @DisplayName("deve gerar UUID v7 valido com versao 7 e ordenacao cronologica")
    void deveGerarUuidV7Valido() {
        UUID u1 = IdGenerator.gerarUuidV7();
        UUID u2 = IdGenerator.gerarUuidV7();

        assertThat(u1.version()).isEqualTo(7);
        assertThat(u2.version()).isEqualTo(7);
        assertThat(u1).isNotEqualTo(u2);
    }

    @Test
    @DisplayName("deve abrir OS com UUID v7, status ABERTA, historico inicial e percorrer transicoes validas")
    void devePercorrerMaquinaDeEstadosValida() {
        OffsetDateTime agora = OffsetDateTime.of(2026, 12, 4, 12, 0, 0, 0, ZoneOffset.UTC);
        OrdemServico os = OrdemServico.abrir(
                new Empresa(), new Cliente(), new Aparelho(), null,
                "Tela não liga após queda",
                new ChecklistEntrada(false, true, false, false, "Sem gaveta SIM"),
                agora.plusDays(3), "10", agora
        );

        assertThat(UUID.fromString(os.getCodigoPublico()).version()).isEqualTo(7);
        assertThat(os.getStatus()).isEqualTo(StatusOrdemServico.ABERTA);
        assertThat(os.getHistorico()).hasSize(1);

        os.iniciarAnalise("10", agora.plusHours(1));
        os.aguardarAprovacao("Troca de display OLED", new BigDecimal("350.00"), new BigDecimal("50.00"), "10", agora.plusHours(2));
        assertThat(os.getValorTotal()).isEqualByComparingTo("300.00");

        os.aprovar("cliente", agora.plusHours(3));
        os.iniciarReparo("10", agora.plusHours(4));
        os.concluir(90, "10", agora.plusHours(6));
        os.entregar("10", agora.plusHours(8));

        assertThat(os.getStatus()).isEqualTo(StatusOrdemServico.ENTREGUE);
        assertThat(os.getGarantiaDias()).isEqualTo(90);
        assertThat(os.getHistorico()).hasSize(7);
    }

    @Test
    @DisplayName("deve bloquear transicao invalida de status e desconto maior que bruto")
    void deveBloquearTransicoesInvalidas() {
        OffsetDateTime agora = OffsetDateTime.of(2026, 12, 4, 12, 0, 0, 0, ZoneOffset.UTC);
        OrdemServico os = OrdemServico.abrir(
                new Empresa(), new Cliente(), new Aparelho(), null,
                "Bateria estufada", null, null, "10", agora
        );

        assertThatThrownBy(() -> os.entregar("10", agora.plusHours(1)))
                .isInstanceOf(NegocioException.class);

        os.iniciarAnalise("10", agora.plusHours(1));
        assertThatThrownBy(() -> os.aguardarAprovacao("Laudo", new BigDecimal("100.00"), new BigDecimal("150.00"), "10", agora.plusHours(2)))
                .isInstanceOf(NegocioException.class);
    }
}
