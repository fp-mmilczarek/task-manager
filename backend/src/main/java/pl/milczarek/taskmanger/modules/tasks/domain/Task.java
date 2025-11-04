package pl.milczarek.taskmanger.modules.tasks.domain;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain model representing a user task.
 * Contains task information with color coding and status tracking.
 */
@Getter
@Builder(toBuilder = true)
public class Task {
    
    private final UUID id;
    private final UUID userId;
    private String name;
    private Short colorId;
    private TaskStatus status;
    private Instant statusChangedAt;
    private final Instant createdAt;
    private Instant updatedAt;
    
    public void updateName(String name) {
        this.name = name;
        this.updatedAt = Instant.now();
    }
    
    public void updateColor(Short colorId) {
        this.colorId = colorId;
        this.updatedAt = Instant.now();
    }
    
    public void changeStatus(TaskStatus newStatus) {
        if (this.status != newStatus) {
            this.status = newStatus;
            this.statusChangedAt = Instant.now();
            this.updatedAt = Instant.now();
        }
    }
    
    public void activate() {
        changeStatus(TaskStatus.ACTIVE);
    }
    
    public void deactivate() {
        changeStatus(TaskStatus.INACTIVE);
    }
    
    public void archive() {
        changeStatus(TaskStatus.ARCHIVED);
    }
    
    public boolean isActive() {
        return status == TaskStatus.ACTIVE;
    }
    
    public boolean isArchived() {
        return status == TaskStatus.ARCHIVED;
    }
}
