-- Migration V3: Add explanation column to question_options table
-- Requirements: 1.2

-- Add explanation column for detailed feedback on each option
ALTER TABLE question_options 
ADD COLUMN explanation TEXT AFTER option_order;
