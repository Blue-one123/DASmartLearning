package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "detailed_answers")
@EntityListeners(AuditingEntityListener.class)
public class DetailedAnswer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "question_id", nullable = false, unique = true)
    private Question question;
    
    @Column(columnDefinition = "TEXT")
    private String correctExplanation;
    
    @Column(columnDefinition = "TEXT")
    private String incorrectExplanations;
    
    @Column(columnDefinition = "TEXT")
    private String keyPoints;
    
    @Column(columnDefinition = "TEXT")
    private String reasoningSteps;
    
    @Column(columnDefinition = "TEXT")
    private String examples;
    
    @Column(columnDefinition = "TEXT")
    private String formulas;
    
    @Column(columnDefinition = "TEXT")
    private String scoringRubric;
    
    @Column
    private String imageUrl;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column
    private LocalDateTime updatedAt;
    
    public DetailedAnswer() {
    }
    
    public DetailedAnswer(Long id, Question question, String correctExplanation, String incorrectExplanations, String keyPoints, String reasoningSteps, String examples, String formulas, String scoringRubric, String imageUrl, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.question = question;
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
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Question getQuestion() {
        return question;
    }
    
    public void setQuestion(Question question) {
        this.question = question;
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
    
    @Override
    public String toString() {
        return "DetailedAnswer{" +
                "id=" + id +
                ", questionId=" + (question != null ? question.getId() : null) +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DetailedAnswer that = (DetailedAnswer) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
