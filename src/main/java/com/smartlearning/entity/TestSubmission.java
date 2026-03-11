package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "test_submissions")
@EntityListeners(AuditingEntityListener.class)
public class TestSubmission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "test_id", nullable = false)
    private Test test;
    
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime startedAt;
    
    private LocalDateTime submittedAt;
    
    private Integer score;
    
    private Integer totalQuestions;
    
    private Integer correctAnswers;
    
    private Integer wrongAnswers;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status;
    
    private Integer timeSpent;
    
    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<StudentAnswer> answers = new ArrayList<>();
    
    public TestSubmission() {
    }
    
    public TestSubmission(Long id, Test test, Student student, LocalDateTime startedAt, 
                         LocalDateTime submittedAt, Integer score, Integer totalQuestions, 
                         Integer correctAnswers, Integer wrongAnswers, SubmissionStatus status, 
                         Integer timeSpent, List<StudentAnswer> answers) {
        this.id = id;
        this.test = test;
        this.student = student;
        this.startedAt = startedAt;
        this.submittedAt = submittedAt;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.status = status;
        this.timeSpent = timeSpent;
        this.answers = answers;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Test getTest() {
        return test;
    }
    
    public void setTest(Test test) {
        this.test = test;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
    }
    
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
    
    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
    
    public Integer getScore() {
        return score;
    }
    
    public void setScore(Integer score) {
        this.score = score;
    }
    
    public Integer getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public Integer getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(Integer correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public Integer getWrongAnswers() {
        return wrongAnswers;
    }
    
    public void setWrongAnswers(Integer wrongAnswers) {
        this.wrongAnswers = wrongAnswers;
    }
    
    public SubmissionStatus getStatus() {
        return status;
    }
    
    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }
    
    public Integer getTimeSpent() {
        return timeSpent;
    }
    
    public void setTimeSpent(Integer timeSpent) {
        this.timeSpent = timeSpent;
    }
    
    public List<StudentAnswer> getAnswers() {
        return answers;
    }
    
    public void setAnswers(List<StudentAnswer> answers) {
        this.answers = answers;
    }
    
    @Override
    public String toString() {
        return "TestSubmission{" +
                "id=" + id +
                ", testId=" + (test != null ? test.getId() : null) +
                ", studentId=" + (student != null ? student.getId() : null) +
                ", status=" + status +
                ", score=" + score +
                ", totalQuestions=" + totalQuestions +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TestSubmission that = (TestSubmission) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    public enum SubmissionStatus {
        IN_PROGRESS,
        SUBMITTED,
        GRADED
    }
}
