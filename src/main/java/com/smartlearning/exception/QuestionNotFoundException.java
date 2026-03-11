package com.smartlearning.exception;

public class QuestionNotFoundException extends RuntimeException {
    public QuestionNotFoundException(String message) {
        super(message);
    }
    
    public QuestionNotFoundException(Long questionId) {
        super("Không tìm thấy câu hỏi với ID: " + questionId);
    }
}
