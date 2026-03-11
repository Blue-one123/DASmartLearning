package com.smartlearning.dto;

import java.time.LocalDateTime;

public class TestResultDTO {
    private Long testId;
    private String testName;
    private Double score;
    private LocalDateTime completedAt;
    private String topicName;

    // Constructors
    public TestResultDTO() {
    }

    public TestResultDTO(Long testId, String testName, Double score, LocalDateTime completedAt, String topicName) {
        this.testId = testId;
        this.testName = testName;
        this.score = score;
        this.completedAt = completedAt;
        this.topicName = topicName;
    }

    // Getters and Setters
    public Long getTestId() {
        return testId;
    }

    public void setTestId(Long testId) {
        this.testId = testId;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }
}
