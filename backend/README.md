# Task Manager Backend

Backend application for Task Manager built with Java 21, Spring Boot 3.5.7, and PostgreSQL.

## Technologies

- **Java 21** - latest LTS version
- **Spring Boot 3.5.7** - application framework
- **Spring Data JDBC** - data access layer
- **Spring Security** - authorization and authentication
- **PostgreSQL 17** - database
- **Liquibase** - database migration management
- **Lombok** - boilerplate reduction
- **Testcontainers** - integration testing

## Requirements

- Java 21 or newer
- Maven 3.8+
- Docker and Docker Compose (for local database)
- PostgreSQL 16+ (if not using Docker)

## Running the Application

### 1. Start the Database

#### Option A: Docker Compose (recommended)

```bash
docker-compose up -d
```

Configuration:
- Host: `localhost:5432`
- Database: `taskmanager`
- User: `taskmanager`
- Password: `taskmanager`

#### Option B: Local PostgreSQL Installation

Create database and user:

```sql
CREATE DATABASE taskmanager;
CREATE USER taskmanager WITH PASSWORD 'taskmanager';
GRANT ALL PRIVILEGES ON DATABASE taskmanager TO taskmanager;
```

### 2. Start the Application

#### Local Profile (with Docker Compose)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

#### Development Profile

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

#### Production Profile

```bash
# Set environment variables
export DATABASE_URL=jdbc:postgresql://production-host:5432/taskmanager
export DATABASE_USERNAME=taskmanager
export DATABASE_PASSWORD=secure_password

mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### 3. Verification

Application will be available at: `http://localhost:8080`

Check health: `http://localhost:8080/actuator/health`

## Database Management - Liquibase

### Automatic Migrations

Liquibase will automatically execute migrations on application startup.

### Profile Configuration

| Profile | Liquibase enabled | Drop first | Contexts |
|---------|-------------------|------------|----------|
| default | ✅ | ❌ | - |
| local | ✅ | ❌ | - |
| dev | ✅ | ❌ | dev |
| test | ✅ | ✅ | - |
| prod | ✅ | ❌ | prod |

### Migration Structure

```
src/main/resources/
├── db/
│   ├── changelog/
│   │   ├── db.changelog-master.yaml          # Main changelog
│   │   ├── README.md                          # Documentation
│   │   └── changes/
│   │       └── v1.0.0/
│   │           └── 00-init-schema.yaml       # Initial schema
│   └── migrations/
│       └── init/                              # SQL initialization files
│           ├── 20251103120000_enable_extensions.sql
│           ├── 20251103120001_create_helper_functions.sql
│           ├── 20251103120002_create_users_table.sql
│           └── ...
```

### Liquibase CLI

You can also manage migrations via CLI:

#### Migration Status

```bash
mvn liquibase:status
```

#### Execute Migrations

```bash
mvn liquibase:update
```

#### Rollback Last Migration

```bash
mvn liquibase:rollback -Dliquibase.rollbackCount=1
```

#### Rollback to Specific Date

```bash
mvn liquibase:rollback -Dliquibase.rollbackDate=2025-11-01
```

#### Generate SQL Preview

```bash
mvn liquibase:updateSQL
```

#### Generate Documentation

```bash
mvn liquibase:dbDoc
```

### Adding New Migrations

1. Create SQL file in `src/main/resources/db/migrations/{theme}/`:

```sql
-- migration: add_user_avatar
-- purpose: add avatar field to users table
-- affected: users

ALTER TABLE users ADD COLUMN avatar_url VARCHAR(500);
```

2. Add changeset to appropriate file in `db/changelog/changes/`:

```yaml
- changeSet:
    id: 20251104120000_add_user_avatar
    author: developer_name
    comment: Add avatar URL field to users table
    runOnChange: false
    sqlFile:
      path: db/migrations/users/20251104120000_add_user_avatar.sql
      relativeToChangelogFile: false
      splitStatements: true
      stripComments: false
    rollback:
      sql: ALTER TABLE users DROP COLUMN avatar_url;
```

3. Restart application or execute `mvn liquibase:update`

Detailed documentation: [db/changelog/README.md](src/main/resources/db/changelog/README.md)

## Tests

### Unit Tests

```bash
mvn test
```

### Integration Tests (with Testcontainers)

```bash
mvn verify
```

### Tests with Specific Profile

```bash
mvn test -Dspring.profiles.active=test
```

## Build

### Compile

```bash
mvn clean compile
```

### Package

```bash
mvn clean package
```

JAR file will be created at `target/taskamanger-0.0.1-SNAPSHOT.jar`

### Run JAR

```bash
java -jar target/taskamanger-0.0.1-SNAPSHOT.jar
```

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/pl/milczarek/taskmanger/
│   │   │   ├── TaskmangerApplication.java    # Main application class
│   │   │   ├── shared/                        # Shared components
│   │   │   │   └── config/                    # Global configuration
│   │   │   └── modules/                       # Functional modules
│   │   │       ├── auth/                      # Authentication
│   │   │       ├── users/                     # User management
│   │   │       └── tasks/                     # Task management
│   │   └── resources/
│   │       ├── application.yaml               # Main configuration
│   │       ├── application-local.yaml         # Local profile
│   │       ├── application-dev.yaml           # Development profile
│   │       ├── application-prod.yaml          # Production profile
│   │       └── db/                            # Database migrations
│   └── test/
│       ├── java/                              # Tests
│       └── resources/
│           └── application-test.yaml          # Test configuration
├── docker-compose.yml                         # Docker Compose for PostgreSQL
├── .liquibase.properties                      # Liquibase CLI configuration
└── pom.xml                                    # Maven dependencies
```

## Configuration

### Environment Variables

| Variable | Description | Default Value |
|---------|------|------------------|
| `DATABASE_URL` | Database URL | `jdbc:postgresql://localhost:5432/taskmanager` |
| `DATABASE_USERNAME` | Database user | `taskmanager` |
| `DATABASE_PASSWORD` | Database password | `taskmanager` |
| `SPRING_PROFILES_ACTIVE` | Active profile | - |

### Spring Profiles

- **default** - default profile, basic configuration
- **local** - local development with Docker Compose
- **dev** - development with detailed logs
- **prod** - production with performance optimization
- **test** - testing with Testcontainers

## Troubleshooting

### Problem: Database unavailable

```
org.postgresql.util.PSQLException: Connection refused
```

**Solution:**
1. Check if PostgreSQL is running: `docker-compose ps`
2. Check logs: `docker-compose logs database`
3. Restart: `docker-compose restart database`

### Problem: Error during Liquibase migration

```
liquibase.exception.ValidationFailedException
```

**Solution:**
1. Check `databasechangelog` table: `SELECT * FROM databasechangelog;`
2. If needed, clean database: `docker-compose down -v && docker-compose up -d`
3. Check Liquibase logs: set `logging.level.liquibase=DEBUG`

### Problem: Port 5432 already in use

```
Error starting userland proxy: listen tcp 0.0.0.0:5432: bind: address already in use
```

**Solution:**
1. Change port in `docker-compose.yml`: `"5433:5432"`
2. Update `application.yaml`: `url: jdbc:postgresql://localhost:5433/taskmanager`

## More Information

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JDBC](https://docs.spring.io/spring-data/jdbc/docs/current/reference/html/)
- [Liquibase Documentation](https://docs.liquibase.com/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)

## License

Internal project.
