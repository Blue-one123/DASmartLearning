package com.smartlearning.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Request DTO for grading MCQ answers
 * Requirements: 6.1
 */
public class MCQGradingRequest {
    
    @NotNull(message = "Question ID is required")
    private Long questionId;
    
    // For single-select MCQ
    private Long selectedOptionId;
    
    // For multi-select MCQ
    private List<Long> selectedOptionIds;
    
    // Constructors
    public MCQGradingRequest() {
    }
    
    public MCQGradingRequest(Long questionId, Long selectedOptionId) {
        this.questionId = questionId;
        this.selectedOptionId = selectedOptionId;
    }
    
    public MCQGradingRequest(Long questionId, List<Long> selectedOptionIds) {
        this.questionId = questionId;
        this.selectedOptionIds = selectedOptionIds;
    }
    
    // Getters and Setters
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
    
    public Long getSelectedOptionId() {
        return selectedOptionId;
    }
    
    public void setSelectedOptionId(Long selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }
    
    public List<Long> getSelectedOptionIds() {
        return selectedOptionIds;
    }
    
    public void setSelectedOptionIds(List<Long> selectedOptionIds) {
        this.selectedOptionIds = selectedOptionIds;
    }
}
