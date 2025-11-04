package pl.milczarek.taskmanger.modules.auth.domain;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain model representing a refresh token for JWT authentication.
 * Tokens are stored as hashed values for security.
 */
@Getter
@Builder(toBuilder = true)
public class RefreshToken {
    
    private final UUID id;
    private final UUID userId;
    private final byte[] tokenHash;
    private final Instant createdAt;
    private final Instant expiresAt;
    private Instant revokedAt;
    
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
    
    public boolean isRevoked() {
        return revokedAt != null;
    }
    
    public boolean isValid() {
        return !isExpired() && !isRevoked();
    }
    
    public void revoke() {
        if (this.revokedAt == null) {
            this.revokedAt = Instant.now();
        }
    }
}
