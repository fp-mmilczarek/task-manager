package pl.milczarek.taskmanger.modules.users.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import pl.milczarek.taskmanger.shared.testcontainers.BaseIntegrationTest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for UserRepository.
 * Tests CRUD operations and custom queries with real PostgreSQL database.
 */
@DisplayName("UserRepository Integration Tests")
class UserRepositoryIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE users CASCADE");
    }
    
    @Test
    @DisplayName("Should save and find user by ID with single query")
    void shouldSaveAndFindUserById() {
        // given
        UserEntity user = new UserEntity(
                null,
                "john.doe@example.com",
                "hashed_password_123",
                "John",
                "Doe",
                "Europe/Warsaw",
                true,
                Instant.now(),
                Instant.now()
        );
        
        // when
        UserEntity saved = userRepository.save(user);
        
        // then - verify save
        assertThat(saved.id()).isNotNull();
        assertThat(saved.email()).isEqualTo("john.doe@example.com");
        assertThat(saved.firstName()).isEqualTo("John");
        assertThat(saved.lastName()).isEqualTo("Doe");
        
        // when - find by ID
        Optional<UserEntity> found = userRepository.findById(saved.id());
        
        // then - verify find
        assertThat(found).isPresent();
        assertThat(found.get().email()).isEqualTo("john.doe@example.com");
        assertThat(found.get().firstName()).isEqualTo("John");
    }
    
    @Test
    @DisplayName("Should find user by email")
    void shouldFindUserByEmail() {
        // given
        UserEntity user = new UserEntity(
                null,
                "test.user@example.com",
                "password",
                "Test",
                "User",
                "UTC",
                true,
                Instant.now(),
                Instant.now()
        );
        UserEntity saved = userRepository.save(user);
        
        // when
        Optional<UserEntity> found = userRepository.findByEmail("test.user@example.com");
        
        // then
        assertThat(found).isPresent();
        assertThat(found.get().firstName()).isEqualTo("Test");
        assertThat(found.get().email()).isEqualTo("test.user@example.com");
        assertThat(found.get().id()).isEqualTo(saved.id());
    }
    
    @Test
    @DisplayName("Should check if user exists by email")
    void shouldCheckIfUserExistsByEmail() {
        // given
        UserEntity user = new UserEntity(
                null,
                "exists@example.com",
                "password",
                "Exists",
                "User",
                "UTC",
                true,
                Instant.now(),
                Instant.now()
        );
        userRepository.save(user);
        
        // when & then
        assertThat(userRepository.existsByEmail("exists@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("notexists@example.com")).isFalse();
    }
    
    @Test
    @DisplayName("Should find all active users")
    void shouldFindAllActiveUsers() {
        // given
        userRepository.save(createUser("active1@example.com", "Active", "One", true));
        userRepository.save(createUser("active2@example.com", "Active", "Two", true));
        userRepository.save(createUser("inactive@example.com", "Inactive", "User", false));
        
        // when
        List<UserEntity> activeUsers = (List<UserEntity>) userRepository.findAllActive();
        
        // then
        assertThat(activeUsers).hasSize(2);
        assertThat(activeUsers)
                .extracting(UserEntity::email)
                .containsExactlyInAnyOrder("active1@example.com", "active2@example.com");
    }
    
    @Test
    @DisplayName("Should update user successfully")
    void shouldUpdateUser() {
        // given
        UserEntity user = userRepository.save(
                createUser("update@example.com", "Original", "Name", true)
        );
        UUID userId = user.id();
        
        // when - update firstName
        UserEntity toUpdate = new UserEntity(
                userId,
                user.email(),
                user.passwordHash(),
                "UpdatedFirstName",
                "UpdatedLastName",
                user.defaultTimezone(),
                user.isActive(),
                user.createdAt(),
                Instant.now() // Update timestamp manually since Spring JDBC doesn't trigger database triggers
        );
        userRepository.save(toUpdate);
        
        // then
        Optional<UserEntity> found = userRepository.findById(userId);
        assertThat(found).isPresent();
        assertThat(found.get().firstName()).isEqualTo("UpdatedFirstName");
        assertThat(found.get().lastName()).isEqualTo("UpdatedLastName");
    }
    
    @Test
    @DisplayName("Should delete user successfully")
    void shouldDeleteUser() {
        // given
        UserEntity user = userRepository.save(
                createUser("delete@example.com", "Delete", "Me", true)
        );
        
        // when
        userRepository.deleteById(user.id());
        
        // then
        assertThat(userRepository.findById(user.id())).isEmpty();
    }
    
    private UserEntity createUser(String email, String firstName, String lastName, boolean active) {
        return new UserEntity(
                null,
                email,
                "password_hash",
                firstName,
                lastName,
                "UTC",
                active,
                Instant.now(),
                Instant.now()
        );
    }
}

