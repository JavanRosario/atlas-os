package com.atlasos.atlas_os_backend.infrastructure.springdoc;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON_VALUE;

/**
 * Configuração central do SpringDoc OpenAPI 3 para o Atlas OS.
 * Registra o esquema Bearer JWT, o schema padrão RFC 9457 ({@link ProblemDetail})
 * e injeta respostas globais de erro por verbo HTTP sem sobrescrever respostas
 * específicas declaradas nos contratos {@code *ControllerOpenApi}.
 */
@Configuration
@SecurityScheme(
        name = SpringDocConfig.SECURITY_SCHEME_NAME,
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Informe o token JWT emitido pela API no cabeçalho Authorization."
)
public class SpringDocConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    private static final String PROBLEM_DETAIL_SCHEMA_REF = "#/components/schemas/ProblemDetail";
    private static final String BAD_REQUEST_RESPONSE = "BadRequestResponse";
    private static final String NOT_FOUND_RESPONSE = "NotFoundResponse";
    private static final String NOT_ACCEPTABLE_RESPONSE = "NotAcceptableResponse";
    private static final String INTERNAL_SERVER_ERROR_RESPONSE = "InternalServerErrorResponse";

    private static final String BAD_REQUEST_RESPONSE_REF = "#/components/responses/" + BAD_REQUEST_RESPONSE;
    private static final String NOT_FOUND_RESPONSE_REF = "#/components/responses/" + NOT_FOUND_RESPONSE;
    private static final String NOT_ACCEPTABLE_RESPONSE_REF = "#/components/responses/" + NOT_ACCEPTABLE_RESPONSE;
    private static final String INTERNAL_SERVER_ERROR_RESPONSE_REF = "#/components/responses/" + INTERNAL_SERVER_ERROR_RESPONSE;

    @Bean
    public OpenAPI atlasOsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Atlas OS API")
                        .version("v1")
                        .description("API REST do sistema Atlas OS"))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
                        .description("""
                                API REST da plataforma **Atlas OS** para gestão de assistências técnicas, catálogo de aparelhos e ordens de serviço.

                                ### Autenticação
                                Endpoints protegidos utilizam autenticação **Bearer JWT** via cabeçalho `Authorization: Bearer <token>`.

                                ### Padrão de Erros
                                Respostas de erro seguem a especificação **RFC 9457 (`ProblemDetail`)** com mídia `application/problem+json`.
                                """)
                        .contact(new Contact()
                                .name("Equipe Atlas OS")
                                .email("contato@atlasos.com.br"))
                        .license(new License()
                                .name("Uso proprietário — Atlas OS")))
                .tags(List.of(
                        new Tag()
                                .name("Celulares")
                                .description("Consulta ao catálogo técnico de smartphones e aparelhos")
                ))
                .components(new Components()
                        .schemas(gerarSchemas())
                        .responses(gerarRespostas()));
    }

    @Bean
    public OpenApiCustomizer openApiCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem -> pathItem.readOperationsMap()
                    .forEach((httpMethod, operation) -> {
                        ApiResponses responses = operation.getResponses();
                        if (responses == null) {
                            responses = new ApiResponses();
                            operation.setResponses(responses);
                        }
                        switch (httpMethod) {
                            case GET -> {
                                responses.putIfAbsent("406", new ApiResponse().$ref(NOT_ACCEPTABLE_RESPONSE_REF));
                                responses.putIfAbsent("500", new ApiResponse().$ref(INTERNAL_SERVER_ERROR_RESPONSE_REF));
                            }
                            case POST -> {
                                responses.putIfAbsent("400", new ApiResponse().$ref(BAD_REQUEST_RESPONSE_REF));
                                responses.putIfAbsent("500", new ApiResponse().$ref(INTERNAL_SERVER_ERROR_RESPONSE_REF));
                            }
                            case PUT, PATCH, DELETE -> {
                                responses.putIfAbsent("400", new ApiResponse().$ref(BAD_REQUEST_RESPONSE_REF));
                                responses.putIfAbsent("404", new ApiResponse().$ref(NOT_FOUND_RESPONSE_REF));
                                responses.putIfAbsent("500", new ApiResponse().$ref(INTERNAL_SERVER_ERROR_RESPONSE_REF));
                            }
                            default -> responses.putIfAbsent("500", new ApiResponse().$ref(INTERNAL_SERVER_ERROR_RESPONSE_REF));
                        }
                    }));
        };
    }

    @SuppressWarnings("rawtypes")
    private Map<String, Schema> gerarSchemas() {
        return new HashMap<>(ModelConverters.getInstance().readAll(ProblemDetail.class));
    }

    private Map<String, ApiResponse> gerarRespostas() {
        Content problemContent = new Content()
                .addMediaType(APPLICATION_PROBLEM_JSON_VALUE,
                        new MediaType().schema(new Schema<>().$ref(PROBLEM_DETAIL_SCHEMA_REF)));

        Map<String, ApiResponse> responses = new HashMap<>();
        responses.put(BAD_REQUEST_RESPONSE, new ApiResponse()
                .description("Requisição inválida (parâmetros ou corpo incorretos)")
                .content(problemContent));
        responses.put(NOT_FOUND_RESPONSE, new ApiResponse()
                .description("Recurso não encontrado")
                .content(problemContent));
        responses.put(NOT_ACCEPTABLE_RESPONSE, new ApiResponse()
                .description("Recurso não possui representação que possa ser aceita pelo consumidor"));
        responses.put(INTERNAL_SERVER_ERROR_RESPONSE, new ApiResponse()
                .description("Erro interno inesperado no servidor")
                .content(problemContent));
        return responses;
    }
}
