package pl.milczarek.taskmanger.modules.schedules.persistence;

import java.time.LocalDate;

/**
 * Value object representing a date range for work schedules.
 * Maps to PostgreSQL daterange type in the database.
 */
public record DateRange(
        LocalDate start,
        LocalDate end
) {
    public DateRange {
        if (start != null && end != null && start.isAfter(end)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
    }
}

