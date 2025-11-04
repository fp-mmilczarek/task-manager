package pl.milczarek.taskmanger.modules.users.domain;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain model representing a user account.
 * Contains core user information and preferences.
 */
@Getter
@Builder(toBuilder = true)
public class User {
    
    private final UUID id;
    private final String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private String defaultTimezone;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public void updateProfile(String firstName, String lastName, String defaultTimezone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.defaultTimezone = defaultTimezone;
        this.updatedAt = Instant.now();
    }
    
    public void changePassword(String newPasswordHash) {
        this.passwordHash = newPasswordHash;
        this.updatedAt = Instant.now();
    }
    
    public void deactivate() {
        this.active = false;
        this.updatedAt = Instant.now();
    }
    
    public void activate() {
        this.active = true;
        this.updatedAt = Instant.now();
    }
}
