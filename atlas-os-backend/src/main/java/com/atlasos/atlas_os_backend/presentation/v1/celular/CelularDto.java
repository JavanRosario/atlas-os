package com.atlasos.atlas_os_backend.presentation.v1.celular;

import java.time.LocalDate;

public record CelularDto(
        Long id,
        String modelo,
        String fabricante,
        LocalDate dataLancamento,
        Integer memoriaRam,
        Integer armazenamento,
        Integer tamanhoTela,
        String tecnologiaTela,
        String tecnologiaCamera,
        String conectorDeCarga,
        String tensaoDeCarga,
        String processador,
        Integer totalCamerasTraseiras,
        Integer totalMpCameraFrontal,
        Boolean temCarregamentoSemFio,
        Boolean tem5g
) {
}
