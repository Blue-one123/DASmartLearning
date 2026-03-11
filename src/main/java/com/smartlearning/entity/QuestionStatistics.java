package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "question_statistics")
@EntityListeners(AuditingEntityListener.class)
public class QuestionStatistics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "question_id", nullable = false, unique = true)
    private Question question;
    
    @Column(nullable = false)
    private Integer totalAttempts = 0; // Tổng số lần thử
    
    @Column(nullable = false)
    private Integer correctAttempts = 0; // Số lần trả lời đúng
    
    @Column(nullable = false)
    private Integer incorrectAttempts = 0; // Số lần trả lời sai
    
    @Column
    private Double incorrectPercentage; // Tỷ lệ % trả lời sai
    
    @Column
    private LocalDateTime lastAttemptAt; // Lần thử cuối cùng
    
    @LastModifiedDate
    @Column
    private LocalDateTime updatedAt;

    // Constructors
    public QuestionStatistics() {
    }

    public QuestionStatistics(Long id, Question question, Integer totalAttempts, Integer correctAttempts, 
                            Integer incorrectAttempts, Double incorrectPercentage, 
                            LocalDateTime lastAttemptAt, LocalDateTime updatedAt) {
        this.id = id;
        this.question = question;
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

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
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
}
