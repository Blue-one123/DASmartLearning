package com.smartlearning.exception;

public class DuplicateClassCodeException extends RuntimeException {
    public DuplicateClassCodeException() {
        super("Mã lớp đã tồn tại. Vui lòng thử lại!");
    }
    
    public DuplicateClassCodeException(String classCode) {
        super("Mã lớp đã tồn tại: " + classCode);
    }
}
