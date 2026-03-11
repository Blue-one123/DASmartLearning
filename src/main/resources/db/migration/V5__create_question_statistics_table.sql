-- Migration V5: Create question_statistics table for tracking question performance
-- Requirements: 8.1, 8.2, 8.3, 8.4, 8.5

CREATE TABLE question_statistics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    total_attempts INT NOT NULL DEFAULT 0 COMMENT 'Tổng số lần thử',
    correct_attempts INT NOT NULL DEFAULT 0 COMMENT 'Số lần trả lời đúng',
    incorrect_attempts INT NOT NULL DEFAULT 0 COMMENT 'Số lần trả lời sai',
    incorrect_percentage DOUBLE COMMENT 'Tỷ lệ % trả lời sai',
    last_attempt_at DATETIME COMMENT 'Lần thử cuối cùng',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create indexes for performance
CREATE INDEX idx_question_statistics_question ON question_statistics(question_id);
CREATE INDEX idx_question_statistics_incorrect_pct ON question_statistics(incorrect_percentage);
CREATE INDEX idx_question_statistics_last_attempt ON question_statistics(last_attempt_at);

-- Create composite index for finding most missed questions
CREATE INDEX idx_question_statistics_attempts ON question_statistics(total_attempts, incorrect_percentage);
