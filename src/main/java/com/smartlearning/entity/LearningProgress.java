package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "learning_progress")
@EntityListeners(AuditingEntityListener.class)
public class LearningProgress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    
    @ManyToOne
    @JoinColumn(name = "topic_id")
    private Topic topic;
    
    private Double masteryLevel = 0.0; // Mức độ thành thạo (0-100%)
    
    private Integer totalAttempts = 0; // Tổng số lần làm bài
    
    private Integer correctCount = 0; // Số câu đúng
    
    private Integer wrongCount = 0; // Số câu sai
    
    private Double averageScore = 0.0; // Điểm trung bình
    
    @LastModifiedDate
    private LocalDateTime lastPracticed; // Lần học gần nhất
    
    @Column(columnDefinition = "TEXT")
    private String weakPoints; // Các điểm yếu (JSON hoặc text)
    
    @Column(columnDefinition = "TEXT")
    private String aiRecommendation; // Gợi ý từ AI

    // Constructors
    public LearningProgress() {
    }

    public LearningProgress(Long id, Student student, Subject subject, Topic topic,
                           Double masteryLevel, Integer totalAttempts, Integer correctCount,
                           Integer wrongCount, Double averageScore, LocalDateTime lastPracticed,
                           String weakPoints, String aiRecommendation) {
        this.id = id;
        this.student = student;
        this.subject = subject;
        this.topic = topic;
        this.masteryLevel = masteryLevel;
        this.totalAttempts = totalAttempts;
        this.correctCount = correctCount;
        this.wrongCount = wrongCount;
        this.averageScore = averageScore;
        this.lastPracticed = lastPracticed;
        this.weakPoints = weakPoints;
        this.aiRecommendation = aiRecommendation;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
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

    public Double getMasteryLevel() {
        return masteryLevel;
    }

    public void setMasteryLevel(Double masteryLevel) {
        this.masteryLevel = masteryLevel;
    }

    public Integer getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(Integer totalAttempts) {
        this.totalAttempts = totalAttempts;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public Integer getWrongCount() {
        return wrongCount;
    }

    public void setWrongCount(Integer wrongCount) {
        this.wrongCount = wrongCount;
    }

    public Double getAverageScore() {
        return averageScore;
    }

    public void setAverageScore(Double averageScore) {
        this.averageScore = averageScore;
    }

    public LocalDateTime getLastPracticed() {
        return lastPracticed;
    }

    public void setLastPracticed(LocalDateTime lastPracticed) {
        this.lastPracticed = lastPracticed;
    }

    public String getWeakPoints() {
        return weakPoints;
    }

    public void setWeakPoints(String weakPoints) {
        this.weakPoints = weakPoints;
    }

    public String getAiRecommendation() {
        return aiRecommendation;
    }

    public void setAiRecommendation(String aiRecommendation) {
        this.aiRecommendation = aiRecommendation;
    }
}
