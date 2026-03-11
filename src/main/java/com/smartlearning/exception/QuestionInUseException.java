package com.smartlearning.exception;

public class QuestionInUseException extends RuntimeException {
    public QuestionInUseException(String message) {
        super(message);
    }
    
    public QuestionInUseException(Long questionId) {
        super("Không thể sửa/xóa câu hỏi ID " + questionId + " vì đã được sử dụng trong bài kiểm tra");
    }
}
