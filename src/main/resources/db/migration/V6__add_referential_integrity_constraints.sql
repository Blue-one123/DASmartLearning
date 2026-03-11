-- Migration V6: Add referential integrity constraints and cascade rules
-- Requirements: 3.2, 10.5
-- This migration adds database-level constraints to ensure data integrity

-- ============================================================================
-- 1. Add CHECK constraint to ensure topic belongs to the same subject as question
-- ============================================================================

-- First, we need to add a trigger to validate topic-subject relationship
-- MySQL doesn't support CHECK constraints with subqueries, so we use a trigger

DELIMITER $$

CREATE TRIGGER validate_question_topic_subject_before_insert
BEFORE INSERT ON questions
FOR EACH ROW
BEGIN
    DECLARE topic_subject_id BIGINT;
    
    -- If topic_id is provided, validate it belongs to the question's subject
    IF NEW.topic_id IS NOT NULL THEN
        SELECT subject_id INTO topic_subject_id
        FROM topics
        WHERE id = NEW.topic_id;
        
        IF topic_subject_id IS NULL THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Topic does not exist';
        END IF;
        
        IF topic_subject_id != NEW.subject_id THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Topic must belong to the same subject as the question';
        END IF;
    END IF;
END$$

CREATE TRIGGER validate_question_topic_subject_before_update
BEFORE UPDATE ON questions
FOR EACH ROW
BEGIN
    DECLARE topic_subject_id BIGINT;
    
    -- If topic_id is provided, validate it belongs to the question's subject
    IF NEW.topic_id IS NOT NULL THEN
        SELECT subject_id INTO topic_subject_id
        FROM topics
        WHERE id = NEW.topic_id;
        
        IF topic_subject_id IS NULL THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Topic does not exist';
        END IF;
        
        IF topic_subject_id != NEW.subject_id THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Topic must belong to the same subject as the question';
        END IF;
    END IF;
END$$

DELIMITER ;

-- ============================================================================
-- 2. Ensure proper cascade delete rules are in place
-- ============================================================================

-- Drop existing foreign keys that don't have proper cascade rules
-- and recreate them with appropriate cascade behavior

-- Questions table foreign keys
ALTER TABLE questions DROP FOREIGN KEY questions_ibfk_1;
ALTER TABLE questions DROP FOREIGN KEY questions_ibfk_2;
ALTER TABLE questions DROP FOREIGN KEY questions_ibfk_3;

-- Recreate with proper cascade rules
-- subject_id: CASCADE - if subject is deleted, delete all questions
ALTER TABLE questions 
ADD CONSTRAINT fk_questions_subject 
FOREIGN KEY (subject_id) REFERENCES subjects(id) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- topic_id: SET NULL - if topic is deleted, set topic_id to NULL (questions remain)
ALTER TABLE questions 
ADD CONSTRAINT fk_questions_topic 
FOREIGN KEY (topic_id) REFERENCES topics(id) 
ON DELETE SET NULL 
ON UPDATE CASCADE;

-- created_by: SET NULL - if teacher is deleted, keep questions but set created_by to NULL
ALTER TABLE questions 
ADD CONSTRAINT fk_questions_teacher 
FOREIGN KEY (created_by) REFERENCES teachers(id) 
ON DELETE SET NULL 
ON UPDATE CASCADE;

-- Question options foreign key
ALTER TABLE question_options DROP FOREIGN KEY question_options_ibfk_1;

-- Recreate with CASCADE - if question is deleted, delete all options
ALTER TABLE question_options 
ADD CONSTRAINT fk_question_options_question 
FOREIGN KEY (question_id) REFERENCES questions(id) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- Topics table foreign key
ALTER TABLE topics DROP FOREIGN KEY topics_ibfk_1;

-- Recreate with CASCADE - if subject is deleted, delete all topics
ALTER TABLE topics 
ADD CONSTRAINT fk_topics_subject 
FOREIGN KEY (subject_id) REFERENCES subjects(id) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- Detailed answers foreign key (already has CASCADE from V4, but let's ensure it's correct)
ALTER TABLE detailed_answers DROP FOREIGN KEY detailed_answers_ibfk_1;

ALTER TABLE detailed_answers 
ADD CONSTRAINT fk_detailed_answers_question 
FOREIGN KEY (question_id) REFERENCES questions(id) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- Question statistics foreign key
ALTER TABLE question_statistics DROP FOREIGN KEY question_statistics_ibfk_1;

ALTER TABLE question_statistics 
ADD CONSTRAINT fk_question_statistics_question 
FOREIGN KEY (question_id) REFERENCES questions(id) 
ON DELETE CASCADE 
ON UPDATE CASCADE;

-- ============================================================================
-- 3. Add additional constraints for data integrity
-- ============================================================================

-- Ensure question_options has at least one correct answer for MCQ
-- This is enforced at application level, but we add a comment for documentation
ALTER TABLE question_options 
MODIFY COLUMN is_correct BOOLEAN NOT NULL DEFAULT false 
COMMENT 'At least one option must be correct for MCQ questions (enforced at application level)';

-- Ensure questions have required metadata
ALTER TABLE questions 
MODIFY COLUMN subject_id BIGINT NOT NULL 
COMMENT 'Subject is required for all questions';

ALTER TABLE questions 
MODIFY COLUMN difficulty VARCHAR(20) NOT NULL 
COMMENT 'Difficulty level is required (EASY, MEDIUM, HARD)';

-- Ensure detailed_answers has unique constraint on question_id (already exists, but verify)
-- This is already handled by the UNIQUE constraint in V4

-- ============================================================================
-- 4. Add indexes for referential integrity checks
-- ============================================================================

-- Index on topics.subject_id for faster validation
CREATE INDEX IF NOT EXISTS idx_topics_subject_validation ON topics(subject_id, id);

-- Index on questions for topic-subject validation
CREATE INDEX IF NOT EXISTS idx_questions_subject_topic ON questions(subject_id, topic_id);

-- ============================================================================
-- 5. Add comments for documentation
-- ============================================================================

ALTER TABLE questions 
MODIFY COLUMN topic_id BIGINT 
COMMENT 'Topic must belong to the same subject as the question (validated by trigger)';

ALTER TABLE topics 
MODIFY COLUMN subject_id BIGINT NOT NULL 
COMMENT 'Every topic must belong to a subject';

