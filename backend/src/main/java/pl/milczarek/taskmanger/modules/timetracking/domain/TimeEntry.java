package pl.milczarek.taskmanger.modules.timetracking.domain;

import lombok.Builder;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Domain model representing a time tracking entry.
 * Records time spent working on a task.
 */
@Getter
@Builder(toBuilder = true)
public class TimeEntry {
    
    private final UUID id;
    private final UUID userId;
    private final UUID taskId;
    private Instant startedAt;
    private Instant endedAt;
    private String note;
    private final Instant createdAt;
    private Instant updatedAt;
    
    public Duration getDuration() {
        return Duration.between(startedAt, endedAt);
    }
    
    public long getDurationInMinutes() {
        return getDuration().toMinutes();
    }
    
    public long getDurationInHours() {
        return getDuration().toHours();
    }
    
    public void updateTime(Instant startedAt, Instant endedAt) {
        if (endedAt.isBefore(startedAt) || endedAt.equals(startedAt)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.updatedAt = Instant.now();
    }
    
    public void updateNote(String note) {
        this.note = note;
        this.updatedAt = Instant.now();
    }
}
