package com.smartlearning.dto;

import java.util.List;

/**
 * DTO for topic-level statistics aggregation
 * Requirements: 8.3
 */
public class TopicStatisticsDTO {
    
    private Long topicId;
    private String topicName;
    private Long subjectId;
    private String subjectName;
    private Integer totalQuestions;
    private Long totalAttempts;
    private Long correctAttempts;
    private Long incorrectAttempts;
    private Double averageIncorrectPercentage;
    private List<QuestionStatisticsDTO> questionStatistics;

    // Constructors
    public TopicStatisticsDTO() {
    }

    public TopicStatisticsDTO(Long topicId, String topicName, Long subjectId, String subjectName,
                              Integer totalQuestions, Long totalAttempts, Long correctAttempts,
                              Long incorrectAttempts, Double averageIncorrectPercentage) {
        this.topicId = topicId;
        this.topicName = topicName;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.totalQuestions = totalQuestions;
        this.totalAttempts = totalAttempts;
        this.correctAttempts = correctAttempts;
        this.incorrectAttempts = incorrectAttempts;
        this.averageIncorrectPercentage = averageIncorrectPercentage;
    }

    // Getters and Setters
    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Long getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(Long totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public Long getCorrectAttempts() {
        return correctAttempts;
    }

    public void setCorrectAttempts(Long correctAttempts) {
        this.correctAttempts = correctAttempts;
    }

    public Long getIncorrectAttempts() {
        return incorrectAttempts;
    }

    public void setIncorrectAttempts(Long incorrectAttempts) {
        this.incorrectAttempts = incorrectAttempts;
    }

    public Double getAverageIncorrectPercentage() {
        return averageIncorrectPercentage;
    }

    public void setAverageIncorrectPercentage(Double averageIncorrectPercentage) {
        this.averageIncorrectPercentage = averageIncorrectPercentage;
    }

    public List<QuestionStatisticsDTO> getQuestionStatistics() {
        return questionStatistics;
    }

    public void setQuestionStatistics(List<QuestionStatisticsDTO> questionStatistics) {
        this.questionStatistics = questionStatistics;
    }
}
