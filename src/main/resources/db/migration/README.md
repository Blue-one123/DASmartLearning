# Database Migration Scripts - Question Bank Management

## Overview

This directory contains Flyway migration scripts for the Question Bank Management feature. The migrations are designed to enhance the existing database schema with new tables and columns required for comprehensive question management.

## Migration Files

### V1__baseline_schema.sql
**Purpose**: Establishes the baseline schema for the existing database structure.

**Contents**:
- All existing tables (users, teachers, students, subjects, topics, questions, etc.)
- Base indexes for performance
- Foreign key relationships

**Note**: This migration uses `CREATE TABLE IF NOT EXISTS` to ensure compatibility with existing databases.

### V2__add_question_enhancements.sql
**Purpose**: Adds new columns to the questions table for enhanced question management.

**Changes**:
- `cognitive_level` (VARCHAR(20)): Stores Bloom's taxonomy level (REMEMBER, UNDERSTAND, APPLY, ANALYZE)
- `is_multi_select` (BOOLEAN): Flag for questions with multiple correct answers
- `is_used_in_test` (BOOLEAN): Prevents editing questions used in completed tests
- `last_modified` (DATETIME): Tracks when the question was last modified

**Indexes**:
- `idx_questions_cognitive_level`: For filtering by cognitive level
- `idx_questions_subject_difficulty`: Composite index for common queries
- `idx_questions_topic_difficulty`: Composite index for topic-based queries

**Requirements**: 1.1, 1.2, 1.4, 2.2, 3.4, 8.1

### V3__add_question_option_explanation.sql
**Purpose**: Adds explanation column to question_options table.

**Changes**:
- `explanation` (TEXT): Stores detailed explanation for why each option is correct or incorrect

**Requirements**: 1.2

### V4__create_detailed_answers_table.sql
**Purpose**: Creates the detailed_answers table for comprehensive question explanations.

**Table Structure**:
- `id`: Primary key
- `question_id`: Foreign key to questions (UNIQUE, one-to-one relationship)
- `correct_explanation`: Explanation for the correct answer
- `incorrect_explanations`: JSON array of explanations for incorrect options
- `key_points`: JSON array of key points (for short answer questions)
- `reasoning_steps`: JSON array of reasoning steps
- `examples`: Example illustrations
- `formulas`: Related formulas
- `scoring_rubric`: JSON object with detailed scoring criteria
- `image_url`: URL for explanatory images
- `created_at`, `updated_at`: Timestamps

**Indexes**:
- `idx_detailed_answers_question`: For fast lookups by question_id

**Requirements**: 1.2, 2.2, 2.4

### V5__create_question_statistics_table.sql
**Purpose**: Creates the question_statistics table for tracking question performance.

**Table Structure**:
- `id`: Primary key
- `question_id`: Foreign key to questions
- `total_attempts`: Total number of times the question was attempted
- `correct_attempts`: Number of correct answers
- `incorrect_attempts`: Number of incorrect answers
- `incorrect_percentage`: Calculated percentage of incorrect answers
- `last_attempt_at`: Timestamp of the last attempt
- `updated_at`: Last update timestamp

**Indexes**:
- `idx_question_statistics_question`: For lookups by question
- `idx_question_statistics_incorrect_pct`: For finding most missed questions
- `idx_question_statistics_last_attempt`: For recent activity queries
- `idx_question_statistics_attempts`: Composite index for performance queries

**Requirements**: 8.1, 8.2, 8.3, 8.4, 8.5

## Configuration

### application.yml Settings

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate  # Changed from 'update' to 'validate'
  
  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
    baseline-version: 0
```

### pom.xml Dependencies

```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-mysql</artifactId>
</dependency>
```

## Running Migrations

### Automatic Migration (Recommended)
Migrations run automatically when the application starts:

```bash
.\mvnw.cmd spring-boot:run
```

### Manual Migration
To run migrations manually without starting the application:

```bash
.\mvnw.cmd flyway:migrate
```

### Check Migration Status
```bash
.\mvnw.cmd flyway:info
```

### Rollback (if needed)
Flyway Community Edition doesn't support automatic rollback. For rollback, you need to:
1. Create a new migration with the reverse changes
2. Or manually execute SQL to undo changes

## Migration Strategy

1. **Baseline Migration (V1)**: Captures the current state of the database
2. **Incremental Migrations (V2-V5)**: Add new features incrementally
3. **Idempotent Operations**: Migrations use `IF NOT EXISTS` where appropriate
4. **Foreign Key Constraints**: Ensure referential integrity
5. **Performance Indexes**: Add indexes for common query patterns

## Verification

After running migrations, verify the schema:

```sql
-- Check if new columns exist
DESCRIBE questions;

-- Check if new tables exist
SHOW TABLES LIKE 'detailed_answers';
SHOW TABLES LIKE 'question_statistics';

-- Check indexes
SHOW INDEX FROM questions;
SHOW INDEX FROM question_statistics;

-- Check Flyway history
SELECT * FROM flyway_schema_history;
```

## Troubleshooting

### Migration Fails on Existing Database
If migrations fail because tables already exist:
1. Flyway will baseline the database automatically with `baseline-on-migrate: true`
2. Existing tables won't be affected
3. Only new changes will be applied

### Column Already Exists Error
If you get "column already exists" errors:
1. Check if the entities were already updated and Hibernate created the columns
2. You may need to manually mark migrations as applied:
   ```sql
   INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, execution_time, success)
   VALUES (2, '2', 'add question enhancements', 'SQL', 'V2__add_question_enhancements.sql', NULL, 'root', 0, 1);
   ```

### Reset Flyway (Development Only)
To completely reset Flyway and start fresh:
```bash
.\mvnw.cmd flyway:clean  # WARNING: Drops all objects in the schema
.\mvnw.cmd flyway:migrate
```

## Best Practices

1. **Never modify existing migrations**: Once a migration is applied, create a new one for changes
2. **Test migrations**: Always test migrations on a development database first
3. **Backup before migration**: Always backup production databases before running migrations
4. **Version control**: Keep all migration scripts in version control
5. **Sequential versioning**: Use sequential version numbers (V1, V2, V3, etc.)
6. **Descriptive names**: Use clear, descriptive names for migration files

## Related Documentation

- [Flyway Documentation](https://flywaydb.org/documentation/)
- [Spring Boot Flyway Integration](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.flyway)
- Design Document: `.kiro/specs/question-bank-management/design.md`
- Requirements Document: `.kiro/specs/question-bank-management/requirements.md`
