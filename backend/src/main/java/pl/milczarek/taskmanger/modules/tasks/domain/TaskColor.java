package pl.milczarek.taskmanger.modules.tasks.domain;

/**
 * Value object representing a task color.
 * Immutable data structure containing color information.
 */
public record TaskColor(
        Short id,
        String code,
        String hexValue,
        String name
) {
}
