package pl.milczarek.taskmanger.shared.testcontainers;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import pl.milczarek.taskmanger.shared.config.JdbcConvertersConfig;

/**
 * Test configuration that enables component scanning for mappers and repositories.
 * Also imports JDBC converters configuration for PostgreSQL-specific types.
 */
@TestConfiguration
@ComponentScan(basePackages = {
        "pl.milczarek.taskmanger.modules.*.persistence"
})
@Import(JdbcConvertersConfig.class)
public class TestConfig {
}

