package pl.milczarek.taskmanger.modules.tasks.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration representing task status types.
 */
@Getter
@RequiredArgsConstructor
public enum TaskStatus {
    ACTIVE("ACTIVE", "Active"),
    INACTIVE("INACTIVE", "Inactive"),
    ARCHIVED("ARCHIVED", "Archived");
    
    private final String code;
    private final String name;
    
    public static TaskStatus fromCode(String code) {
        for (TaskStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown task status code: " + code);
    }
}
