package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Persistence record representing the tasks table as aggregate root.
 * 
 * Following Spring Data JDBC principles:
 * - TaskColor and TaskStatus are shared by multiple Tasks (Many-to-One relationship)
 * - Therefore they CANNOT be part of Task aggregate
 * - Task references them by ID only
 * - Full TaskColor/TaskStatus data should be loaded via separate queries or in use cases
 * 
 * Reference: https://spring.io/blog/2018/09/24/spring-data-jdbc-references-and-aggregates
 */
@Table("tasks")
public record TaskEntity(
        @Id UUID id,
        UUID userId,
        String name,
        Short colorId,
        Short statusId,
        Instant statusChangedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public TaskEntity withId(UUID id) {
        return new TaskEntity(id, userId, name, colorId, statusId, 
                statusChangedAt, createdAt, updatedAt);
    }
    
    public TaskEntity withUpdatedAt(Instant updatedAt) {
        return new TaskEntity(id, userId, name, colorId, statusId, 
                statusChangedAt, createdAt, updatedAt);
    }
    
    public TaskEntity withColorId(Short colorId) {
        return new TaskEntity(id, userId, name, colorId, statusId, 
                statusChangedAt, createdAt, updatedAt);
    }
    
    public TaskEntity withStatusId(Short statusId, Instant statusChangedAt) {
        return new TaskEntity(id, userId, name, colorId, statusId, 
                statusChangedAt, createdAt, updatedAt);
    }
}
