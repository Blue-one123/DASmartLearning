package com.smartlearning.dto;

import com.smartlearning.entity.Question;

import java.time.LocalDateTime;
import java.util.List;

public class QuestionResponseDTO {
    
    private Long id;
    private String content;
    private Question.QuestionType type;
    private Long subjectId;
    private String subjectName;
    private Long topicId;
    private String topicName;
    private Question.Difficulty difficulty;
    private Question.CognitiveLevel cognitiveLevel;
    private String grade;
    private String imageUrl;
    private String audioUrl;
    private Integer points;
    private Boolean isMultiSelect;
    private Boolean isUsedInTest;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime lastModified;
    
    // For MCQ
    private List<QuestionOptionDTO> options;
    
    // For Short Answer
    private String correctAnswer;
    private String expectedAnswer;
    private String explanation;
    
    // Detailed Answer
    private DetailedAnswerDTO detailedAnswer;
    
    // Statistics
    private QuestionStatisticsDTO statistics;

    // Constructors
    public QuestionResponseDTO() {
    }

    public QuestionResponseDTO(Long id, String content, Question.QuestionType type, 
                              Long subjectId, String subjectName, Long topicId, String topicName, 
                              Question.Difficulty difficulty, Question.CognitiveLevel cognitiveLevel, 
                              String grade, String imageUrl, String audioUrl, Integer points, 
                              Boolean isMultiSelect, Boolean isUsedInTest, 
                              Long createdById, String createdByName, 
                              LocalDateTime createdAt, LocalDateTime lastModified, 
                              List<QuestionOptionDTO> options, String correctAnswer, 
                              String explanation, DetailedAnswerDTO detailedAnswer, 
                              QuestionStatisticsDTO statistics) {
        this.id = id;
        this.content = content;
        this.type = type;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.topicId = topicId;
        this.topicName = topicName;
        this.difficulty = difficulty;
        this.cognitiveLevel = cognitiveLevel;
        this.grade = grade;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.points = points;
        this.isMultiSelect = isMultiSelect;
        this.isUsedInTest = isUsedInTest;
        this.createdById = createdById;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
        this.lastModified = lastModified;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.detailedAnswer = detailedAnswer;
        this.statistics = statistics;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Question.QuestionType getType() {
        return type;
    }

    public void setType(Question.QuestionType type) {
        this.type = type;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Boolean getIsMultiSelect() {
        return isMultiSelect;
    }

    public void setIsMultiSelect(Boolean isMultiSelect) {
        this.isMultiSelect = isMultiSelect;
    }

    public Boolean getIsUsedInTest() {
        return isUsedInTest;
    }

    public void setIsUsedInTest(Boolean isUsedInTest) {
        this.isUsedInTest = isUsedInTest;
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

    public List<QuestionOptionDTO> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOptionDTO> options) {
        this.options = options;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public String getExpectedAnswer() {
        return expectedAnswer;
    }

    public void setExpectedAnswer(String expectedAnswer) {
        this.expectedAnswer = expectedAnswer;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public DetailedAnswerDTO getDetailedAnswer() {
        return detailedAnswer;
    }

    public void setDetailedAnswer(DetailedAnswerDTO detailedAnswer) {
        this.detailedAnswer = detailedAnswer;
    }

    public QuestionStatisticsDTO getStatistics() {
        return statistics;
    }

    public void setStatistics(QuestionStatisticsDTO statistics) {
        this.statistics = statistics;
    }
}
