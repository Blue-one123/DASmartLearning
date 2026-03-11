package com.smartlearning.dto;

/**
 * Result DTO for manual grading of short answer questions
 * Requirements: 7.1
 */
public class ManualGradingResult {
    
    private Long questionId;
    private Long submissionId;
    private Integer pointsEarned;
    private Integer maxPoints;
    private String teacherFeedback;
    private boolean success;
    private String message;
    
    // Constructors
    public ManualGradingResult() {
    }
    
    public ManualGradingResult(Long questionId, Long submissionId, Integer pointsEarned, 
                               Integer maxPoints, String teacherFeedback, boolean success, String message) {
        this.questionId = questionId;
        this.submissionId = submissionId;
        this.pointsEarned = pointsEarned;
        this.maxPoints = maxPoints;
        this.teacherFeedback = teacherFeedback;
        this.success = success;
        this.message = message;
    }
    
    // Static factory methods
    public static ManualGradingResult success(Long questionId, Long submissionId, 
                                              Integer pointsEarned, Integer maxPoints, String teacherFeedback) {
        return new ManualGradingResult(questionId, submissionId, pointsEarned, maxPoints, 
                teacherFeedback, true, "Chấm điểm thành công");
    }
    
    public static ManualGradingResult failure(Long questionId, Long submissionId, String message) {
        return new ManualGradingResult(questionId, submissionId, null, null, null, false, message);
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
    
    public Integer getMaxPoints() {
        return maxPoints;
    }
    
    public void setMaxPoints(Integer maxPoints) {
        this.maxPoints = maxPoints;
    }
    
    public String getTeacherFeedback() {
        return teacherFeedback;
    }
    
    public void setTeacherFeedback(String teacherFeedback) {
        this.teacherFeedback = teacherFeedback;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
