package com.atlasos.atlas_os_backend.api.dto.filter;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "CelularFiltro", description = "Critérios opcionais para filtragem de celulares")
public record CelularFiltro(
        @Schema(
                description = "Trecho do nome do fabricante para busca parcial sem distinção entre maiúsculas e minúsculas",
                example = "Samsung"
        )
        String fabricante
) {
}
