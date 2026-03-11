package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "student_badges")
@EntityListeners(AuditingEntityListener.class)
public class StudentBadge {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne
    @JoinColumn(name = "badge_id", nullable = false)
    private Badge badge;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime earnedAt; // Thời điểm đạt được

    // Constructors
    public StudentBadge() {
    }

    public StudentBadge(Long id, Student student, Badge badge, LocalDateTime earnedAt) {
        this.id = id;
        this.student = student;
        this.badge = badge;
        this.earnedAt = earnedAt;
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

    public Badge getBadge() {
        return badge;
    }

    public void setBadge(Badge badge) {
        this.badge = badge;
    }

    public LocalDateTime getEarnedAt() {
        return earnedAt;
    }

    public void setEarnedAt(LocalDateTime earnedAt) {
        this.earnedAt = earnedAt;
    }
}
