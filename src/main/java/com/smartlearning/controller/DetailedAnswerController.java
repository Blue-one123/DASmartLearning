package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.DetailedAnswerDTO;
import com.smartlearning.entity.Question;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.QuestionRepository;
import com.smartlearning.service.DetailedAnswerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
/**
 * Controller for Detailed Answer Management API
 * Requirements: 1.2, 2.2
 * 
 * Provides endpoints for creating, updating, and retrieving detailed answers
 * for questions (both MCQ and Short Answer types).
 */
@RestController
@RequestMapping("/api/questions/{questionId}/detailed-answer")
@PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
@Validated
public class DetailedAnswerController {
    
    private final DetailedAnswerService detailedAnswerService;
    private final QuestionRepository questionRepository;

    @Autowired
    public DetailedAnswerController(DetailedAnswerService detailedAnswerService, QuestionRepository questionRepository) {
        this.detailedAnswerService = detailedAnswerService;
        this.questionRepository = questionRepository;
    }
    
    /**
     * Create a detailed answer for a question
     * POST /api/questions/{questionId}/detailed-answer
     * Requirements: 1.2, 2.2
     * 
     * @param questionId ID of the question
     * @param dto DetailedAnswerDTO containing the detailed answer data
     * @return Created DetailedAnswerDTO
     */
    @PostMapping
    public ResponseEntity<ApiResponse<DetailedAnswerDTO>> createDetailedAnswer(
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long questionId,
            @Valid @RequestBody DetailedAnswerDTO dto) {
        
        // Get question to determine type
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        DetailedAnswerDTO result;
        
        // Route to appropriate service method based on question type
        if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE ||
            question.getType() == Question.QuestionType.TRUE_FALSE) {
            result = detailedAnswerService.createDetailedAnswerForMCQ(questionId, dto);
        } else if (question.getType() == Question.QuestionType.SHORT_ANSWER) {
            result = detailedAnswerService.createDetailedAnswerForShortAnswer(questionId, dto);
        } else {
            // Default to MCQ for other types
            result = detailedAnswerService.createDetailedAnswerForMCQ(questionId, dto);
        }
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo đáp án chi tiết thành công", result));
    }
    
    /**
     * Update a detailed answer for a question
     * PUT /api/questions/{questionId}/detailed-answer
     * Requirements: 1.2, 2.2
     * 
     * @param questionId ID of the question
     * @param dto DetailedAnswerDTO containing the updated data
     * @return Updated DetailedAnswerDTO
     */
    @PutMapping
    public ResponseEntity<ApiResponse<DetailedAnswerDTO>> updateDetailedAnswer(
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long questionId,
            @Valid @RequestBody DetailedAnswerDTO dto) {
        
        DetailedAnswerDTO result = detailedAnswerService.updateDetailedAnswer(questionId, dto);
        
        return ResponseEntity.ok(ApiResponse.success("Cập nhật đáp án chi tiết thành công", result));
    }
    
    /**
     * Get detailed answer for a question
     * GET /api/questions/{questionId}/detailed-answer
     * Requirements: 1.2, 2.2
     * 
     * @param questionId ID of the question
     * @return DetailedAnswerDTO or 404 if not found
     */
    @GetMapping
    public ResponseEntity<ApiResponse<DetailedAnswerDTO>> getDetailedAnswer(
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long questionId) {
        
        // First check if question exists
        if (!questionRepository.existsById(questionId)) {
            throw new QuestionNotFoundException(questionId);
        }
        
        DetailedAnswerDTO result = detailedAnswerService.getDetailedAnswer(questionId);
        
        // Return empty response if no detailed answer exists (not an error)
        if (result == null) {
            return ResponseEntity.ok(ApiResponse.success("Chưa có đáp án chi tiết", null));
        }
        
        return ResponseEntity.ok(ApiResponse.success("Lấy đáp án chi tiết thành công", result));
    }
}
