package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.milczarek.taskmanger.shared.testcontainers.BaseIntegrationTest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for TaskRepository.
 * Tests Task aggregate following Spring Data JDBC principles:
 * - Task is aggregate root
 * - TaskColor and TaskStatus are separate aggregates (shared by multiple tasks)
 * - Task references them by ID only (Many-to-One relationships)
 */
@DisplayName("TaskRepository Integration Tests")
class TaskRepositoryIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private UUID userId;
    private Short colorId;
    private Short statusId;
    
    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE tasks CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE users CASCADE");
        
        // Create test user
        userId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO users (id, email, password_hash, first_name, last_name, default_timezone) VALUES (?, ?, ?, ?, ?, ?)",
                userId, "test@example.com", "hash", "Test", "User", "UTC"
        );
        
        // Get existing color and status IDs from DB
        colorId = jdbcTemplate.queryForObject(
                "SELECT id FROM task_colors LIMIT 1", Short.class
        );
        statusId = jdbcTemplate.queryForObject(
                "SELECT id FROM task_statuses WHERE code = 'ACTIVE'", Short.class
        );
    }
    
    @Test
    @DisplayName("Should save and find task with color and status IDs")
    void shouldSaveAndFindTaskWithIds() {
        // given
        TaskEntity task = createTask(userId, "Test Task", colorId, statusId);
        
        // when
        TaskEntity saved = taskRepository.save(task);
        
        // then - verify task was saved with IDs
        assertThat(saved.id()).isNotNull();
        assertThat(saved.name()).isEqualTo("Test Task");
        assertThat(saved.colorId()).isEqualTo(colorId);
        assertThat(saved.statusId()).isEqualTo(statusId);
        
        // when - find by ID
        Optional<TaskEntity> found = taskRepository.findById(saved.id());
        
        // then - verify IDs are loaded
        assertThat(found).isPresent();
        assertThat(found.get().colorId()).isEqualTo(colorId);
        assertThat(found.get().statusId()).isEqualTo(statusId);
    }
    
    @Test
    @DisplayName("Should find all tasks for user with single query")
    void shouldFindAllTasksForUserInSingleQuery() {
        // given
        taskRepository.save(createTask(userId, "Task 1", colorId, statusId));
        taskRepository.save(createTask(userId, "Task 2", colorId, statusId));
        taskRepository.save(createTask(userId, "Task 3", colorId, statusId));
        
        // when
        List<TaskEntity> tasks = (List<TaskEntity>) taskRepository.findAllByUserId(userId);
        
        // then
        assertThat(tasks).hasSize(3);
        assertThat(tasks).allMatch(t -> t.colorId() != null);
        assertThat(tasks).allMatch(t -> t.statusId() != null);
        assertThat(tasks).extracting(TaskEntity::name)
                .containsExactlyInAnyOrder("Task 1", "Task 2", "Task 3");
    }
    
    @Test
    @DisplayName("Should find only active tasks for user")
    void shouldFindActiveTasksForUser() {
        // given
        Short inactiveStatusId = jdbcTemplate.queryForObject(
                "SELECT id FROM task_statuses WHERE code = 'INACTIVE'", Short.class
        );
        
        taskRepository.save(createTask(userId, "Active 1", colorId, statusId));
        taskRepository.save(createTask(userId, "Active 2", colorId, statusId));
        taskRepository.save(createTask(userId, "Inactive", colorId, inactiveStatusId));
        
        // when
        List<TaskEntity> activeTasks = (List<TaskEntity>) taskRepository.findActiveByUserId(userId);
        
        // then
        assertThat(activeTasks).hasSize(2);
        assertThat(activeTasks).allMatch(t -> t.statusId().equals(statusId));
    }
    
    @Test
    @DisplayName("Should update task with new color")
    void shouldUpdateTaskColor() {
        // given
        TaskEntity task = taskRepository.save(createTask(userId, "Update Test", colorId, statusId));
        
        // Get a different color
        Short newColorId = jdbcTemplate.queryForObject(
                "SELECT id FROM task_colors WHERE id != ? LIMIT 1", Short.class, colorId
        );
        
        // when
        TaskEntity updated = task.withColorId(newColorId);
        taskRepository.save(updated);
        
        // then
        Optional<TaskEntity> found = taskRepository.findById(task.id());
        assertThat(found).isPresent();
        assertThat(found.get().colorId()).isEqualTo(newColorId);
    }
    
    private TaskEntity createTask(UUID userId, String name, Short colorId, Short statusId) {
        return new TaskEntity(
                null,
                userId,
                name,
                colorId,
                statusId,
                Instant.now(),
                Instant.now(),
                Instant.now()
        );
    }
}

