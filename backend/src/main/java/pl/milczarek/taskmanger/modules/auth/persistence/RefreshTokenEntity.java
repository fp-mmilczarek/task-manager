package pl.milczarek.taskmanger.modules.auth.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Persistence record representing the refresh_tokens table.
 * Stores hashed refresh tokens for JWT authentication.
 */
@Table("refresh_tokens")
public record RefreshTokenEntity(
        @Id UUID id,
        UUID userId,
        byte[] tokenHash,
        Instant createdAt,
        Instant expiresAt,
        Instant revokedAt
) {
    public RefreshTokenEntity withId(UUID id) {
        return new RefreshTokenEntity(id, userId, tokenHash, createdAt, expiresAt, revokedAt);
    }
    
    public RefreshTokenEntity withRevokedAt(Instant revokedAt) {
        return new RefreshTokenEntity(id, userId, tokenHash, createdAt, expiresAt, revokedAt);
    }
}
