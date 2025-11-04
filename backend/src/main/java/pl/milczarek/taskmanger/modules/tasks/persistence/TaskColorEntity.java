package pl.milczarek.taskmanger.modules.tasks.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Persistence record representing the task_colors table.
 * Lookup table for task color palette.
 */
@Table("task_colors")
public record TaskColorEntity(
        @Id Short id,
        String code,
        String hexValue,
        String name
) {
}
