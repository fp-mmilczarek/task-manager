package pl.milczarek.taskmanger.modules.timetracking.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Persistence record representing the time_entries table.
 * Stores time tracking entries for user tasks.
 */
@Table("time_entries")
public record TimeEntryEntity(
        @Id UUID id,
        UUID userId,
        UUID taskId,
        Instant startedAt,
        Instant endedAt,
        String note,
        Instant createdAt,
        Instant updatedAt
) {
    public TimeEntryEntity withId(UUID id) {
        return new TimeEntryEntity(id, userId, taskId, startedAt, endedAt, 
                note, createdAt, updatedAt);
    }
    
    public TimeEntryEntity withUpdatedAt(Instant updatedAt) {
        return new TimeEntryEntity(id, userId, taskId, startedAt, endedAt, 
                note, createdAt, updatedAt);
    }
    
    public TimeEntryEntity withNote(String note) {
        return new TimeEntryEntity(id, userId, taskId, startedAt, endedAt, 
                note, createdAt, updatedAt);
    }
}
