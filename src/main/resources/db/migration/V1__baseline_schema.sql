-- Baseline migration for existing schema
-- This represents the current state of the database before question bank management enhancements

-- Users table (already exists)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

-- Teachers table (already exists)
CREATE TABLE IF NOT EXISTS teachers (
    id BIGINT PRIMARY KEY,
    specialization VARCHAR(100),
    teacher_code VARCHAR(20) UNIQUE,
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- Students table (already exists)
CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY,
    student_code VARCHAR(20) UNIQUE,
    date_of_birth DATE,
    gender VARCHAR(10),
    totalxp INT DEFAULT 0,
    level INT DEFAULT 1,
    streak INT DEFAULT 0,
    classroom_id BIGINT,
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- Parents table (already exists)
CREATE TABLE IF NOT EXISTS parents (
    id BIGINT PRIMARY KEY,
    relationship VARCHAR(50),
    FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- Subjects table (already exists)
CREATE TABLE IF NOT EXISTS subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(10)
);

-- Topics table (already exists)
CREATE TABLE IF NOT EXISTS topics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    subject_id BIGINT NOT NULL,
    grade VARCHAR(10),
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

-- Classrooms table (already exists)
CREATE TABLE IF NOT EXISTS classrooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    class_code VARCHAR(20) NOT NULL UNIQUE,
    grade VARCHAR(10) NOT NULL,
    school_year VARCHAR(20) NOT NULL,
    teacher_id BIGINT NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
);

-- Update students foreign key for classroom
ALTER TABLE students 
ADD CONSTRAINT fk_students_classroom 
FOREIGN KEY (classroom_id) REFERENCES classrooms(id) ON DELETE SET NULL;

-- Badges table (already exists)
CREATE TABLE IF NOT EXISTS badges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    icon VARCHAR(10),
    type VARCHAR(20) NOT NULL,
    criteria JSON
);

-- Student badges table (already exists)
CREATE TABLE IF NOT EXISTS student_badges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    badge_id BIGINT NOT NULL,
    earned_at DATETIME NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (badge_id) REFERENCES badges(id) ON DELETE CASCADE
);

-- Questions table (already exists - base version without new fields)
CREATE TABLE IF NOT EXISTS questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    content TEXT NOT NULL,
    type VARCHAR(20) NOT NULL,
    subject_id BIGINT NOT NULL,
    topic_id BIGINT,
    difficulty VARCHAR(20) NOT NULL,
    grade VARCHAR(10),
    image_url VARCHAR(255),
    audio_url VARCHAR(255),
    points INT NOT NULL DEFAULT 1,
    created_by BIGINT,
    correct_answer TEXT,
    explanation TEXT,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES teachers(id) ON DELETE SET NULL
);

-- Question options table (already exists - base version without explanation)
CREATE TABLE IF NOT EXISTS question_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT false,
    image_url VARCHAR(255),
    option_order INT,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- Tests table (already exists)
CREATE TABLE IF NOT EXISTS tests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    subject_id BIGINT NOT NULL,
    classroom_id BIGINT,
    teacher_id BIGINT NOT NULL,
    grade VARCHAR(10) NOT NULL,
    duration INT NOT NULL,
    total_points INT NOT NULL,
    start_time DATETIME,
    end_time DATETIME,
    status VARCHAR(20) NOT NULL,
    isaigenerated BOOLEAN DEFAULT false,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    FOREIGN KEY (classroom_id) REFERENCES classrooms(id) ON DELETE SET NULL,
    FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
);

-- Test questions junction table (already exists)
CREATE TABLE IF NOT EXISTS test_questions (
    test_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    PRIMARY KEY (test_id, question_id),
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- Test submissions table (already exists)
CREATE TABLE IF NOT EXISTS test_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    test_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    score DOUBLE,
    total_points INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    started_at DATETIME,
    submitted_at DATETIME,
    graded_at DATETIME,
    FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- Student answers table (already exists)
CREATE TABLE IF NOT EXISTS student_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    submission_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    answer_text TEXT,
    selected_option_id BIGINT,
    is_correct BOOLEAN,
    points_earned DOUBLE,
    FOREIGN KEY (submission_id) REFERENCES test_submissions(id) ON DELETE CASCADE,
    FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    FOREIGN KEY (selected_option_id) REFERENCES question_options(id) ON DELETE SET NULL
);

-- Learning progress table (already exists)
CREATE TABLE IF NOT EXISTS learning_progress (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    subject_id BIGINT NOT NULL,
    topic_id BIGINT,
    mastery_level DOUBLE DEFAULT 0.0,
    last_practiced DATETIME,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE SET NULL
);

-- Create indexes for performance
CREATE INDEX idx_questions_subject ON questions(subject_id);
CREATE INDEX idx_questions_topic ON questions(topic_id);
CREATE INDEX idx_questions_difficulty ON questions(difficulty);
CREATE INDEX idx_questions_created_by ON questions(created_by);
CREATE INDEX idx_topics_subject ON topics(subject_id);
CREATE INDEX idx_tests_classroom ON tests(classroom_id);
CREATE INDEX idx_tests_teacher ON tests(teacher_id);
CREATE INDEX idx_test_submissions_test ON test_submissions(test_id);
CREATE INDEX idx_test_submissions_student ON test_submissions(student_id);
