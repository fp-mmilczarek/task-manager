package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.time.OffsetTime;
import java.util.UUID;

/**
 * Persistence record representing a schedule slot within a work schedule.
 * Part of WorkSchedule aggregate - not an aggregate root itself.
 */
@Table("schedule_slots")
public record ScheduleSlotEntity(
        @Id UUID id,
        Short weekdayId,
        OffsetTime startsAt,
        OffsetTime endsAt,
        Instant createdAt,
        Instant updatedAt
) {
    public ScheduleSlotEntity withId(UUID id) {
        return new ScheduleSlotEntity(id, weekdayId, startsAt, endsAt, createdAt, updatedAt);
    }
}
