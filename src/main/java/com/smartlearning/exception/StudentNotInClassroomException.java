package com.smartlearning.exception;

public class StudentNotInClassroomException extends RuntimeException {
    public StudentNotInClassroomException() {
        super("Học sinh không thuộc lớp học này");
    }
    
    public StudentNotInClassroomException(String message) {
        super(message);
    }
    
    public StudentNotInClassroomException(Long studentId, Long classroomId) {
        super("Học sinh " + studentId + " không thuộc lớp học " + classroomId);
    }
}
