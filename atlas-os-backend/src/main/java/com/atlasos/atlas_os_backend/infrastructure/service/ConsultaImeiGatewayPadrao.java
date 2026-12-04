package com.atlasos.atlas_os_backend.infrastructure.service;

import com.atlasos.atlas_os_backend.domain.service.ConsultaImeiGateway;
import com.atlasos.atlas_os_backend.domain.service.ValidadorImei;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Fallback;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Fallback
public class ConsultaImeiGatewayPadrao implements ConsultaImeiGateway {

    private final Set<String> blacklistConfigurada;

    public ConsultaImeiGatewayPadrao(
            @Value("${atlas.imei.blacklist:}") String blacklistCsv
    ) {
        this.blacklistConfigurada = blacklistCsv == null || blacklistCsv.isBlank()
                ? Set.of()
                : Arrays.stream(blacklistCsv.split(","))
                        .map(ValidadorImei::normalizar)
                        .filter(v -> v != null && !v.isBlank())
                        .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public ResultadoConsultaImei consultar(String imeiNormalizado) {
        if (!ValidadorImei.ehValidoLuhn(imeiNormalizado)) {
            return new ResultadoConsultaImei(
                    imeiNormalizado,
                    false,
                    SituacaoImei.NAO_VERIFICADO,
                    "IMEI inválido pelo algoritmo de Luhn (15 dígitos numéricos).",
                    URL_CONSULTA_ANATEL
            );
        }

        if (blacklistConfigurada.contains(imeiNormalizado)) {
            return new ResultadoConsultaImei(
                    imeiNormalizado,
                    true,
                    SituacaoImei.BLOQUEADO,
                    "ATENÇÃO: IMEI consta na lista de impedimento/bloqueio. Confirme a procedência antes de prosseguir.",
                    URL_CONSULTA_ANATEL
            );
        }

        return new ResultadoConsultaImei(
                imeiNormalizado,
                true,
                SituacaoImei.NAO_VERIFICADO,
                "IMEI válido (Luhn OK). Provedor externo de blacklist não configurado — utilize o atalho da Anatel para verificação manual.",
                URL_CONSULTA_ANATEL
        );
    }
}
