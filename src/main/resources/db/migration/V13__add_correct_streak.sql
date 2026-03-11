-- Migration V13: Add correct_streak for interval calculation
-- This field tracks consecutive correct answers for interval calculation (separate from mastery tracking)
-- Resets to 0 on wrong answer, used for streak-based interval calculation

ALTER TABLE user_vocabularies
ADD COLUMN correct_streak INT NOT NULL DEFAULT 0
COMMENT 'Consecutive correct answers for interval calculation (resets on wrong answer)'
AFTER consecutive_correct_count;

-- Add index for performance
CREATE INDEX idx_user_vocabularies_streak ON user_vocabularies(correct_streak);

-- Update existing records to have 0 correct streak
UPDATE user_vocabularies SET correct_streak = 0 WHERE correct_streak IS NULL;
