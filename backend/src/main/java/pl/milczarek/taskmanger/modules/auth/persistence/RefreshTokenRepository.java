package pl.milczarek.taskmanger.modules.auth.persistence;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JDBC repository for RefreshToken aggregate root.
 * Manages refresh tokens for JWT authentication.
 */
@Repository
public interface RefreshTokenRepository extends CrudRepository<RefreshTokenEntity, UUID> {
    
    /**
     * Find token by its hash value.
     */
    @Query("SELECT * FROM refresh_tokens WHERE token_hash = :tokenHash")
    Optional<RefreshTokenEntity> findByTokenHash(@Param("tokenHash") byte[] tokenHash);
    
    /**
     * Find all valid (not expired, not revoked) tokens for a user.
     */
    @Query("""
        SELECT * FROM refresh_tokens 
        WHERE user_id = :userId 
          AND expires_at > :now 
          AND revoked_at IS NULL
        """)
    Iterable<RefreshTokenEntity> findAllValidByUserId(
            @Param("userId") UUID userId,
            @Param("now") Instant now
    );
    
    /**
     * Revoke all tokens for a user.
     */
    @Modifying
    @Query("UPDATE refresh_tokens SET revoked_at = :now WHERE user_id = :userId AND revoked_at IS NULL")
    void revokeAllByUserId(@Param("userId") UUID userId, @Param("now") Instant now);
    
    /**
     * Delete expired tokens.
     */
    @Modifying
    @Query("DELETE FROM refresh_tokens WHERE expires_at < :now")
    void deleteExpiredTokens(@Param("now") Instant now);
}

