package pl.milczarek.taskmanger.modules.schedules.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Domain model representing a work schedule as an aggregate root.
 * Contains schedule information with date range, status, and child schedule slots.
 */
@Getter
@Builder(toBuilder = true)
public class WorkSchedule {
    
    private final UUID id;
    private final UUID userId;
    private String name;
    private ScheduleStatus status;
    private LocalDate dateRangeStart;
    private LocalDate dateRangeEnd;
    private final Instant createdAt;
    private Instant updatedAt;
    
    @Singular
    private final List<ScheduleSlot> slots;
    
    public List<ScheduleSlot> getSlots() {
        return slots != null ? Collections.unmodifiableList(slots) : Collections.emptyList();
    }
    
    public void updateName(String name) {
        this.name = name;
        this.updatedAt = Instant.now();
    }
    
    public void updateDateRange(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
        this.dateRangeStart = start;
        this.dateRangeEnd = end;
        this.updatedAt = Instant.now();
    }
    
    public void changeStatus(ScheduleStatus newStatus) {
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }
    
    public void activate() {
        changeStatus(ScheduleStatus.ACTIVE);
    }
    
    public void deactivate() {
        changeStatus(ScheduleStatus.INACTIVE);
    }
    
    public void archive() {
        changeStatus(ScheduleStatus.ARCHIVED);
    }
    
    public boolean isActive() {
        return status == ScheduleStatus.ACTIVE;
    }
    
    public boolean isValidForDate(LocalDate date) {
        return !date.isBefore(dateRangeStart) && !date.isAfter(dateRangeEnd);
    }
}
