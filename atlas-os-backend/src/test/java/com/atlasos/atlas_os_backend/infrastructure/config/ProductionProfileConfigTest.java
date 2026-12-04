package com.atlasos.atlas_os_backend.infrastructure.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("production")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:prod_profile_db;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "SPRING_DATASOURCE_URL=jdbc:h2:mem:prod_profile_db;DB_CLOSE_DELAY=-1",
        "SPRING_DATASOURCE_USERNAME=sa",
        "SPRING_DATASOURCE_PASSWORD=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.default_schema=",
        "spring.flyway.enabled=false",
        "atlas.security.jwt.secret-key=chave-exclusiva-de-testes-profile-producao-atlas-os-2026"
})
@DisplayName("Profiles YAML — Validacao do grupo production")
class ProductionProfileConfigTest {

    @Autowired
    private Environment environment;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("deve ativar base + production-env com show-sql=false, open-in-view=false, clean-disabled=true e sem db/testdata")
    void deveCarregarConfiguracoesSegurasEmProducao() {
        assertThat(environment.getActiveProfiles()).contains("production", "base", "production-env");
        assertThat(environment.getProperty("spring.jpa.open-in-view", Boolean.class)).isFalse();
        assertThat(environment.getProperty("spring.jpa.show-sql", Boolean.class)).isFalse();
        assertThat(environment.getProperty("spring.flyway.clean-disabled", Boolean.class)).isTrue();
        assertThat(environment.getProperty("spring.flyway.locations")).isEqualTo("classpath:db/migration");
        assertThat(environment.getProperty("spring.flyway.locations")).doesNotContain("testdata");
        assertThat(environment.getProperty("springdoc.swagger-ui.enabled", Boolean.class)).isFalse();
        assertThat(environment.getProperty("springdoc.api-docs.enabled", Boolean.class)).isFalse();
        assertThat(applicationContext.getBeansOfType(DevDataSeeder.class)).isEmpty();
        assertThat(applicationContext.getBeansOfType(DevLoginConsoleListener.class)).isEmpty();
    }
}
