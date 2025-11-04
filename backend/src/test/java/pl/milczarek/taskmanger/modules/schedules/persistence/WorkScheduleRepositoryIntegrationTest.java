package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.milczarek.taskmanger.shared.testcontainers.BaseIntegrationTest;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for WorkScheduleRepository.
 * Tests DDD aggregate root with child entities (ScheduleSlot).
 * Verifies that Spring Data JDBC correctly manages the aggregate lifecycle.
 */
@DisplayName("WorkScheduleRepository Integration Tests")
class WorkScheduleRepositoryIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private WorkScheduleRepository scheduleRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private UUID userId;
    private Short activeStatusId;
    
    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE schedule_slots CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE work_schedules CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE users CASCADE");
        
        // Create test user
        userId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO users (id, email, password_hash, first_name, last_name, default_timezone) VALUES (?, ?, ?, ?, ?, ?)",
                userId, "test@example.com", "hash", "Test", "User", "UTC"
        );
        
        // Get active status ID
        activeStatusId = jdbcTemplate.queryForObject(
                "SELECT id FROM schedule_statuses WHERE code = 'ACTIVE'", Short.class
        );
    }
    
    @Test
    @DisplayName("Should save schedule with slots as aggregate in single transaction")
    void shouldSaveScheduleWithSlots() {
        // given
        ScheduleSlotEntity mondaySlot = createSlot((short) 1, "09:00", "17:00");
        ScheduleSlotEntity fridaySlot = createSlot((short) 5, "09:00", "15:00");
        
        WorkScheduleEntity schedule = new WorkScheduleEntity(
                null,
                userId,
                "Regular Work Schedule",
                activeStatusId,
                new DateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)),
                Instant.now(),
                Instant.now(),
                Set.of(mondaySlot, fridaySlot)
        );
        
        // when
        WorkScheduleEntity saved = scheduleRepository.save(schedule);
        
        // then - verify schedule was saved
        assertThat(saved.id()).isNotNull();
        assertThat(saved.name()).isEqualTo("Regular Work Schedule");
        assertThat(saved.slots()).hasSize(2);
        
        // Verify slots have IDs assigned
        assertThat(saved.slots())
                .allMatch(slot -> slot.id() != null);
    }
    
    @Test
    @DisplayName("Should load schedule with all slots in single query")
    void shouldLoadScheduleWithSlots() {
        // given
        ScheduleSlotEntity mondaySlot = createSlot((short) 1, "08:00", "16:00");
        ScheduleSlotEntity tuesdaySlot = createSlot((short) 2, "08:00", "16:00");
        ScheduleSlotEntity wednesdaySlot = createSlot((short) 3, "08:00", "16:00");
        
        WorkScheduleEntity schedule = new WorkScheduleEntity(
                null,
                userId,
                "Test Schedule",
                activeStatusId,
                new DateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30)),
                Instant.now(),
                Instant.now(),
                Set.of(mondaySlot, tuesdaySlot, wednesdaySlot)
        );
        
        WorkScheduleEntity saved = scheduleRepository.save(schedule);
        
        // when - load schedule
        Optional<WorkScheduleEntity> loaded = scheduleRepository.findById(saved.id());
        
        // then - verify all slots are loaded
        assertThat(loaded).isPresent();
        assertThat(loaded.get().slots()).hasSize(3);
        assertThat(loaded.get().slots())
                .extracting(ScheduleSlotEntity::weekdayId)
                .containsExactlyInAnyOrder((short) 1, (short) 2, (short) 3);
    }
    
    @Test
    @DisplayName("Should update schedule and cascade changes to slots")
    void shouldUpdateScheduleAndCascadeToSlots() {
        // given - create schedule with 2 slots
        ScheduleSlotEntity slot1 = createSlot((short) 1, "09:00", "17:00");
        ScheduleSlotEntity slot2 = createSlot((short) 2, "09:00", "17:00");
        
        WorkScheduleEntity schedule = scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Original", activeStatusId,
                new DateRange(LocalDate.of(2028, 1, 1), LocalDate.of(2028, 12, 31)),
                Instant.now(), Instant.now(),
                Set.of(slot1, slot2)
        ));
        
        // when - update with 3 different slots (Spring Data JDBC deletes old and creates new)
        ScheduleSlotEntity newSlot1 = createSlot((short) 3, "10:00", "18:00");
        ScheduleSlotEntity newSlot2 = createSlot((short) 4, "10:00", "18:00");
        ScheduleSlotEntity newSlot3 = createSlot((short) 5, "10:00", "18:00");
        
        WorkScheduleEntity updated = schedule.withSlots(Set.of(newSlot1, newSlot2, newSlot3));
        scheduleRepository.save(updated);
        
        // then - verify slots were replaced
        Optional<WorkScheduleEntity> loaded = scheduleRepository.findById(schedule.id());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().slots()).hasSize(3);
        assertThat(loaded.get().slots())
                .extracting(ScheduleSlotEntity::weekdayId)
                .containsExactlyInAnyOrder((short) 3, (short) 4, (short) 5);
        
        // Verify old slots were deleted
        Long oldSlotsCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM schedule_slots WHERE weekday_id IN (1, 2)", Long.class
        );
        assertThat(oldSlotsCount).isZero();
    }
    
    @Test
    @DisplayName("Should delete schedule and cascade delete all slots")
    void shouldDeleteScheduleAndCascadeDeleteSlots() {
        // given
        ScheduleSlotEntity slot1 = createSlot((short) 1, "09:00", "17:00");
        ScheduleSlotEntity slot2 = createSlot((short) 2, "09:00", "17:00");
        
        WorkScheduleEntity schedule = scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "To Delete", activeStatusId,
                new DateRange(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31)),
                Instant.now(), Instant.now(),
                Set.of(slot1, slot2)
        ));
        
        UUID scheduleId = schedule.id();
        
        // when - delete schedule
        scheduleRepository.deleteById(scheduleId);
        
        // then - verify schedule and slots are deleted
        assertThat(scheduleRepository.findById(scheduleId)).isEmpty();
        
        Long slotsCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM schedule_slots WHERE schedule_id = ?", 
                Long.class, scheduleId
        );
        assertThat(slotsCount).isZero();
    }
    
    @Test
    @DisplayName("Should find all schedules for user with slots")
    void shouldFindAllSchedulesForUserWithSlots() {
        // given - create schedules with non-overlapping date ranges
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Schedule 1", activeStatusId,
                new DateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 4, 30)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 1, "09:00", "17:00"), createSlot((short) 2, "09:00", "17:00"))
        ));
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Schedule 2", activeStatusId,
                new DateRange(LocalDate.of(2024, 5, 1), LocalDate.of(2024, 8, 31)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 3, "10:00", "18:00"), createSlot((short) 4, "10:00", "18:00"), createSlot((short) 5, "10:00", "18:00"))
        ));
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Schedule 3", activeStatusId,
                new DateRange(LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 31)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 1, "08:00", "16:00"))
        ));
        
        // when
        List<WorkScheduleEntity> schedules = (List<WorkScheduleEntity>) 
                scheduleRepository.findAllByUserId(userId);
        
        // then
        assertThat(schedules).hasSize(3);
        assertThat(schedules).allMatch(s -> s.slots() != null);
        assertThat(schedules.get(0).slots()).isNotEmpty();
    }
    
    @Test
    @DisplayName("Should find active schedules only")
    void shouldFindActiveSchedules() {
        // given
        Short inactiveStatusId = jdbcTemplate.queryForObject(
                "SELECT id FROM schedule_statuses WHERE code = 'INACTIVE'", Short.class
        );
        
        // Create schedules with non-overlapping date ranges (active schedules can't overlap)
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Active 1", activeStatusId,
                new DateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 6, 30)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 1, "09:00", "17:00"))
        ));
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Active 2", activeStatusId,
                new DateRange(LocalDate.of(2024, 7, 1), LocalDate.of(2024, 12, 31)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 2, "10:00", "18:00"))
        ));
        scheduleRepository.save(createScheduleWithStatus("Inactive", inactiveStatusId, 1));
        
        // when
        List<WorkScheduleEntity> active = (List<WorkScheduleEntity>) 
                scheduleRepository.findActiveByUserId(userId);
        
        // then
        assertThat(active).hasSize(2);
        assertThat(active).allMatch(s -> s.statusId().equals(activeStatusId));
    }
    
    @Test
    @DisplayName("Should find schedule valid for specific date")
    void shouldFindScheduleValidForDate() {
        // given
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Q1 Schedule", activeStatusId,
                new DateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 3, 31)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 1, "09:00", "17:00"))
        ));
        
        scheduleRepository.save(new WorkScheduleEntity(
                null, userId, "Q2 Schedule", activeStatusId,
                new DateRange(LocalDate.of(2024, 4, 1), LocalDate.of(2024, 6, 30)),
                Instant.now(), Instant.now(),
                Set.of(createSlot((short) 1, "10:00", "18:00"))
        ));
        
        // when
        Optional<WorkScheduleEntity> marchSchedule = scheduleRepository.findValidForDate(
                userId, LocalDate.of(2024, 3, 15)
        );
        Optional<WorkScheduleEntity> maySchedule = scheduleRepository.findValidForDate(
                userId, LocalDate.of(2024, 5, 15)
        );
        
        // then
        assertThat(marchSchedule).isPresent();
        assertThat(marchSchedule.get().name()).isEqualTo("Q1 Schedule");
        
        assertThat(maySchedule).isPresent();
        assertThat(maySchedule.get().name()).isEqualTo("Q2 Schedule");
    }
    
    private ScheduleSlotEntity createSlot(Short weekdayId, String startTime, String endTime) {
        return new ScheduleSlotEntity(
                null,
                weekdayId,
                OffsetTime.parse(startTime + ":00+00:00"),
                OffsetTime.parse(endTime + ":00+00:00"),
                Instant.now(),
                Instant.now()
        );
    }
    
    private WorkScheduleEntity createSchedule(String name, int slotsCount) {
        return createScheduleWithStatus(name, activeStatusId, slotsCount);
    }
    
    private WorkScheduleEntity createScheduleWithStatus(String name, Short statusId, int slotsCount) {
        Set<ScheduleSlotEntity> slots = Set.of();
        if (slotsCount > 0) {
            ScheduleSlotEntity[] slotArray = new ScheduleSlotEntity[slotsCount];
            for (int i = 0; i < slotsCount; i++) {
                slotArray[i] = createSlot((short) (i + 1), "09:00", "17:00");
            }
            slots = Set.of(slotArray);
        }
        
        return new WorkScheduleEntity(
                null, userId, name, statusId,
                new DateRange(LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31)),
                Instant.now(), Instant.now(),
                slots
        );
    }
}

