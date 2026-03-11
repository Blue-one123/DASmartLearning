package com.smartlearning.dto;

import java.util.List;

/**
 * Result DTO for MCQ grading
 * Requirements: 6.1, 6.2
 */
public class MCQGradingResult {
    
    private Long questionId;
    private boolean correct;
    private Integer pointsEarned;
    private Integer maxPoints;
    
    // For single-select
    private Long selectedOptionId;
    private List<Long> correctOptionIds;
    
    // For multi-select
    private List<Long> selectedOptionIds;
    private Integer correctSelectionsCount;
    private Integer totalCorrectOptions;
    
    // Constructors
    public MCQGradingResult() {
    }
    
    public MCQGradingResult(Long questionId, boolean correct, Integer pointsEarned, Integer maxPoints) {
        this.questionId = questionId;
        this.correct = correct;
        this.pointsEarned = pointsEarned;
        this.maxPoints = maxPoints;
    }
    
    // Getters and Setters
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
    
    public boolean isCorrect() {
        return correct;
    }
    
    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
    
    public Integer getPointsEarned() {
        return pointsEarned;
    }
    
    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
    
    public Integer getMaxPoints() {
        return maxPoints;
    }
    
    public void setMaxPoints(Integer maxPoints) {
        this.maxPoints = maxPoints;
    }
    
    public Long getSelectedOptionId() {
        return selectedOptionId;
    }
    
    public void setSelectedOptionId(Long selectedOptionId) {
        this.selectedOptionId = selectedOptionId;
    }
    
    public List<Long> getCorrectOptionIds() {
        return correctOptionIds;
    }
    
    public void setCorrectOptionIds(List<Long> correctOptionIds) {
        this.correctOptionIds = correctOptionIds;
    }
    
    public List<Long> getSelectedOptionIds() {
        return selectedOptionIds;
    }
    
    public void setSelectedOptionIds(List<Long> selectedOptionIds) {
        this.selectedOptionIds = selectedOptionIds;
    }
    
    public Integer getCorrectSelectionsCount() {
        return correctSelectionsCount;
    }
    
    public void setCorrectSelectionsCount(Integer correctSelectionsCount) {
        this.correctSelectionsCount = correctSelectionsCount;
    }
    
    public Integer getTotalCorrectOptions() {
        return totalCorrectOptions;
    }
    
    public void setTotalCorrectOptions(Integer totalCorrectOptions) {
        this.totalCorrectOptions = totalCorrectOptions;
    }
}
