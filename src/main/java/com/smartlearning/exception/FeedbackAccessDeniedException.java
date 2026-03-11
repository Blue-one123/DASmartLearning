package com.smartlearning.exception;

/**
 * Exception thrown when a student tries to access feedback before submitting their test
 * Requirements: 6.5, 7.2
 */
public class FeedbackAccessDeniedException extends RuntimeException {
    
    public FeedbackAccessDeniedException(String message) {
        super(message);
    }
    
    public FeedbackAccessDeniedException(Long studentId, Long testId) {
        super(String.format("Học sinh ID %d chưa nộp bài kiểm tra ID %d. Không thể xem giải thích chi tiết.", 
                studentId, testId));
    }
    
    public FeedbackAccessDeniedException(Long studentId, Long questionId, String reason) {
        super(String.format("Học sinh ID %d không có quyền xem giải thích cho câu hỏi ID %d: %s", 
                studentId, questionId, reason));
    }
}
