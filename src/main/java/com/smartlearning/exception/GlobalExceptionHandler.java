package com.smartlearning.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle validation errors from @Valid annotation on request body
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            WebRequest request) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại các trường thông tin.",
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                errors
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle constraint violations from @Valid annotation on method parameters
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolationException(
            ConstraintViolationException ex,
            WebRequest request) {
        
        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing
                ));
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại các tham số.",
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                errors
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle ClassroomNotFoundException (404)
     */
    @ExceptionHandler(ClassroomNotFoundException.class)
    public ResponseEntity<?> handleClassroomNotFoundException(
            ClassroomNotFoundException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handle UnauthorizedAccessException (403)
     */
    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<?> handleUnauthorizedAccessException(
            UnauthorizedAccessException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    /**
     * Handle DuplicateClassCodeException (409)
     */
    @ExceptionHandler(DuplicateClassCodeException.class)
    public ResponseEntity<?> handleDuplicateClassCodeException(
            DuplicateClassCodeException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Handle StudentNotInClassroomException (400)
     */
    @ExceptionHandler(StudentNotInClassroomException.class)
    public ResponseEntity<?> handleStudentNotInClassroomException(
            StudentNotInClassroomException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle QuestionNotFoundException (404)
     */
    @ExceptionHandler(QuestionNotFoundException.class)
    public ResponseEntity<?> handleQuestionNotFoundException(
            QuestionNotFoundException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handle QuestionInUseException (409)
     */
    @ExceptionHandler(QuestionInUseException.class)
    public ResponseEntity<?> handleQuestionInUseException(
            QuestionInUseException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Handle InvalidQuestionDataException (400)
     */
    @ExceptionHandler(InvalidQuestionDataException.class)
    public ResponseEntity<?> handleInvalidQuestionDataException(
            InvalidQuestionDataException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle FeedbackAccessDeniedException (403)
     * Requirements: 6.5, 7.2
     */
    @ExceptionHandler(FeedbackAccessDeniedException.class)
    public ResponseEntity<?> handleFeedbackAccessDeniedException(
            FeedbackAccessDeniedException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    /**
     * Handle InsufficientQuestionsException (400)
     * Requirements: 9.3
     */
    @ExceptionHandler(InsufficientQuestionsException.class)
    public ResponseEntity<?> handleInsufficientQuestionsException(
            InsufficientQuestionsException ex,
            WebRequest request) {
        
        Map<String, String> details = new HashMap<>();
        details.put("requested", String.valueOf(ex.getRequested()));
        details.put("available", String.valueOf(ex.getAvailable()));
        
        if (ex.getSuggestions() != null) {
            details.put("suggestions", String.join("; ", ex.getSuggestions()));
        }
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                details
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle ReferentialIntegrityException (400)
     * Requirements: 3.2, 10.5
     */
    @ExceptionHandler(ReferentialIntegrityException.class)
    public ResponseEntity<?> handleReferentialIntegrityException(
            ReferentialIntegrityException ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                ex.getMessage(),
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle generic exceptions (500)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGlobalException(
            Exception ex,
            WebRequest request) {
        
        ErrorResponse errorResponse = new ErrorResponse(
                false,
                "Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau.",
                LocalDateTime.now(),
                request.getDescription(false).replace("uri=", ""),
                null
        );
        
        // Log the exception for debugging
        ex.printStackTrace();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Error response structure
     */
    public static class ErrorResponse {
        private boolean success;
        private String message;
        private LocalDateTime timestamp;
        private String path;
        private Map<String, String> errors;

        public ErrorResponse(boolean success, String message, LocalDateTime timestamp, 
                           String path, Map<String, String> errors) {
            this.success = success;
            this.message = message;
            this.timestamp = timestamp;
            this.path = path;
            this.errors = errors;
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public String getPath() {
            return path;
        }

        public Map<String, String> getErrors() {
            return errors;
        }
    }
}
