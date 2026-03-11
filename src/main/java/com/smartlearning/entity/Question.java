package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "questions")
@EntityListeners(AuditingEntityListener.class)
public class Question {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuestionType type;
    
    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    
    @ManyToOne
    @JoinColumn(name = "topic_id")
    private Topic topic;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;
    
    @Column(length = 10)
    private String grade;
    
    private String imageUrl;
    
    private String audioUrl;
    
    @Column(nullable = false)
    private Integer points = 1;
    
    @ManyToOne
    @JoinColumn(name = "created_by")
    private Teacher createdBy;
    
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<QuestionOption> options = new HashSet<>();
    
    @Column(columnDefinition = "TEXT")
    private String correctAnswer;
    
    @Column(columnDefinition = "TEXT")
    private String expectedAnswer;
    
    @Column(columnDefinition = "TEXT")
    private String explanation;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private CognitiveLevel cognitiveLevel;
    
    @Column
    private Boolean isMultiSelect = false;
    
    @Column
    private Boolean isUsedInTest = false;
    
    @Column
    private LocalDateTime lastModified;
    
    @OneToOne(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private DetailedAnswer detailedAnswer;
    
    @OneToOne(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private QuestionStatistics statistics;
    
    // Constructors
    public Question() {
    }
    
    public Question(Long id, String content, QuestionType type, Subject subject, Topic topic, 
                   Difficulty difficulty, String grade, String imageUrl, String audioUrl, 
                   Integer points, Teacher createdBy, Set<QuestionOption> options, 
                   String correctAnswer, String explanation, LocalDateTime createdAt, 
                   CognitiveLevel cognitiveLevel, Boolean isMultiSelect, Boolean isUsedInTest, 
                   LocalDateTime lastModified, DetailedAnswer detailedAnswer, QuestionStatistics statistics) {
        this.id = id;
        this.content = content;
        this.type = type;
        this.subject = subject;
        this.topic = topic;
        this.difficulty = difficulty;
        this.grade = grade;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.points = points;
        this.createdBy = createdBy;
        this.options = options;
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.createdAt = createdAt;
        this.cognitiveLevel = cognitiveLevel;
        this.isMultiSelect = isMultiSelect;
        this.isUsedInTest = isUsedInTest;
        this.lastModified = lastModified;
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
    
    public QuestionType getType() {
        return type;
    }
    
    public void setType(QuestionType type) {
        this.type = type;
    }
    
    public Subject getSubject() {
        return subject;
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
    }
    
    public Topic getTopic() {
        return topic;
    }
    
    public void setTopic(Topic topic) {
        this.topic = topic;
    }
    
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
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
    
    public Teacher getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(Teacher createdBy) {
        this.createdBy = createdBy;
    }
    
    public Set<QuestionOption> getOptions() {
        return options;
    }
    
    public void setOptions(Set<QuestionOption> options) {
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
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public CognitiveLevel getCognitiveLevel() {
        return cognitiveLevel;
    }
    
    public void setCognitiveLevel(CognitiveLevel cognitiveLevel) {
        this.cognitiveLevel = cognitiveLevel;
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
    
    public LocalDateTime getLastModified() {
        return lastModified;
    }
    
    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }
    
    public DetailedAnswer getDetailedAnswer() {
        return detailedAnswer;
    }
    
    public void setDetailedAnswer(DetailedAnswer detailedAnswer) {
        this.detailedAnswer = detailedAnswer;
    }
    
    public QuestionStatistics getStatistics() {
        return statistics;
    }
    
    public void setStatistics(QuestionStatistics statistics) {
        this.statistics = statistics;
    }
    
    // toString (excluding circular references)
    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", content='" + content + '\'' +
                ", type=" + type +
                ", difficulty=" + difficulty +
                ", grade='" + grade + '\'' +
                ", points=" + points +
                ", cognitiveLevel=" + cognitiveLevel +
                ", isMultiSelect=" + isMultiSelect +
                ", isUsedInTest=" + isUsedInTest +
                '}';
    }
    
    // equals and hashCode (excluding circular references)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return Objects.equals(id, question.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    // Enums
    public enum QuestionType {
        MULTIPLE_CHOICE,
        TRUE_FALSE,
        SHORT_ANSWER,
        FILL_BLANK,
        MATCHING,
        DRAG_DROP
    }
    
    public enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }
    
    public enum CognitiveLevel {
        REMEMBER,
        UNDERSTAND,
        APPLY,
        ANALYZE
    }
}
