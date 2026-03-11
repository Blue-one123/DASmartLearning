-- V8: Add expected_answer to questions and final_answer to student_answers
-- For auto-grading short answer questions based on final answer

-- Add expected_answer column to questions table
ALTER TABLE questions ADD COLUMN IF NOT EXISTS expected_answer TEXT;

-- Add final_answer column to student_answers table
ALTER TABLE student_answers ADD COLUMN IF NOT EXISTS final_answer TEXT;

-- Add comment for documentation
-- expected_answer: The expected final answer for auto-grading short answer questions
-- final_answer: The student's final answer (separate from their solution/work)
