package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Persistence record representing the schedule_statuses table.
 * Lookup table for schedule status types.
 */
@Table("schedule_statuses")
public record ScheduleStatusEntity(
        @Id Short id,
        String code,
        String name
) {
}
