package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Persistence record representing the task_statuses table.
 * Lookup table for task status types.
 */
@Table("task_statuses")
public record TaskStatusEntity(
        @Id Short id,
        String code,
        String name
) {
}
