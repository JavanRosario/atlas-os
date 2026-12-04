package com.atlasos.atlas_os_backend.domain.filter;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(name = "CelularFiltro", description = "Critérios opcionais para filtragem de celulares")
public record CelularFiltro(
        @Schema(
                description = "Trecho do nome do fabricante para busca parcial sem distinção entre maiúsculas e minúsculas",
                example = "Samsung"
        )
        String fabricante,

        @Schema(
                description = "Ano mínimo de lançamento do aparelho (inclusive, entre 1990 e 2100)",
                example = "2024"
        )
        @Min(value = 1990, message = "Ano mínimo de lançamento deve ser maior ou igual a 1990.")
        @Max(value = 2100, message = "Ano mínimo de lançamento deve ser menor ou igual a 2100.")
        Integer anoLancamentoMinimo,

        @Schema(
                description = "Quando verdadeiro, filtra apenas lançamentos recentes (últimos 24 meses)",
                example = "true"
        )
        Boolean lancamentosRecentes
) {
    public CelularFiltro(String fabricante) {
        this(fabricante, null, null);
    }
}
