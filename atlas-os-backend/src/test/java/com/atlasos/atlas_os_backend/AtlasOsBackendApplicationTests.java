package com.atlasos.atlas_os_backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.ddl-auto=create-drop",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
		"spring.jpa.properties.hibernate.default_schema=",
		"spring.flyway.enabled=false",
		"atlas.security.jwt.secret-key=chave-exclusiva-de-testes-automatizados-atlas-os-2026-hs256"
})
class AtlasOsBackendApplicationTests {

	@Test
	void contextLoads() {
	}
}
