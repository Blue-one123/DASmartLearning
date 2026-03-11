-- Migration V14: Add session tracking fields for enhanced review logic
-- These fields track word attempts, failures, and completions within a session

ALTER TABLE practice_sessions
ADD COLUMN session_words JSON COMMENT 'Words in current session with attempt tracking'
AFTER status;

ALTER TABLE practice_sessions
ADD COLUMN word_attempts JSON COMMENT 'Map of vocabulary_id to attempt count (max 2)'
AFTER session_words;

ALTER TABLE practice_sessions
ADD COLUMN failed_words JSON COMMENT 'List of vocabulary IDs that failed twice'
AFTER word_attempts;

ALTER TABLE practice_sessions
ADD COLUMN completed_words JSON COMMENT 'List of vocabulary IDs answered correctly'
AFTER failed_words;

-- Initialize existing records with empty JSON arrays/objects
UPDATE practice_sessions 
SET session_words = JSON_ARRAY(),
    word_attempts = JSON_OBJECT(),
    failed_words = JSON_ARRAY(),
    completed_words = JSON_ARRAY()
WHERE session_words IS NULL;
