package pl.milczarek.taskmanger.modules.schedules.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Persistence record representing the weekdays table.
 * Lookup table for days of the week (ISO-8601: 1=Monday, 7=Sunday).
 */
@Table("weekdays")
public record WeekdayEntity(
        @Id Short id,
        String code,
        String name
) {
}
