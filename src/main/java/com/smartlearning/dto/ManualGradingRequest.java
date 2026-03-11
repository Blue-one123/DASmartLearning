package com.smartlearning.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for manual grading of short answer questions
 * Requirements: 7.1
 */
public class ManualGradingRequest {
    
    @NotNull(message = "Question ID is required")
    private Long questionId;
    
    @NotNull(message = "Submission ID is required")
    private Long submissionId;
    
    @NotNull(message = "Points earned is required")
    @Min(value = 0, message = "Points earned must be at least 0")
    private Integer pointsEarned;
    
    private String teacherFeedback;
    
    // Constructors
    public ManualGradingRequest() {
    }
    
    public ManualGradingRequest(Long questionId, Long submissionId, Integer pointsEarned, String teacherFeedback) {
        this.questionId = questionId;
        this.submissionId = submissionId;
        this.pointsEarned = pointsEarned;
        this.teacherFeedback = teacherFeedback;
    }
    
    // Getters and Setters
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
    
    public Long getSubmissionId() {
        return submissionId;
    }
    
    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }
    
    public Integer getPointsEarned() {
        return pointsEarned;
    }
    
    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
    
    public String getTeacherFeedback() {
        return teacherFeedback;
    }
    
    public void setTeacherFeedback(String teacherFeedback) {
        this.teacherFeedback = teacherFeedback;
    }
}
