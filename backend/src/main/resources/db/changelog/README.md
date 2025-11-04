# Liquibase Database Migrations

## Structure

```
db/
├── changelog/
│   ├── db.changelog-master.yaml          # Main changelog file
│   └── changes/
│       └── v1.0.0/
│           └── 00-init-schema.yaml       # Initial schema migration
└── migrations/
    └── init/                             # SQL files with initial schema
```

## Conventions

### Changelog File Naming

- Main changelog: `db.changelog-master.yaml`
- Changesets grouped by versions: `changes/v{major}.{minor}.{patch}/`
- SQL files in thematic directories: `migrations/{theme}/`

### Changeset Format

Each changeset should contain:
- `id`: Unique identifier (recommended format: `YYYYMMDDHHMMSS_short_description`)
- `author`: Change author or `system` for automatic migrations
- `comment`: Description of migration purpose
- `runOnChange`: `true` for idempotent operations (functions, views), `false` by default
- `sqlFile` or inline SQL
- `rollback`: Optional rollback script

### Execution Order

Changesets are executed in order:
1. Enable extensions (citext, btree_gist)
2. Create helper functions (validation, triggers)
3. Create base tables (users)
4. Create dictionary tables (statuses, colors, weekdays)
5. Create domain tables (tasks, work_schedules, time_entries)
6. Create indexes for performance
7. Setup row-level security policies
8. Insert initial reference data

## Adding New Migrations

### Step 1: Create SQL File
Create a new SQL file in the appropriate directory:
```
db/migrations/{theme}/{timestamp}_{description}.sql
```

### Step 2: Add Changeset
Add a new changeset to the appropriate file in `db/changelog/changes/`:

```yaml
- changeSet:
    id: {timestamp}_{description}
    author: {your_name}
    comment: {purpose_of_change}
    runOnChange: false
    sqlFile:
      path: db/migrations/{theme}/{timestamp}_{description}.sql
      relativeToChangelogFile: false
      splitStatements: true
      stripComments: false
    rollback:
      sql: |
        -- rollback SQL here
```

### Step 3: Update Master Changelog (if needed)
If creating a new file with changesets, add it to `db.changelog-master.yaml`:

```yaml
databaseChangeLog:
  - include:
      file: db/changelog/changes/v{version}/{file}.yaml
```

## Configuration

Liquibase configuration is in `application.yaml`:

```yaml
spring:
  liquibase:
    enabled: true
    change-log: classpath:db/changelog/db.changelog-master.yaml
    default-schema: public
    liquibase-schema: public
    drop-first: false
```

### Profiles

- **default**: Liquibase enabled, no automatic dropping
- **local**: Liquibase enabled, Docker Compose enabled
- **test**: Testcontainers used with automatic migration

## Management

### Run Migrations
```bash
mvn spring-boot:run
```

### Rollback Last Migration
```bash
mvn liquibase:rollback -Dliquibase.rollbackCount=1
```

### Generate Documentation
```bash
mvn liquibase:dbDoc
```

### Check Status
```bash
mvn liquibase:status
```

## Best Practices

1. **Atomicity**: Each changeset should represent a single, coherent change
2. **Idempotency**: Functions and views should use `CREATE OR REPLACE` with `runOnChange: true`
3. **Rollback**: Always define rollback for structural changes
4. **Comments**: Add detailed comments explaining the purpose of changes
5. **Testing**: Test migrations on a clean database before committing
6. **No Modifications**: Never modify already executed changesets - add new ones
7. **Grouping**: Group related changes in one changeset file
8. **Versioning**: Use semantic versioning for changes/ directories

## Troubleshooting

### Problem: Changeset already executed
**Solution**: Check `databasechangelog` table - changeset was already executed. If you need changes, create a new changeset.

### Problem: Error during rollback
**Solution**: Check if rollback SQL is correct. You can manually fix database state and update the `databasechangelog` table.

### Problem: Conflicts when merging
**Solution**: Use unique timestamps and resolve conflicts manually, maintaining chronological order.

## References

- [Liquibase Documentation](https://docs.liquibase.com/)
- [Spring Boot Liquibase Integration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.liquibase)
- [Best Practices](https://docs.liquibase.com/concepts/bestpractices.html)
