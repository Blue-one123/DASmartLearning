package com.smartlearning.exception;

public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException() {
        super("Bạn không có quyền truy cập tài nguyên này");
    }
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
