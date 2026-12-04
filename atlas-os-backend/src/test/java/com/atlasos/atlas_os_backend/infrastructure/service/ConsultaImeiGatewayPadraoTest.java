package com.atlasos.atlas_os_backend.infrastructure.service;

import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway;
import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway.ResultadoConsultaImei;
import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway.SituacaoImei;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ConsultaImeiGatewayPadrao — Validação Luhn e Blacklist Configurada")
class ConsultaImeiGatewayPadraoTest {

    private static final String IMEI_VALIDO = "356938035643809";
    private static final String IMEI_INVALIDO = "356938035643800";

    @Test
    @DisplayName("deve retornar luhnValido=false e situacao NAO_VERIFICADO para IMEI inválido")
    void deveRetornarLuhnInvalidoQuandoImeiInvalido() {
        ConsultaImeiGatewayPadrao gateway = new ConsultaImeiGatewayPadrao("");

        ResultadoConsultaImei resultado = gateway.consultar(IMEI_INVALIDO);

        assertThat(resultado.imei()).isEqualTo(IMEI_INVALIDO);
        assertThat(resultado.luhnValido()).isFalse();
        assertThat(resultado.situacao()).isEqualTo(SituacaoImei.NAO_VERIFICADO);
        assertThat(resultado.bloqueado()).isFalse();
        assertThat(resultado.urlVerificacaoManual()).isEqualTo(ConsultaImeiGateway.URL_CONSULTA_ANATEL);
    }

    @Test
    @DisplayName("deve retornar situacao BLOQUEADO e bloqueado=true quando IMEI estiver na blacklist configurada")
    void deveRetornarBloqueadoQuandoImeiEstiverNaBlacklist() {
        ConsultaImeiGatewayPadrao gateway = new ConsultaImeiGatewayPadrao("356938-03-564380-9, 490154203237518");

        ResultadoConsultaImei resultado = gateway.consultar(IMEI_VALIDO);

        assertThat(resultado.imei()).isEqualTo(IMEI_VALIDO);
        assertThat(resultado.luhnValido()).isTrue();
        assertThat(resultado.situacao()).isEqualTo(SituacaoImei.BLOQUEADO);
        assertThat(resultado.bloqueado()).isTrue();
        assertThat(resultado.mensagem()).contains("impedimento/bloqueio");
        assertThat(resultado.urlVerificacaoManual()).isEqualTo(ConsultaImeiGateway.URL_CONSULTA_ANATEL);
    }

    @Test
    @DisplayName("deve retornar situacao NAO_VERIFICADO com URL da Anatel quando IMEI válido estiver fora da blacklist")
    void deveRetornarNaoVerificadoComUrlAnatelQuandoImeiValidoForaDaBlacklist() {
        ConsultaImeiGatewayPadrao gateway = new ConsultaImeiGatewayPadrao("490154203237518");

        ResultadoConsultaImei resultado = gateway.consultar(IMEI_VALIDO);

        assertThat(resultado.imei()).isEqualTo(IMEI_VALIDO);
        assertThat(resultado.luhnValido()).isTrue();
        assertThat(resultado.situacao()).isEqualTo(SituacaoImei.NAO_VERIFICADO);
        assertThat(resultado.bloqueado()).isFalse();
        assertThat(resultado.urlVerificacaoManual()).isEqualTo(ConsultaImeiGateway.URL_CONSULTA_ANATEL);
    }
}
