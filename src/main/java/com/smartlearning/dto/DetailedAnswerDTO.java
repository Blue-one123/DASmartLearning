package com.smartlearning.dto;

import java.time.LocalDateTime;

public class DetailedAnswerDTO {
    
    private Long id;
    private Long questionId;
    private String correctExplanation;
    private String incorrectExplanations; // JSON string
    private String keyPoints; // JSON string
    private String reasoningSteps; // JSON string
    private String examples;
    private String formulas;
    private String scoringRubric; // JSON string
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public DetailedAnswerDTO() {
    }

    public DetailedAnswerDTO(Long id, Long questionId, String correctExplanation, 
                            String incorrectExplanations, String keyPoints, 
                            String reasoningSteps, String examples, String formulas, 
                            String scoringRubric, String imageUrl, 
                            LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.questionId = questionId;
        this.correctExplanation = correctExplanation;
        this.incorrectExplanations = incorrectExplanations;
        this.keyPoints = keyPoints;
        this.reasoningSteps = reasoningSteps;
        this.examples = examples;
        this.formulas = formulas;
        this.scoringRubric = scoringRubric;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getCorrectExplanation() {
        return correctExplanation;
    }

    public void setCorrectExplanation(String correctExplanation) {
        this.correctExplanation = correctExplanation;
    }

    public String getIncorrectExplanations() {
        return incorrectExplanations;
    }

    public void setIncorrectExplanations(String incorrectExplanations) {
        this.incorrectExplanations = incorrectExplanations;
    }

    public String getKeyPoints() {
        return keyPoints;
    }

    public void setKeyPoints(String keyPoints) {
        this.keyPoints = keyPoints;
    }

    public String getReasoningSteps() {
        return reasoningSteps;
    }

    public void setReasoningSteps(String reasoningSteps) {
        this.reasoningSteps = reasoningSteps;
    }

    public String getExamples() {
        return examples;
    }

    public void setExamples(String examples) {
        this.examples = examples;
    }

    public String getFormulas() {
        return formulas;
    }

    public void setFormulas(String formulas) {
        this.formulas = formulas;
    }

    public String getScoringRubric() {
        return scoringRubric;
    }

    public void setScoringRubric(String scoringRubric) {
        this.scoringRubric = scoringRubric;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
