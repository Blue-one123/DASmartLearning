package com.smartlearning.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GlobalExceptionHandler
 * Tests question-specific exception handling
 * Requirements: 4.2, 4.4, 9.3, 10.4
 */
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Test
    void testHandleQuestionNotFoundException() {
        // Arrange
        Long questionId = 123L;
        QuestionNotFoundException exception = new QuestionNotFoundException(questionId);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/questions/123");
        WebRequest webRequest = new ServletWebRequest(request);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleQuestionNotFoundException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse errorResponse = 
            (GlobalExceptionHandler.ErrorResponse) response.getBody();
        assertNotNull(errorResponse);
        assertFalse(errorResponse.isSuccess());
        assertTrue(errorResponse.getMessage().contains("123"));
        assertEquals("/api/questions/123", errorResponse.getPath());
    }

    @Test
    void testHandleQuestionInUseException() {
        // Arrange
        Long questionId = 456L;
        QuestionInUseException exception = new QuestionInUseException(questionId);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/questions/456");
        WebRequest webRequest = new ServletWebRequest(request);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleQuestionInUseException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse errorResponse = 
            (GlobalExceptionHandler.ErrorResponse) response.getBody();
        assertNotNull(errorResponse);
        assertFalse(errorResponse.isSuccess());
        assertTrue(errorResponse.getMessage().contains("456"));
        assertTrue(errorResponse.getMessage().contains("đã được sử dụng"));
        assertEquals("/api/questions/456", errorResponse.getPath());
    }

    @Test
    void testHandleInsufficientQuestionsException() {
        // Arrange
        Map<String, Integer> availableByDifficulty = new HashMap<>();
        availableByDifficulty.put("EASY", 5);
        availableByDifficulty.put("MEDIUM", 3);
        availableByDifficulty.put("HARD", 2);
        
        Map<String, Integer> availableByCognitiveLevel = new HashMap<>();
        availableByCognitiveLevel.put("REMEMBER", 4);
        availableByCognitiveLevel.put("UNDERSTAND", 3);
        
        InsufficientQuestionsException exception = new InsufficientQuestionsException(
            20, 10, 
            availableByDifficulty, 
            availableByCognitiveLevel,
            Arrays.asList("Giảm số câu hỏi", "Chọn chủ đề khác")
        );
        
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/test-generation/auto");
        WebRequest webRequest = new ServletWebRequest(request);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleInsufficientQuestionsException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse errorResponse = 
            (GlobalExceptionHandler.ErrorResponse) response.getBody();
        assertNotNull(errorResponse);
        assertFalse(errorResponse.isSuccess());
        assertTrue(errorResponse.getMessage().contains("Không đủ câu hỏi"));
        assertEquals("/api/test-generation/auto", errorResponse.getPath());
        
        // Verify details contain requested and available counts
        assertNotNull(errorResponse.getErrors());
        assertEquals("20", errorResponse.getErrors().get("requested"));
        assertEquals("10", errorResponse.getErrors().get("available"));
        assertTrue(errorResponse.getErrors().get("suggestions").contains("Giảm số câu hỏi"));
    }

    @Test
    void testHandleInvalidQuestionDataException() {
        // Arrange
        InvalidQuestionDataException exception = new InvalidQuestionDataException(
            "Câu hỏi trắc nghiệm phải có ít nhất một đáp án đúng"
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/questions");
        WebRequest webRequest = new ServletWebRequest(request);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleInvalidQuestionDataException(exception, webRequest);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        GlobalExceptionHandler.ErrorResponse errorResponse = 
            (GlobalExceptionHandler.ErrorResponse) response.getBody();
        assertNotNull(errorResponse);
        assertFalse(errorResponse.isSuccess());
        assertTrue(errorResponse.getMessage().contains("đáp án đúng"));
        assertEquals("/api/questions", errorResponse.getPath());
    }

    @Test
    void testErrorResponseStructure() {
        // Arrange
        Map<String, String> errors = new HashMap<>();
        errors.put("field1", "error1");
        errors.put("field2", "error2");

        // Act
        GlobalExceptionHandler.ErrorResponse errorResponse = new GlobalExceptionHandler.ErrorResponse(
            false,
            "Test error message",
            java.time.LocalDateTime.now(),
            "/api/test",
            errors
        );

        // Assert
        assertFalse(errorResponse.isSuccess());
        assertEquals("Test error message", errorResponse.getMessage());
        assertEquals("/api/test", errorResponse.getPath());
        assertNotNull(errorResponse.getTimestamp());
        assertEquals(2, errorResponse.getErrors().size());
        assertEquals("error1", errorResponse.getErrors().get("field1"));
        assertEquals("error2", errorResponse.getErrors().get("field2"));
    }
}
