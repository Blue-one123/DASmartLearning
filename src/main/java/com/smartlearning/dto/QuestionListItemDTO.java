package com.smartlearning.dto;

import com.smartlearning.entity.Question;

import java.time.LocalDateTime;

public class QuestionListItemDTO {
    
    private Long id;
    private String contentPreview; // Nội dung rút gọn
    private Question.QuestionType type;
    private String subjectName;
    private String topicName;
    private Question.Difficulty difficulty;
    private Question.CognitiveLevel cognitiveLevel;
    private String grade;
    private Integer points;
    private Boolean isUsedInTest;
    private LocalDateTime createdAt;
    private LocalDateTime lastModified;
    private Long createdById;
    private String createdByName;

    // Constructors
    public QuestionListItemDTO() {
    }

    public QuestionListItemDTO(Long id, String contentPreview, Question.QuestionType type, 
                              String subjectName, String topicName, Question.Difficulty difficulty, 
                              Question.CognitiveLevel cognitiveLevel, String grade, Integer points, 
                              Boolean isUsedInTest, LocalDateTime createdAt, LocalDateTime lastModified) {
        this.id = id;
        this.contentPreview = contentPreview;
        this.type = type;
        this.subjectName = subjectName;
        this.topicName = topicName;
        this.difficulty = difficulty;
        this.cognitiveLevel = cognitiveLevel;
        this.grade = grade;
        this.points = points;
        this.isUsedInTest = isUsedInTest;
        this.createdAt = createdAt;
        this.lastModified = lastModified;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContentPreview() {
        return contentPreview;
    }

    public void setContentPreview(String contentPreview) {
        this.contentPreview = contentPreview;
    }

    public Question.QuestionType getType() {
        return type;
    }

    public void setType(Question.QuestionType type) {
        this.type = type;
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

    public Question.Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Question.Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Question.CognitiveLevel getCognitiveLevel() {
        return cognitiveLevel;
    }

    public void setCognitiveLevel(Question.CognitiveLevel cognitiveLevel) {
        this.cognitiveLevel = cognitiveLevel;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Boolean getIsUsedInTest() {
        return isUsedInTest;
    }

    public void setIsUsedInTest(Boolean isUsedInTest) {
        this.isUsedInTest = isUsedInTest;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }
}
