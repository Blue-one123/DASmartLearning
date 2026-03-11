-- V7: Production Optimizations
-- This migration adds production-specific optimizations including additional indexes,
-- performance tuning, and data integrity checks

-- Add composite indexes for common query patterns
CREATE INDEX idx_questions_subject_topic_difficulty 
ON questions(subject_id, topic_id, difficulty);

CREATE INDEX idx_questions_cognitive_level_used 
ON questions(cognitive_level, is_used_in_test);

CREATE INDEX idx_question_statistics_incorrect_pct 
ON question_statistics(incorrect_percentage DESC);

CREATE INDEX idx_student_answers_question_correct 
ON student_answers(question_id, is_correct);

CREATE INDEX idx_test_submissions_student_completed 
ON test_submissions(student_id, completed_at);

-- Add index for full-text search on question content
CREATE FULLTEXT INDEX idx_questions_content_fulltext 
ON questions(content);

-- Add index for detailed answers lookup
CREATE INDEX idx_detailed_answers_question 
ON detailed_answers(question_id);

-- Optimize statistics queries
CREATE INDEX idx_question_statistics_last_attempt 
ON question_statistics(last_attempt_at DESC);

-- Add index for test generation queries
CREATE INDEX idx_questions_available_for_test 
ON questions(subject_id, is_used_in_test, difficulty, cognitive_level);

-- Performance: Add covering index for question list queries
CREATE INDEX idx_questions_list_view 
ON questions(teacher_id, created_at DESC, subject_id, difficulty);

-- Add index for topic-based statistics aggregation
CREATE INDEX idx_questions_topic_stats 
ON questions(topic_id, difficulty, cognitive_level);

-- Ensure all timestamp columns have indexes for time-based queries
CREATE INDEX idx_questions_last_modified 
ON questions(last_modified DESC);

CREATE INDEX idx_detailed_answers_updated 
ON detailed_answers(updated_at DESC);

-- Add check constraints for data integrity (MySQL 8.0.16+)
ALTER TABLE questions 
ADD CONSTRAINT chk_question_content_not_empty 
CHECK (CHAR_LENGTH(TRIM(content)) > 0);

ALTER TABLE question_options 
ADD CONSTRAINT chk_option_text_not_empty 
CHECK (CHAR_LENGTH(TRIM(option_text)) > 0);

ALTER TABLE question_statistics 
ADD CONSTRAINT chk_statistics_attempts_positive 
CHECK (total_attempts >= 0 AND correct_attempts >= 0 AND incorrect_attempts >= 0);

ALTER TABLE question_statistics 
ADD CONSTRAINT chk_statistics_attempts_sum 
CHECK (total_attempts = correct_attempts + incorrect_attempts);

-- Add comments for documentation
ALTER TABLE questions 
COMMENT = 'Stores all questions with metadata and classification';

ALTER TABLE detailed_answers 
COMMENT = 'Stores detailed explanations and rubrics for questions';

ALTER TABLE question_statistics 
COMMENT = 'Tracks performance statistics for each question';

-- Optimize table storage engine settings (if needed)
-- ALTER TABLE questions ENGINE=InnoDB ROW_FORMAT=DYNAMIC;
-- ALTER TABLE detailed_answers ENGINE=InnoDB ROW_FORMAT=DYNAMIC;
