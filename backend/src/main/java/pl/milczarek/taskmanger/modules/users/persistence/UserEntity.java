package pl.milczarek.taskmanger.modules.users.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Persistence record representing the users table.
 * Stores user accounts with authentication credentials and preferences.
 */
@Table("users")
public record UserEntity(
        @Id UUID id,
        String email,
        String passwordHash,
        String firstName,
        String lastName,
        String defaultTimezone,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt
) {
    public UserEntity withId(UUID id) {
        return new UserEntity(id, email, passwordHash, firstName, lastName, 
                defaultTimezone, isActive, createdAt, updatedAt);
    }
    
    public UserEntity withUpdatedAt(Instant updatedAt) {
        return new UserEntity(id, email, passwordHash, firstName, lastName, 
                defaultTimezone, isActive, createdAt, updatedAt);
    }
}
