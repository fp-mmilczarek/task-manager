package pl.milczarek.taskmanger.modules.users.persistence;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JDBC repository for User aggregate root.
 * Provides CRUD operations and custom queries for user entities.
 */
@Repository
public interface UserRepository extends CrudRepository<UserEntity, UUID> {
    
    /**
     * Find user by email address (case-insensitive due to citext type).
     */
    @Query("SELECT * FROM users WHERE email = :email")
    Optional<UserEntity> findByEmail(@Param("email") String email);
    
    /**
     * Check if user exists by email.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    boolean existsByEmail(@Param("email") String email);
    
    /**
     * Find all active users.
     */
    @Query("SELECT * FROM users WHERE is_active = true")
    Iterable<UserEntity> findAllActive();
}

