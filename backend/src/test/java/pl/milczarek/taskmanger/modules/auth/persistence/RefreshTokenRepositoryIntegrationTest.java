package pl.milczarek.taskmanger.modules.auth.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.milczarek.taskmanger.shared.testcontainers.BaseIntegrationTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for RefreshTokenRepository.
 */
@DisplayName("RefreshTokenRepository Integration Tests")
class RefreshTokenRepositoryIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private RefreshTokenRepository tokenRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    private UUID userId;
    
    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE refresh_tokens CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE users CASCADE");
        
        // Create test user
        userId = UUID.randomUUID();
        jdbcTemplate.update(
                "INSERT INTO users (id, email, password_hash, first_name, last_name, default_timezone) VALUES (?, ?, ?, ?, ?, ?)",
                userId, "test@example.com", "hash", "Test", "User", "UTC"
        );
    }
    
    @Test
    @DisplayName("Should save and find refresh token by ID")
    void shouldSaveAndFindTokenById() {
        // given
        byte[] tokenHash = "test_hash_123".getBytes();
        RefreshTokenEntity token = new RefreshTokenEntity(
                null,
                userId,
                tokenHash,
                Instant.now(),
                Instant.now().plus(7, ChronoUnit.DAYS),
                null
        );
        
        // when
        RefreshTokenEntity saved = tokenRepository.save(token);
        
        // then
        assertThat(saved.id()).isNotNull();
        Optional<RefreshTokenEntity> found = tokenRepository.findById(saved.id());
        assertThat(found).isPresent();
        assertThat(found.get().userId()).isEqualTo(userId);
        assertThat(found.get().tokenHash()).isEqualTo(tokenHash);
    }
    
    @Test
    @DisplayName("Should find token by token hash")
    void shouldFindByTokenHash() {
        // given
        byte[] tokenHash = "unique_hash_456".getBytes();
        RefreshTokenEntity token = createToken(userId, tokenHash, 7, null);
        tokenRepository.save(token);
        
        // when
        Optional<RefreshTokenEntity> found = tokenRepository.findByTokenHash(tokenHash);
        
        // then
        assertThat(found).isPresent();
        assertThat(found.get().userId()).isEqualTo(userId);
    }
    
    @Test
    @DisplayName("Should find all valid tokens for user")
    void shouldFindAllValidTokensForUser() {
        // given
        Instant now = Instant.now();
        tokenRepository.save(createToken(userId, "valid1".getBytes(), 7, null));
        tokenRepository.save(createToken(userId, "valid2".getBytes(), 7, null));
        tokenRepository.save(createToken(userId, "expired".getBytes(), -1, null));
        tokenRepository.save(createToken(userId, "revoked".getBytes(), 7, now.minus(1, ChronoUnit.HOURS)));
        
        // when
        List<RefreshTokenEntity> validTokens = (List<RefreshTokenEntity>) 
                tokenRepository.findAllValidByUserId(userId, now);
        
        // then
        assertThat(validTokens).hasSize(2);
        assertThat(validTokens)
                .allMatch(t -> t.expiresAt().isAfter(now))
                .allMatch(t -> t.revokedAt() == null);
    }
    
    @Test
    @DisplayName("Should revoke all tokens for user")
    void shouldRevokeAllTokensForUser() {
        // given
        Instant now = Instant.now();
        tokenRepository.save(createToken(userId, "token1".getBytes(), 7, null));
        tokenRepository.save(createToken(userId, "token2".getBytes(), 7, null));
        
        // when
        tokenRepository.revokeAllByUserId(userId, now);
        
        // then
        List<RefreshTokenEntity> validTokens = (List<RefreshTokenEntity>) 
                tokenRepository.findAllValidByUserId(userId, now);
        assertThat(validTokens).isEmpty();
    }
    
    @Test
    @DisplayName("Should delete expired tokens")
    void shouldDeleteExpiredTokens() {
        // given
        Instant now = Instant.now();
        tokenRepository.save(createToken(userId, "valid".getBytes(), 7, null));
        tokenRepository.save(createToken(userId, "expired1".getBytes(), -1, null));
        tokenRepository.save(createToken(userId, "expired2".getBytes(), -2, null));
        
        // when
        tokenRepository.deleteExpiredTokens(now);
        
        // then
        long count = tokenRepository.count();
        assertThat(count).isEqualTo(1);
    }
    
    private RefreshTokenEntity createToken(UUID userId, byte[] hash, int expiresInDays, Instant revokedAt) {
        return new RefreshTokenEntity(
                null,
                userId,
                hash,
                Instant.now(),
                Instant.now().plus(expiresInDays, ChronoUnit.DAYS),
                revokedAt
        );
    }
}

