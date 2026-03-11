-- V10: Create lessons table for video lessons management
CREATE TABLE IF NOT EXISTS lessons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    video_url VARCHAR(1000) NOT NULL,
    thumbnail_url VARCHAR(1000),
    duration_minutes INT,
    subject_id BIGINT NOT NULL,
    topic_id BIGINT,
    created_by BIGINT NOT NULL,
    grade VARCHAR(20),
    order_index INT DEFAULT 0,
    is_published BOOLEAN DEFAULT FALSE,
    view_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_lesson_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT fk_lesson_topic FOREIGN KEY (topic_id) REFERENCES topics(id),
    CONSTRAINT fk_lesson_teacher FOREIGN KEY (created_by) REFERENCES users(id)
);

-- Add indexes for better query performance
CREATE INDEX idx_lessons_subject ON lessons(subject_id);
CREATE INDEX idx_lessons_topic ON lessons(topic_id);
CREATE INDEX idx_lessons_created_by ON lessons(created_by);
CREATE INDEX idx_lessons_published ON lessons(is_published);
CREATE INDEX idx_lessons_view_count ON lessons(view_count);
