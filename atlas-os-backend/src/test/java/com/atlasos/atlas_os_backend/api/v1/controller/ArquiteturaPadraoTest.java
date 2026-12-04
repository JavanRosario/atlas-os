package com.atlasos.atlas_os_backend.api.v1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RestController;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Trava automatizada de arquitetura: impede que qualquer @RestController da API v1
 * fique sem interface *ControllerOpenApi em api.v1.openapi ou carregue anotações Swagger/OpenAPI.
 */
@DisplayName("Trava de Arquitetura — Package by Layer (api.v1) e OpenAPI desacoplado")
class ArquiteturaPadraoTest {

    private static final String PACOTE_BASE = "com.atlasos.atlas_os_backend";
    private static final String PACOTE_CONTROLLERS_V1 = PACOTE_BASE + ".api.v1.controller";
    private static final String PACOTE_OPENAPI_V1 = PACOTE_BASE + ".api.v1.openapi";

    private static final List<Class<? extends Annotation>> ANOTACOES_SWAGGER_PROIBIDAS = List.of(
            Tag.class,
            Operation.class,
            ApiResponse.class,
            ApiResponses.class,
            SecurityRequirement.class
    );

    @Test
    @DisplayName("todo @RestController da API v1 deve estar em api.v1.controller, implementar *ControllerOpenApi e nao ter anotacoes Swagger")
    void deveGarantirPadraoOpenApiDesacopladoEmTodosOsControllers() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

        List<String> violacoes = new ArrayList<>();

        for (var bd : scanner.findCandidateComponents(PACOTE_BASE)) {
            Class<?> clazz = Class.forName(bd.getBeanClassName());
            String local = clazz.getProtectionDomain().getCodeSource().getLocation().toString();
            if (local.contains("test-classes") || clazz.equals(HomeController.class)) {
                continue;
            }

            if (!PACOTE_CONTROLLERS_V1.equals(clazz.getPackageName())) {
                violacoes.add(clazz.getSimpleName() + " fora do pacote obrigatório " + PACOTE_CONTROLLERS_V1);
            }

            boolean implementaOpenApi = Arrays.stream(clazz.getInterfaces())
                    .anyMatch(i -> i.getPackageName().equals(PACOTE_OPENAPI_V1)
                            && i.getSimpleName().endsWith("ControllerOpenApi"));
            if (!implementaOpenApi) {
                violacoes.add(clazz.getSimpleName() + " não implementa interface *ControllerOpenApi em " + PACOTE_OPENAPI_V1);
            }

            for (Class<? extends Annotation> anotacao : ANOTACOES_SWAGGER_PROIBIDAS) {
                if (clazz.isAnnotationPresent(anotacao)) {
                    violacoes.add(clazz.getSimpleName() + " possui @" + anotacao.getSimpleName() + " direto na classe");
                }
                for (Method m : clazz.getDeclaredMethods()) {
                    if (m.isAnnotationPresent(anotacao)) {
                        violacoes.add(clazz.getSimpleName() + "." + m.getName()
                                + " possui @" + anotacao.getSimpleName() + " direto no método");
                    }
                }
            }
        }

        assertThat(violacoes)
                .as("Violações de padrão de arquitetura / OpenAPI encontradas")
                .isEmpty();
    }
}
