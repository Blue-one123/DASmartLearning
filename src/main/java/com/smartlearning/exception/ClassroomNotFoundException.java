package com.smartlearning.exception;

public class ClassroomNotFoundException extends RuntimeException {
    public ClassroomNotFoundException() {
        super("Không tìm thấy lớp học");
    }
    
    public ClassroomNotFoundException(String message) {
        super(message);
    }
    
    public ClassroomNotFoundException(Long id) {
        super("Không tìm thấy lớp học với ID: " + id);
    }
}
