package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Persistence record representing the work_schedules table as an aggregate root.
 * According to DDD principles, contains its child entities (schedule slots) as part of the aggregate.
 * Spring Data JDBC will manage the lifecycle of slots together with the schedule.
 */
@Table("work_schedules")
public record WorkScheduleEntity(
        @Id UUID id,
        UUID userId,
        String name,
        Short statusId,
        @Column("date_range") DateRange dateRange,
        Instant createdAt,
        Instant updatedAt,
        
        @MappedCollection(idColumn = "schedule_id")
        Set<ScheduleSlotEntity> slots
) {
    public WorkScheduleEntity withId(UUID id) {
        return new WorkScheduleEntity(id, userId, name, statusId, 
                dateRange, createdAt, updatedAt, slots);
    }
    
    public WorkScheduleEntity withUpdatedAt(Instant updatedAt) {
        return new WorkScheduleEntity(id, userId, name, statusId, 
                dateRange, createdAt, updatedAt, slots);
    }
    
    public WorkScheduleEntity withSlots(Set<ScheduleSlotEntity> slots) {
        return new WorkScheduleEntity(id, userId, name, statusId, 
                dateRange, createdAt, updatedAt, slots);
    }
}
