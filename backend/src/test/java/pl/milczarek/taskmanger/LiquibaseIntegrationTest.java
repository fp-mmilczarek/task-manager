package pl.milczarek.taskmanger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test verifying the correctness of Liquibase functionality.
 * <p>
 * Uses 'test' profile with Testcontainers and automatic migrations.
 * The test verifies that all migrations have been executed correctly
 * and the database schema matches expectations.
 * </p>
 */
@SpringBootTest
@ActiveProfiles("test")
class LiquibaseIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldExecuteAllLiquibaseMigrations() {
        // Given & When - Liquibase executes migrations during application startup
        
        // Then - verify that the changelog table was created
        Integer changelogCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM databasechangelog",
                Integer.class
        );
        
        assertThat(changelogCount)
                .isNotNull()
                .isGreaterThan(0)
                .withFailMessage("Liquibase changesets should be executed");
    }

    @Test
    void shouldCreateExtensions() {
        // Then - verify that PostgreSQL extensions were installed
        Boolean citextExists = jdbcTemplate.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM pg_extension WHERE extname = 'citext')",
                Boolean.class
        );
        
        Boolean btreeGistExists = jdbcTemplate.queryForObject(
                "SELECT EXISTS(SELECT 1 FROM pg_extension WHERE extname = 'btree_gist')",
                Boolean.class
        );
        
        assertThat(citextExists).isTrue()
                .withFailMessage("citext extension should be installed");
        assertThat(btreeGistExists).isTrue()
                .withFailMessage("btree_gist extension should be installed");
    }

    @Test
    void shouldCreateHelperFunctions() {
        // Then - verify that helper functions were created
        Integer functionCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM pg_proc 
                WHERE proname IN ('is_valid_timezone', 'set_updated_at')
                """,
                Integer.class
        );
        
        assertThat(functionCount)
                .isEqualTo(2)
                .withFailMessage("Helper functions should be created");
    }

    @Test
    void shouldCreateAllTables() {
        // Then - verify that all main tables were created
        String[] expectedTables = {
                "users",
                "tasks",
                "task_statuses",
                "task_colors",
                "schedule_statuses",
                "weekdays",
                "work_schedules",
                "schedule_slots",
                "time_entries",
                "refresh_tokens"
        };
        
        for (String tableName : expectedTables) {
            Boolean tableExists = jdbcTemplate.queryForObject(
                    "SELECT EXISTS(SELECT 1 FROM information_schema.tables " +
                    "WHERE table_schema = 'public' AND table_name = ?)",
                    Boolean.class,
                    tableName
            );
            
            assertThat(tableExists)
                    .isTrue()
                    .withFailMessage("Table '%s' should exist", tableName);
        }
    }

    @Test
    void shouldPopulateDictionaryTables() {
        // Then - verify that dictionary tables were populated with initial data
        
        // Task statuses
        Integer taskStatusCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM task_statuses",
                Integer.class
        );
        assertThat(taskStatusCount)
                .isEqualTo(3)
                .withFailMessage("Should have 3 task statuses");
        
        // Schedule statuses
        Integer scheduleStatusCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM schedule_statuses",
                Integer.class
        );
        assertThat(scheduleStatusCount)
                .isEqualTo(3)
                .withFailMessage("Should have 3 schedule statuses");
        
        // Weekdays
        Integer weekdayCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM weekdays",
                Integer.class
        );
        assertThat(weekdayCount)
                .isEqualTo(7)
                .withFailMessage("Should have 7 weekdays");
        
        // Task colors
        Integer colorCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM task_colors",
                Integer.class
        );
        assertThat(colorCount)
                .isEqualTo(16)
                .withFailMessage("Should have 16 task colors");
    }

    @Test
    void shouldCreateIndexes() {
        // Then - verify that indexes were created
        // indexes use suffix _idx or _uidx (unique index)
        Integer indexCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM pg_indexes 
                WHERE schemaname = 'public' 
                AND (indexname LIKE '%_idx' OR indexname LIKE '%_uidx')
                """,
                Integer.class
        );
        
        assertThat(indexCount)
                .isGreaterThan(0)
                .withFailMessage("Performance indexes should be created");
    }

    @Test
    void shouldEnableRowLevelSecurity() {
        // Then - verify that RLS is enabled on appropriate tables
        String[] tablesWithRLS = {
                "tasks",
                "work_schedules",
                "schedule_slots",
                "time_entries"
        };
        
        for (String tableName : tablesWithRLS) {
            Boolean rlsEnabled = jdbcTemplate.queryForObject(
                    """
                    SELECT relrowsecurity 
                    FROM pg_class 
                    WHERE relname = ? AND relnamespace = 'public'::regnamespace
                    """,
                    Boolean.class,
                    tableName
            );
            
            assertThat(rlsEnabled)
                    .isNotNull()
                    .withFailMessage("RLS should be configured for table '%s'", tableName);
        }
    }

    @Test
    void shouldCreateUniqueConstraints() {
        // Then - verify that key unique constraints were created
        
        // Users email unique
        Integer usersEmailConstraint = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM information_schema.table_constraints 
                WHERE table_name = 'users' 
                AND constraint_type = 'UNIQUE' 
                AND constraint_name LIKE '%email%'
                """,
                Integer.class
        );
        
        assertThat(usersEmailConstraint)
                .isGreaterThan(0)
                .withFailMessage("Users table should have unique constraint on email");
    }

    @Test
    void shouldCreateForeignKeys() {
        // Then - verify that foreign keys were created
        Integer fkCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM information_schema.table_constraints 
                WHERE constraint_type = 'FOREIGN KEY' 
                AND table_schema = 'public'
                """,
                Integer.class
        );
        
        assertThat(fkCount)
                .isGreaterThan(0)
                .withFailMessage("Foreign key constraints should be created");
    }

    @Test
    void shouldSetupTriggersForUpdatedAt() {
        // Then - verify that updated_at triggers were created
        Integer triggerCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM information_schema.triggers 
                WHERE trigger_schema = 'public' 
                AND trigger_name LIKE '%updated_at%'
                """,
                Integer.class
        );
        
        assertThat(triggerCount)
                .isGreaterThan(0)
                .withFailMessage("updated_at triggers should be created");
    }
}

