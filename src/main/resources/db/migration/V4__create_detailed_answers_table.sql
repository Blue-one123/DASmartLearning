-- Migration V4: Create detailed_answers table for comprehensive explanations
-- Requirements: 1.2, 2.2, 2.4

CREATE TABLE detailed_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL UNIQUE,
    correct_explanation TEXT COMMENT 'Giải thích đáp án đúng',
    incorrect_explanations TEXT COMMENT 'JSON: giải thích các đáp án sai',
    key_points TEXT COMMENT 'JSON: các ý chính (cho tự luận)',
    reasoning_steps TEXT COMMENT 'JSON: các bước lập luận',
    examples TEXT COMMENT 'Ví dụ minh họa',
    formulas TEXT COMMENT 'Công thức liên quan',
    scoring_rubric TEXT COMMENT 'JSON: thang điểm chi tiết',
    image_url VARCHAR(255) COMMENT 'Hình ảnh giải thích',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create index on question_id for fast lookups
CREATE INDEX idx_detailed_answers_question ON detailed_answers(question_id);
