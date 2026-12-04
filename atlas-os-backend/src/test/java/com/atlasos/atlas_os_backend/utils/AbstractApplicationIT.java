package com.atlasos.atlas_os_backend.utils;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainerPostgreSQLConfig.class)
public abstract class AbstractApplicationIT {
}
