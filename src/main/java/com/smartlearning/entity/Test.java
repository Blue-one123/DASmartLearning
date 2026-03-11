package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "tests")
@EntityListeners(AuditingEntityListener.class)
public class Test {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title; // Tiêu đề bài kiểm tra
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    
    @ManyToOne
    @JoinColumn(name = "classroom_id")
    private Classroom classroom;
    
    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;
    
    @Column(length = 10)
    private String grade; // Khối: 1, 2, 3, 4, 5
    
    private Integer duration; // Thời gian làm bài (phút)
    
    private Integer totalPoints; // Tổng điểm
    
    private LocalDateTime startTime; // Thời gian bắt đầu
    
    private LocalDateTime endTime; // Thời gian kết thúc
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TestStatus status;
    
    @Column(nullable = false)
    private Boolean isAIGenerated = false; // Đề do AI tạo hay thủ công
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "test_questions",
        joinColumns = @JoinColumn(name = "test_id"),
        inverseJoinColumns = @JoinColumn(name = "question_id")
    )
    private Set<Question> questions = new HashSet<>();
    
    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL)
    private Set<TestSubmission> submissions = new HashSet<>();
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    public enum TestStatus {
        DRAFT,      // Nháp
        PUBLISHED,  // Đã phát hành
        ONGOING,    // Đang diễn ra
        COMPLETED,  // Đã kết thúc
        ARCHIVED    // Lưu trữ
    }

    // Constructors
    public Test() {
    }

    public Test(Long id, String title, String description, Subject subject, Classroom classroom,
                Teacher teacher, String grade, Integer duration, Integer totalPoints,
                LocalDateTime startTime, LocalDateTime endTime, TestStatus status,
                Boolean isAIGenerated, Set<Question> questions, Set<TestSubmission> submissions,
                LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.classroom = classroom;
        this.teacher = teacher;
        this.grade = grade;
        this.duration = duration;
        this.totalPoints = totalPoints;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.isAIGenerated = isAIGenerated;
        this.questions = questions;
        this.submissions = submissions;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public Classroom getClassroom() {
        return classroom;
    }

    public void setClassroom(Classroom classroom) {
        this.classroom = classroom;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public TestStatus getStatus() {
        return status;
    }

    public void setStatus(TestStatus status) {
        this.status = status;
    }

    public Boolean getIsAIGenerated() {
        return isAIGenerated;
    }

    public void setIsAIGenerated(Boolean isAIGenerated) {
        this.isAIGenerated = isAIGenerated;
    }

    public Set<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(Set<Question> questions) {
        this.questions = questions;
    }

    public Set<TestSubmission> getSubmissions() {
        return submissions;
    }

    public void setSubmissions(Set<TestSubmission> submissions) {
        this.submissions = submissions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
