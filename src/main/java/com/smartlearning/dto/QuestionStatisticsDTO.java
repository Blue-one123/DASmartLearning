package com.smartlearning.dto;

import java.time.LocalDateTime;

public class QuestionStatisticsDTO {
    
    private Long id;
    private Long questionId;
    private String questionContent; // Preview of question content
    private String subjectName;
    private String topicName;
    private String difficulty;
    private Integer totalAttempts;
    private Integer correctAttempts;
    private Integer incorrectAttempts;
    private Double incorrectPercentage;
    private LocalDateTime lastAttemptAt;
    private LocalDateTime updatedAt;

    // Constructors
    public QuestionStatisticsDTO() {
    }

    public QuestionStatisticsDTO(Long id, Long questionId, Integer totalAttempts, 
                                Integer correctAttempts, Integer incorrectAttempts, 
                                Double incorrectPercentage, LocalDateTime lastAttemptAt, 
                                LocalDateTime updatedAt) {
        this.id = id;
        this.questionId = questionId;
        this.totalAttempts = totalAttempts;
        this.correctAttempts = correctAttempts;
        this.incorrectAttempts = incorrectAttempts;
        this.incorrectPercentage = incorrectPercentage;
        this.lastAttemptAt = lastAttemptAt;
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

    public Integer getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(Integer totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public Integer getCorrectAttempts() {
        return correctAttempts;
    }

    public void setCorrectAttempts(Integer correctAttempts) {
        this.correctAttempts = correctAttempts;
    }

    public Integer getIncorrectAttempts() {
        return incorrectAttempts;
    }

    public void setIncorrectAttempts(Integer incorrectAttempts) {
        this.incorrectAttempts = incorrectAttempts;
    }

    public Double getIncorrectPercentage() {
        return incorrectPercentage;
    }

    public void setIncorrectPercentage(Double incorrectPercentage) {
        this.incorrectPercentage = incorrectPercentage;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }

    public void setLastAttemptAt(LocalDateTime lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getQuestionContent() {
        return questionContent;
    }

    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}
