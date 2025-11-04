package pl.milczarek.taskmanger.modules.timetracking.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.milczarek.taskmanger.shared.testcontainers.BaseIntegrationTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for TimeEntryRepository.
 */
@DisplayName("TimeEntryRepository Integration Tests")
class TimeEntryRepositoryIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private TimeEntryRepository timeEntryRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private UUID userId;
    private UUID taskId;
    
    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE time_entries CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE tasks CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE users CASCADE");
        
        // Create test user
        userId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO users (id, email, password_hash, first_name, last_name, default_timezone) VALUES (?, ?, ?, ?, ?, ?)",
                userId, "test@example.com", "hash", "Test", "User", "UTC"
        );
        
        // Create test task
        taskId = UUID.randomUUID();
        Short colorId = jdbcTemplate.queryForObject("SELECT id FROM task_colors LIMIT 1", Short.class);
        Short statusId = jdbcTemplate.queryForObject("SELECT id FROM task_statuses LIMIT 1", Short.class);
        jdbcTemplate.update(
                "INSERT INTO tasks (id, user_id, name, color_id, status_id, status_changed_at) VALUES (?, ?, ?, ?, ?, ?)",
                taskId, userId, "Test Task", colorId, statusId, java.sql.Timestamp.from(Instant.now())
        );
    }
    
    @Test
    @DisplayName("Should save and find time entry by ID")
    void shouldSaveAndFindTimeEntryById() {
        // given
        // PostgreSQL stores timestamps with microsecond precision, not nanoseconds
        Instant start = Instant.now().minus(2, ChronoUnit.HOURS).truncatedTo(ChronoUnit.MICROS);
        Instant end = Instant.now().truncatedTo(ChronoUnit.MICROS);
        
        TimeEntryEntity entry = new TimeEntryEntity(
                null,
                userId,
                taskId,
                start,
                end,
                "Working on feature X",
                Instant.now(),
                Instant.now()
        );
        
        // when
        TimeEntryEntity saved = timeEntryRepository.save(entry);
        
        // then
        assertThat(saved.id()).isNotNull();
        assertThat(saved.userId()).isEqualTo(userId);
        assertThat(saved.taskId()).isEqualTo(taskId);
        assertThat(saved.note()).isEqualTo("Working on feature X");
        
        // when - find by ID
        Optional<TimeEntryEntity> found = timeEntryRepository.findById(saved.id());
        
        // then
        assertThat(found).isPresent();
        assertThat(found.get().startedAt()).isEqualTo(start);
        assertThat(found.get().endedAt()).isEqualTo(end);
    }
    
    @Test
    @DisplayName("Should find all time entries for user ordered by date")
    void shouldFindAllTimeEntriesForUser() {
        // given - create entries with different timestamps
        Instant base = Instant.parse("2024-01-01T10:00:00Z");
        
        timeEntryRepository.save(createEntry(userId, taskId, base, base.plus(1, ChronoUnit.HOURS), "Entry 1"));
        timeEntryRepository.save(createEntry(userId, taskId, base.plus(2, ChronoUnit.HOURS), base.plus(3, ChronoUnit.HOURS), "Entry 2"));
        timeEntryRepository.save(createEntry(userId, taskId, base.plus(4, ChronoUnit.HOURS), base.plus(5, ChronoUnit.HOURS), "Entry 3"));
        
        // when
        List<TimeEntryEntity> entries = (List<TimeEntryEntity>) timeEntryRepository.findAllByUserId(userId);
        
        // then - verify ordered by date DESC
        assertThat(entries).hasSize(3);
        assertThat(entries.get(0).note()).isEqualTo("Entry 3");
        assertThat(entries.get(1).note()).isEqualTo("Entry 2");
        assertThat(entries.get(2).note()).isEqualTo("Entry 1");
    }
    
    @Test
    @DisplayName("Should find all time entries for specific task")
    void shouldFindAllTimeEntriesForTask() {
        // given - create another task
        UUID anotherTaskId = UUID.randomUUID();
        Short colorId = jdbcTemplate.queryForObject("SELECT id FROM task_colors LIMIT 1", Short.class);
        Short statusId = jdbcTemplate.queryForObject("SELECT id FROM task_statuses LIMIT 1", Short.class);
        jdbcTemplate.update(
                "INSERT INTO tasks (id, user_id, name, color_id, status_id, status_changed_at) VALUES (?, ?, ?, ?, ?, ?)",
                anotherTaskId, userId, "Another Task", colorId, statusId, java.sql.Timestamp.from(Instant.now())
        );
        
        // Use a time in the middle of the day to avoid crossing day boundaries
        Instant base = Instant.parse("2024-01-01T10:00:00Z");
        
        // Create entries for both tasks (all within the same day)
        timeEntryRepository.save(createEntry(userId, taskId, base, base.plus(1, ChronoUnit.HOURS), "Task 1 - Entry 1"));
        timeEntryRepository.save(createEntry(userId, taskId, base.plus(2, ChronoUnit.HOURS), base.plus(3, ChronoUnit.HOURS), "Task 1 - Entry 2"));
        timeEntryRepository.save(createEntry(userId, anotherTaskId, base.plus(4, ChronoUnit.HOURS), base.plus(5, ChronoUnit.HOURS), "Task 2 - Entry 1"));
        
        // when
        List<TimeEntryEntity> task1Entries = (List<TimeEntryEntity>) timeEntryRepository.findAllByTaskId(taskId);
        List<TimeEntryEntity> task2Entries = (List<TimeEntryEntity>) timeEntryRepository.findAllByTaskId(anotherTaskId);
        
        // then
        assertThat(task1Entries).hasSize(2);
        assertThat(task1Entries).allMatch(e -> e.taskId().equals(taskId));
        
        assertThat(task2Entries).hasSize(1);
        assertThat(task2Entries.get(0).taskId()).isEqualTo(anotherTaskId);
    }
    
    @Test
    @DisplayName("Should find time entries in date range")
    void shouldFindTimeEntriesInDateRange() {
        // given
        Instant base = Instant.parse("2024-01-01T00:00:00Z");
        
        // January entries
        timeEntryRepository.save(createEntry(userId, taskId, 
                base.plus(5, ChronoUnit.DAYS), 
                base.plus(5, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS), 
                "Jan Entry 1"));
        timeEntryRepository.save(createEntry(userId, taskId, 
                base.plus(15, ChronoUnit.DAYS), 
                base.plus(15, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS), 
                "Jan Entry 2"));
        
        // February entry (out of range)
        timeEntryRepository.save(createEntry(userId, taskId, 
                base.plus(35, ChronoUnit.DAYS), 
                base.plus(35, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS), 
                "Feb Entry"));
        
        // when - query January only
        Instant janStart = base;
        Instant janEnd = base.plus(31, ChronoUnit.DAYS);
        
        List<TimeEntryEntity> janEntries = (List<TimeEntryEntity>) 
                timeEntryRepository.findByUserIdAndDateRange(userId, janStart, janEnd);
        
        // then
        assertThat(janEntries).hasSize(2);
        assertThat(janEntries).extracting(TimeEntryEntity::note)
                .containsExactlyInAnyOrder("Jan Entry 1", "Jan Entry 2");
    }
    
    @Test
    @DisplayName("Should update time entry")
    void shouldUpdateTimeEntry() {
        // given
        Instant start = Instant.parse("2024-01-01T10:00:00Z");
        TimeEntryEntity entry = timeEntryRepository.save(
                createEntry(userId, taskId, start, start.plus(1, ChronoUnit.HOURS), "Original note")
        );
        
        // when - update time entry
        TimeEntryEntity updated = entry.withNote("Updated note");
        timeEntryRepository.save(updated);
        
        // then - note should be updated
        Optional<TimeEntryEntity> found = timeEntryRepository.findById(entry.id());
        assertThat(found).isPresent();
        assertThat(found.get().note()).isEqualTo("Updated note");
        assertThat(found.get().startedAt()).isEqualTo(start);
    }
    
    @Test
    @DisplayName("Should delete time entry")
    void shouldDeleteTimeEntry() {
        // given
        Instant start = Instant.now();
        TimeEntryEntity entry = timeEntryRepository.save(
                createEntry(userId, taskId, start, start.plus(1, ChronoUnit.HOURS), "To delete")
        );
        
        // when
        timeEntryRepository.deleteById(entry.id());
        
        // then
        assertThat(timeEntryRepository.findById(entry.id())).isEmpty();
    }
    
    private TimeEntryEntity createEntry(UUID userId, UUID taskId, Instant start, Instant end, String note) {
        return new TimeEntryEntity(
                null,
                userId,
                taskId,
                start,
                end,
                note,
                Instant.now(),
                Instant.now()
        );
    }
}

