package pl.milczarek.taskmanger.modules.schedules.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration representing schedule status types.
 */
@Getter
@RequiredArgsConstructor
public enum ScheduleStatus {
    ACTIVE("ACTIVE", "Active"),
    INACTIVE("INACTIVE", "Inactive"),
    ARCHIVED("ARCHIVED", "Archived");
    
    private final String code;
    private final String name;
    
    public static ScheduleStatus fromCode(String code) {
        for (ScheduleStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown schedule status code: " + code);
    }
}
