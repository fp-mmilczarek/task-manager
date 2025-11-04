package pl.milczarek.taskmanger.modules.schedules.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enumeration representing days of the week following ISO-8601.
 * 1 = Monday, 7 = Sunday
 */
@Getter
@RequiredArgsConstructor
public enum Weekday {
    MONDAY((short) 1, "MONDAY", "Monday"),
    TUESDAY((short) 2, "TUESDAY", "Tuesday"),
    WEDNESDAY((short) 3, "WEDNESDAY", "Wednesday"),
    THURSDAY((short) 4, "THURSDAY", "Thursday"),
    FRIDAY((short) 5, "FRIDAY", "Friday"),
    SATURDAY((short) 6, "SATURDAY", "Saturday"),
    SUNDAY((short) 7, "SUNDAY", "Sunday");
    
    private final Short id;
    private final String code;
    private final String name;
    
    public static Weekday fromId(Short id) {
        for (Weekday day : values()) {
            if (day.id.equals(id)) {
                return day;
            }
        }
        throw new IllegalArgumentException("Unknown weekday ID: " + id);
    }
    
    public static Weekday fromCode(String code) {
        for (Weekday day : values()) {
            if (day.code.equals(code)) {
                return day;
            }
        }
        throw new IllegalArgumentException("Unknown weekday code: " + code);
    }
}
