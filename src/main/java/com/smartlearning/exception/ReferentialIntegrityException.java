package com.smartlearning.exception;

/**
 * Exception thrown when referential integrity constraints are violated
 * Requirements: 10.5
 */
public class ReferentialIntegrityException extends RuntimeException {
    
    public ReferentialIntegrityException(String message) {
        super(message);
    }
    
    public ReferentialIntegrityException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Exception for topic-subject mismatch
     */
    public static ReferentialIntegrityException topicSubjectMismatch(Long topicId, Long subjectId) {
        return new ReferentialIntegrityException(
            String.format("Chủ đề (ID: %d) không thuộc môn học (ID: %d)", topicId, subjectId)
        );
    }
    
    /**
     * Exception for invalid foreign key reference
     */
    public static ReferentialIntegrityException invalidReference(String entity, Long id) {
        return new ReferentialIntegrityException(
            String.format("%s với ID %d không tồn tại", entity, id)
        );
    }
    
    /**
     * Exception for cascade delete violation
     */
    public static ReferentialIntegrityException cascadeDeleteViolation(String entity, Long id, String dependentEntity) {
        return new ReferentialIntegrityException(
            String.format("Không thể xóa %s (ID: %d) vì còn %s phụ thuộc", entity, id, dependentEntity)
        );
    }
}
