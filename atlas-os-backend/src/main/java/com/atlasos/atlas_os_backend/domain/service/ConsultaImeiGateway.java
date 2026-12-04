package com.atlasos.atlas_os_backend.domain.service;

public interface ConsultaImeiGateway {

    String URL_CONSULTA_ANATEL = "https://www.consultaaparelhoimpedido.com.br/";

    ResultadoConsultaImei consultar(String imeiNormalizado);

    enum SituacaoImei {
        REGULAR,
        BLOQUEADO,
        NAO_VERIFICADO
    }

    record ResultadoConsultaImei(
            String imei,
            boolean luhnValido,
            SituacaoImei situacao,
            String mensagem,
            String urlVerificacaoManual
    ) {
        public boolean bloqueado() {
            return situacao == SituacaoImei.BLOQUEADO;
        }
    }
}
