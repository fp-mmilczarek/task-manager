package pl.milczarek.taskmanger.shared.testcontainers;

import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.lifecycle.Startables;
import org.testcontainers.utility.DockerImageName;

import java.util.stream.Stream;

/**
 * Base class for integration tests using Testcontainers with PostgreSQL.
 * Provides:
 * - Real PostgreSQL database via Testcontainers (shared singleton)
 * - Automatic schema migration via Liquibase
 * - Spring Data JDBC configuration
 * - Transaction rollback after each test
 *
 * Uses a static singleton container that is started once and shared across all tests.
 * This improves test performance by avoiding container restarts.
 */
@DataJdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestConfig.class)
public abstract class BaseIntegrationTest {

    protected static final PostgreSQLContainer<?> POSTGRESQL_CONTAINER;

    private static final String POSTGRESQL_VERSION = "postgres:17.2-alpine";

    static {
        POSTGRESQL_CONTAINER = new PostgreSQLContainer<>(DockerImageName.parse(POSTGRESQL_VERSION));

        try {
            Startables.deepStart(Stream.of(POSTGRESQL_CONTAINER)).join();
        } catch (Exception e) {
            throw new RuntimeException("Failed to start containers", e);
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRESQL_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRESQL_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRESQL_CONTAINER::getPassword);
        registry.add("spring.liquibase.enabled", () -> "true");
    }
}

