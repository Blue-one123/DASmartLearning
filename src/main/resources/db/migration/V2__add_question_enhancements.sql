-- Migration V2: Add new columns to questions table for question bank management
-- Requirements: 1.1, 1.2, 1.4, 2.2, 3.4, 8.1

-- Add cognitive_level column for Bloom's taxonomy
ALTER TABLE questions 
ADD COLUMN cognitive_level VARCHAR(20) AFTER created_at;

-- Add is_multi_select flag for multiple correct answers
ALTER TABLE questions 
ADD COLUMN is_multi_select BOOLEAN DEFAULT false AFTER cognitive_level;

-- Add is_used_in_test flag to prevent editing questions in completed tests
ALTER TABLE questions 
ADD COLUMN is_used_in_test BOOLEAN DEFAULT false AFTER is_multi_select;

-- Add last_modified timestamp for tracking changes
ALTER TABLE questions 
ADD COLUMN last_modified DATETIME AFTER is_used_in_test;

-- Create index on cognitive_level for filtering
CREATE INDEX idx_questions_cognitive_level ON questions(cognitive_level);

-- Create composite index for common query patterns
CREATE INDEX idx_questions_subject_difficulty ON questions(subject_id, difficulty);
CREATE INDEX idx_questions_topic_difficulty ON questions(topic_id, difficulty);
