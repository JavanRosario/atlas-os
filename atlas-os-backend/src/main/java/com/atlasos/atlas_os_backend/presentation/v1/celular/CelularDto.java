package com.atlasos.atlas_os_backend.presentation.v1.celular;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "Celular", description = "Especificações técnicas detalhadas de um celular do catálogo")
public record CelularDto(
        @Schema(description = "Identificador único do celular", example = "1")
        Long id,

        @Schema(description = "Nome comercial do modelo", example = "iPhone 15 Pro")
        String modelo,

        @Schema(description = "Fabricante do aparelho", example = "Apple")
        String fabricante,

        @Schema(description = "Data de lançamento no formato ISO-8601", example = "2023-09-22")
        LocalDate dataLancamento,

        @Schema(description = "Capacidade de memória RAM em GB", example = "8")
        Integer memoriaRam,

        @Schema(description = "Capacidade de armazenamento interno em GB", example = "256")
        Integer armazenamento,

        @Schema(description = "Tamanho da tela em décimos de polegada (ex.: 61 equivale a 6,1\")", example = "61")
        Integer tamanhoTela,

        @Schema(description = "Tecnologia do painel de tela", example = "Super Retina XDR OLED")
        String tecnologiaTela,

        @Schema(description = "Configuração do conjunto de câmeras", example = "Tripla 48MP + 12MP + 12MP")
        String tecnologiaCamera,

        @Schema(description = "Tipo do conector físico de carregamento", example = "USB-C")
        String conectorDeCarga,

        @Schema(description = "Potência ou tensão de carregamento suportada", example = "20W")
        String tensaoDeCarga,

        @Schema(description = "Modelo do processador (SoC)", example = "Apple A17 Pro")
        String processador,

        @Schema(description = "Quantidade de câmeras traseiras", example = "3")
        Integer totalCamerasTraseiras,

        @Schema(description = "Resolução da câmera frontal em megapixels (MP)", example = "12")
        Integer totalMpCameraFrontal,

        @Schema(description = "Indica suporte a carregamento sem fio", example = "true")
        Boolean temCarregamentoSemFio,

        @Schema(description = "Indica suporte a redes 5G", example = "true")
        Boolean tem5g
) {
}
