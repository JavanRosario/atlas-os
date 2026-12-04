package com.atlasos.atlas_os_backend.api.v1.model;

import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway.ResultadoConsultaImei;
import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway.SituacaoImei;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "ValidacaoImeiModel", description = "Resultado da validação Luhn e consulta de impedimento de IMEI")
public record ValidacaoImeiModel(
        String imei,
        boolean luhnValido,
        SituacaoImei situacao,
        boolean bloqueado,
        String mensagem,
        String urlVerificacaoManual
) {
    public static ValidacaoImeiModel de(ResultadoConsultaImei resultado) {
        return new ValidacaoImeiModel(
                resultado.imei(),
                resultado.luhnValido(),
                resultado.situacao(),
                resultado.bloqueado(),
                resultado.mensagem(),
                resultado.urlVerificacaoManual()
        );
    }
}
