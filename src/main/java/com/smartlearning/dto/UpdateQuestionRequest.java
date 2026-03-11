package com.smartlearning.dto;

import com.smartlearning.entity.Question;
import com.smartlearning.validation.ValidGrade;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class UpdateQuestionRequest {
    
    @NotBlank(message = "Nội dung câu hỏi không được để trống")
    private String content;
    
    @NotNull(message = "Loại câu hỏi không được để trống")
    private Question.QuestionType type;
    
    @NotNull(message = "Môn học không được để trống")
    private Long subjectId;
    
    private Long topicId;
    
    @NotNull(message = "Độ khó không được để trống")
    private Question.Difficulty difficulty;
    
    @NotNull(message = "Mức độ tư duy không được để trống")
    private Question.CognitiveLevel cognitiveLevel;
    
    @NotBlank(message = "Khối học không được để trống")
    @ValidGrade
    private String grade;
    
    private String imageUrl;
    
    private String audioUrl;
    
    @NotNull(message = "Điểm số không được để trống")
    private Integer points;
    
    private Boolean isMultiSelect = false;
    
    // For MCQ
    @Valid
    private List<QuestionOptionRequest> options;
    
    // For Short Answer
    private String correctAnswer;
    
    // Expected answer for auto-grading short answer questions
    private String expectedAnswer;
    
    private String explanation;

    // Constructors
    public UpdateQuestionRequest() {
    }

    public UpdateQuestionRequest(String content, Question.QuestionType type, Long subjectId, 
                                Long topicId, Question.Difficulty difficulty, 
                                Question.CognitiveLevel cognitiveLevel, String grade, 
                                String imageUrl, String audioUrl, Integer points, 
                                Boolean isMultiSelect, List<QuestionOptionRequest> options, 
                                String correctAnswer, String explanation) {
        this.content = content;
        this.type = type;
        this.subjectId = subjectId;
        this.topicId = topicId;
        this.difficulty = difficulty;
        this.cognitiveLevel = cognitiveLevel;
        this.grade = grade;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.points = points;
        this.isMultiSelect = isMultiSelect;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
    }

    // Getters and Setters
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

    public Long getTopicId() {
        return topicId;
    }

    public void setTopicId(Long topicId) {
        this.topicId = topicId;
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

    public List<QuestionOptionRequest> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOptionRequest> options) {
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
}
