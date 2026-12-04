package com.atlasos.atlas_os_backend.infrastructure.springdoc;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Meta-anotação OpenAPI que expõe os parâmetros de paginação ({@code page}, {@code size} e {@code sort})
 * do Spring Data em endpoints paginados. Deve ser combinada com {@code @Parameter(hidden = true)}
 * no argumento {@code Pageable} do contrato {@code *ControllerOpenApi} para evitar parâmetros duplicados.
 */
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Parameter(
        in = ParameterIn.QUERY,
        name = "page",
        description = "Número da página (inicia em 0)",
        schema = @Schema(type = "integer", defaultValue = "0")
)
@Parameter(
        in = ParameterIn.QUERY,
        name = "size",
        description = "Quantidade de elementos por página",
        schema = @Schema(type = "integer", defaultValue = "20")
)
@Parameter(
        in = ParameterIn.QUERY,
        name = "sort",
        description = "Critério de ordenação no formato propriedade,(asc|desc)",
        array = @ArraySchema(schema = @Schema(type = "string")),
        examples = {
                @ExampleObject(name = "Modelo (A-Z)", value = "modelo,asc"),
                @ExampleObject(name = "Lançamento mais recente", value = "dataLancamento,desc")
        }
)
public @interface PageableParameter {
}
