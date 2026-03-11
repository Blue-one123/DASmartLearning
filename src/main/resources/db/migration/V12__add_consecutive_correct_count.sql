-- Migration V12: Add consecutive_correct_count for mastery tracking
-- This field tracks consecutive correct answers for the "10 correct in a row" mastery rule

ALTER TABLE user_vocabularies
ADD COLUMN consecutive_correct_count INT NOT NULL DEFAULT 0
COMMENT 'Number of consecutive correct answers (reset to 0 on wrong answer)';

-- Add index for performance
CREATE INDEX idx_user_vocabularies_consecutive ON user_vocabularies(consecutive_correct_count);

-- Update existing records to have 0 consecutive correct count
UPDATE user_vocabularies SET consecutive_correct_count = 0 WHERE consecutive_correct_count IS NULL;
