-- Migration V11: Create Vocabulary Learning Module Tables
-- This migration creates tables for the vocabulary learning feature including:
-- vocabulary_levels, vocabulary_topics, vocabularies, user_vocabularies,
-- practice_types, practice_templates, practice_sessions, practice_answers

-- =====================================================
-- 1. VOCABULARY LEVELS TABLE
-- Stores learning levels: CAP1 (Cấp 1), CAP2 (Cấp 2), TOEIC
-- =====================================================
CREATE TABLE IF NOT EXISTS vocabulary_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    order_index INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =====================================================
-- 2. VOCABULARY TOPICS TABLE
-- Stores vocabulary topics (School, Family, Travel, etc.)
-- Each topic belongs to exactly one level
-- =====================================================
CREATE TABLE IF NOT EXISTS vocabulary_topics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    level_id BIGINT NOT NULL,
    description VARCHAR(500),
    image_url VARCHAR(500),
    order_index INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (level_id) REFERENCES vocabulary_levels(id) ON DELETE CASCADE
);

-- =====================================================
-- 3. VOCABULARIES TABLE
-- Stores vocabulary entries with word, phonetic, meaning, image, audio
-- Unique constraint on (word, topic_id, level_id)
-- =====================================================
CREATE TABLE IF NOT EXISTS vocabularies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    word VARCHAR(100) NOT NULL,
    phonetic VARCHAR(100),
    meaning_vi VARCHAR(500) NOT NULL,
    image_url VARCHAR(500),
    audio_url VARCHAR(500),
    level_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    base_difficulty INT NOT NULL DEFAULT 2,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    example_sentence VARCHAR(500),
    example_sentence_vi VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (level_id) REFERENCES vocabulary_levels(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES vocabulary_topics(id) ON DELETE CASCADE,
    UNIQUE KEY uk_word_topic_level (word, topic_id, level_id),
    CONSTRAINT chk_base_difficulty CHECK (base_difficulty >= 1 AND base_difficulty <= 4),
    CONSTRAINT chk_status CHECK (status IN ('DRAFT', 'REVIEW', 'ACTIVE', 'ARCHIVED'))
);

-- =====================================================
-- 4. USER VOCABULARIES TABLE
-- Tracks user learning progress for each vocabulary
-- =====================================================
CREATE TABLE IF NOT EXISTS user_vocabularies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    vocabulary_id BIGINT NOT NULL,
    user_difficulty INT NOT NULL DEFAULT 2,
    last_learned_date DATE,
    review_count INT NOT NULL DEFAULT 0,
    correct_count INT NOT NULL DEFAULT 0,
    wrong_count INT NOT NULL DEFAULT 0,
    next_review_date DATE,
    mastery_level VARCHAR(20) NOT NULL DEFAULT 'NEW',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (vocabulary_id) REFERENCES vocabularies(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_vocabulary (user_id, vocabulary_id),
    CONSTRAINT chk_user_difficulty CHECK (user_difficulty >= 1 AND user_difficulty <= 4),
    CONSTRAINT chk_mastery_level CHECK (mastery_level IN ('NEW', 'LEARNING', 'REVIEWING', 'MASTERED'))
);


-- =====================================================
-- 5. PRACTICE TYPES TABLE
-- Stores available practice types (MC_MEANING, LISTEN_WRITE, etc.)
-- =====================================================
CREATE TABLE IF NOT EXISTS practice_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =====================================================
-- 6. PRACTICE TEMPLATES TABLE
-- Stores configuration templates for each practice type by level and difficulty
-- =====================================================
CREATE TABLE IF NOT EXISTS practice_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    practice_type_id BIGINT NOT NULL,
    level_id BIGINT NOT NULL,
    min_difficulty INT NOT NULL DEFAULT 1,
    max_difficulty INT NOT NULL DEFAULT 4,
    config_json JSON,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (practice_type_id) REFERENCES practice_types(id) ON DELETE CASCADE,
    FOREIGN KEY (level_id) REFERENCES vocabulary_levels(id) ON DELETE CASCADE,
    CONSTRAINT chk_min_difficulty CHECK (min_difficulty >= 1 AND min_difficulty <= 4),
    CONSTRAINT chk_max_difficulty CHECK (max_difficulty >= 1 AND max_difficulty <= 4)
);

-- =====================================================
-- 7. PRACTICE SESSIONS TABLE
-- Stores review/practice sessions for users
-- =====================================================
CREATE TABLE IF NOT EXISTS practice_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    level_id BIGINT,
    topic_id BIGINT,
    session_type VARCHAR(20) NOT NULL DEFAULT 'REVIEW',
    total_questions INT NOT NULL DEFAULT 0,
    correct_answers INT NOT NULL DEFAULT 0,
    wrong_answers INT NOT NULL DEFAULT 0,
    score DOUBLE,
    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    started_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (level_id) REFERENCES vocabulary_levels(id) ON DELETE SET NULL,
    FOREIGN KEY (topic_id) REFERENCES vocabulary_topics(id) ON DELETE SET NULL,
    CONSTRAINT chk_session_type CHECK (session_type IN ('LEARNING', 'REVIEW', 'SPEED_REVIEW')),
    CONSTRAINT chk_session_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'ABANDONED'))
);

-- =====================================================
-- 8. PRACTICE ANSWERS TABLE
-- Stores individual answers within a practice session
-- =====================================================
CREATE TABLE IF NOT EXISTS practice_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    vocabulary_id BIGINT NOT NULL,
    practice_type_id BIGINT NOT NULL,
    question_data JSON,
    user_answer TEXT,
    correct_answer TEXT,
    is_correct BOOLEAN,
    time_spent_seconds INT,
    answered_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES practice_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (vocabulary_id) REFERENCES vocabularies(id) ON DELETE CASCADE,
    FOREIGN KEY (practice_type_id) REFERENCES practice_types(id) ON DELETE CASCADE
);

