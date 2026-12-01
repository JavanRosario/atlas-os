package com.atlasos.atlas_os_backend.infrastructure;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DatabaseAndFlywayIntegrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Deve conectar ao PostgreSQL e garantir que o schema atlas_os existe")
    void deveConectarNoBancoEValidarSchema() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(2)).isTrue();
            assertThat(connection.getMetaData().getDatabaseProductName())
                    .containsIgnoringCase("PostgreSQL");
        }

        Integer schemaCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name = 'atlas_os'",
                Integer.class
        );
        assertThat(schemaCount).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve ter criado a tabela de histórico do Flyway no schema atlas_os")
    void deveValidarTabelaHistoricoFlyway() {
        Integer flywayTableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables " +
                        "WHERE table_schema = 'atlas_os' AND table_name = 'flyway_schema_history'",
                Integer.class
        );
        assertThat(flywayTableCount).isEqualTo(1);
    }
}
