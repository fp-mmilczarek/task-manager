package pl.milczarek.taskmanger.modules.schedules.domain;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.time.OffsetTime;
import java.util.UUID;

/**
 * Domain model representing a time slot in a work schedule.
 * Part of WorkSchedule aggregate - does not have its own scheduleId reference.
 * Contains start and end times for a specific weekday.
 */
@Getter
@Builder(toBuilder = true)
public class ScheduleSlot {
    
    private final UUID id;
    private final Weekday weekday;
    private OffsetTime startsAt;
    private OffsetTime endsAt;
    private final Instant createdAt;
    private Instant updatedAt;
    
    public void updateTime(OffsetTime startsAt, OffsetTime endsAt) {
        if (endsAt.isBefore(startsAt) || endsAt.equals(startsAt)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.updatedAt = Instant.now();
    }
}
