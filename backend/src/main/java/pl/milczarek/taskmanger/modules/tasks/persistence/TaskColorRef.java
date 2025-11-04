package pl.milczarek.taskmanger.modules.tasks.persistence;

/**
 * Value object representing a reference to task color within TaskEntity.
 * Embedded as part of the Task aggregate.
 */
public record TaskColorRef(
        Short id,
        String code,
        String hexValue,
        String name
) {
}

