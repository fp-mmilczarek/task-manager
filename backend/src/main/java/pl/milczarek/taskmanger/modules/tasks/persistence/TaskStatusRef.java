package pl.milczarek.taskmanger.modules.tasks.persistence;

/**
 * Value object representing a reference to task status within TaskEntity.
 * Embedded as part of the Task aggregate.
 */
public record TaskStatusRef(
        Short id,
        String code,
        String name
) {
}