-- =====================================================
-- INDEXES FOR PERFORMANCE
-- =====================================================
CREATE INDEX idx_vocabulary_topics_level ON vocabulary_topics(level_id);
CREATE INDEX idx_vocabulary_topics_active ON vocabulary_topics(is_active);
CREATE INDEX idx_vocabularies_level ON vocabularies(level_id);
CREATE INDEX idx_vocabularies_topic ON vocabularies(topic_id);
CREATE INDEX idx_vocabularies_status ON vocabularies(status);
CREATE INDEX idx_vocabularies_difficulty ON vocabularies(base_difficulty);
CREATE INDEX idx_user_vocabularies_user ON user_vocabularies(user_id);
CREATE INDEX idx_user_vocabularies_vocabulary ON user_vocabularies(vocabulary_id);
CREATE INDEX idx_user_vocabularies_next_review ON user_vocabularies(next_review_date);
CREATE INDEX idx_user_vocabularies_mastery ON user_vocabularies(mastery_level);
CREATE INDEX idx_practice_templates_type ON practice_templates(practice_type_id);
CREATE INDEX idx_practice_templates_level ON practice_templates(level_id);
CREATE INDEX idx_practice_sessions_user ON practice_sessions(user_id);
CREATE INDEX idx_practice_sessions_status ON practice_sessions(status);
CREATE INDEX idx_practice_answers_session ON practice_answers(session_id);
CREATE INDEX idx_practice_answers_vocabulary ON practice_answers(vocabulary_id);

-- =====================================================
-- INSERT DEFAULT DATA
-- =====================================================

-- Insert default vocabulary levels
INSERT INTO vocabulary_levels (code, name, description, order_index, is_active) VALUES
('CAP1', 'Cấp 1', 'Từ vựng dành cho học sinh cấp 1 (lớp 1-5)', 1, true),
('CAP2', 'Cấp 2', 'Từ vựng dành cho học sinh cấp 2 (lớp 6-9)', 2, true),
('TOEIC', 'TOEIC', 'Từ vựng luyện thi TOEIC', 3, true);

-- Insert default practice types
INSERT INTO practice_types (code, name, description, is_active) VALUES
('MC_MEANING', 'Chọn nghĩa đúng', 'Hiển thị từ tiếng Anh, chọn nghĩa tiếng Việt đúng', true),
('LISTEN_WRITE', 'Nghe và viết', 'Nghe phát âm và viết từ tiếng Anh', true),
('VI_TO_EN', 'Nghĩa sang từ', 'Hiển thị nghĩa tiếng Việt, chọn từ tiếng Anh đúng', true),
('FILL_BLANK', 'Điền từ vào chỗ trống', 'Điền từ còn thiếu vào câu', true),
('MATCHING', 'Ghép cặp', 'Ghép từ với nghĩa/hình ảnh tương ứng', true),
('NEGATIVE_RECOGNITION', 'Chọn từ sai', 'Chọn từ KHÔNG có nghĩa được cho', true),
('SPEED_REVIEW', 'Ôn nhanh', 'Ôn tập nhanh với giới hạn thời gian', true);

-- Insert default practice templates for CAP1 level
INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 1, 2, '{"choiceCount": 4, "showImage": true, "maxTime": 30}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'MC_MEANING' AND vl.code = 'CAP1';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 1, 2, '{"pairCount": 5, "matchType": "WORD_IMAGE", "maxTime": 60}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'MATCHING' AND vl.code = 'CAP1';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 3, 4, '{"choiceCount": 4, "showImage": false, "maxTime": 20}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'VI_TO_EN' AND vl.code = 'CAP1';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 3, 4, '{"allowTypo": true, "maxTime": 30}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'LISTEN_WRITE' AND vl.code = 'CAP1';

-- Insert default practice templates for CAP2 level
INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 1, 2, '{"choiceCount": 4, "showImage": false, "maxTime": 25}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'MC_MEANING' AND vl.code = 'CAP2';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 1, 2, '{"pairCount": 5, "matchType": "WORD_MEANING", "maxTime": 45}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'MATCHING' AND vl.code = 'CAP2';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 3, 3, '{"choiceCount": 4, "showImage": false, "maxTime": 20}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'VI_TO_EN' AND vl.code = 'CAP2';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 4, 4, '{"allowTypo": false, "maxTime": 25}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'LISTEN_WRITE' AND vl.code = 'CAP2';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 4, 4, '{"showHint": true, "maxTime": 30}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'FILL_BLANK' AND vl.code = 'CAP2';

-- Insert default practice templates for TOEIC level
INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 1, 2, '{"choiceCount": 4, "showImage": false, "maxTime": 20}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'MC_MEANING' AND vl.code = 'TOEIC';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 2, 3, '{"choiceCount": 4, "showImage": false, "maxTime": 15}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'VI_TO_EN' AND vl.code = 'TOEIC';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 3, 4, '{"allowTypo": false, "maxTime": 20}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'LISTEN_WRITE' AND vl.code = 'TOEIC';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 4, 4, '{"showHint": false, "maxTime": 25}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'FILL_BLANK' AND vl.code = 'TOEIC';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 1, 4, '{"wordCount": 10, "timePerWord": 4}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'SPEED_REVIEW' AND vl.code = 'TOEIC';

INSERT INTO practice_templates (practice_type_id, level_id, min_difficulty, max_difficulty, config_json, is_active)
SELECT pt.id, vl.id, 2, 4, '{"choiceCount": 4, "maxTime": 20}', true
FROM practice_types pt, vocabulary_levels vl
WHERE pt.code = 'NEGATIVE_RECOGNITION' AND vl.code = 'TOEIC';
