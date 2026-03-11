-- V9: Add enrollment_requests table for student enrollment approval workflow
-- This table stores requests from students to join classrooms
-- Teachers must approve/reject these requests before students can join

CREATE TABLE IF NOT EXISTS enrollment_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    classroom_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    message VARCHAR(500),
    reject_reason VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at DATETIME,
    
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_classroom FOREIGN KEY (classroom_id) REFERENCES classrooms(id) ON DELETE CASCADE,
    CONSTRAINT uk_enrollment_student_classroom UNIQUE (student_id, classroom_id),
    
    INDEX idx_enrollment_classroom_status (classroom_id, status),
    INDEX idx_enrollment_student (student_id),
    INDEX idx_enrollment_status (status)
);

-- Add comment for documentation
-- Status values: PENDING, APPROVED, REJECTED
