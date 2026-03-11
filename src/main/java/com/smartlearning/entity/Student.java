package com.smartlearning.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class Student extends User {
    
    @Column(length = 20)
    private String studentCode; // Mã học sinh
    
    private LocalDate dateOfBirth;
    
    @Column(length = 10)
    private String gender; // Nam/Nữ
    
    @ManyToOne
    @JoinColumn(name = "classroom_id")
    private Classroom classroom;
    
    @ManyToOne
    @JoinColumn(name = "parent_id")
    private Parent parent;
    
    // Gamification
    private Integer totalXP = 0; // Điểm kinh nghiệm
    private Integer level = 1; // Cấp độ
    private Integer streak = 0; // Chuỗi ngày học liên tục
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    private Set<TestSubmission> testSubmissions = new HashSet<>();
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    private Set<LearningProgress> learningProgress = new HashSet<>();
    
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    private Set<StudentBadge> badges = new HashSet<>();

    // Constructors
    public Student() {
        super();
    }

    public Student(String studentCode, LocalDate dateOfBirth, String gender, Classroom classroom,
                   Parent parent, Integer totalXP, Integer level, Integer streak,
                   Set<TestSubmission> testSubmissions, Set<LearningProgress> learningProgress,
                   Set<StudentBadge> badges) {
        this.studentCode = studentCode;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.classroom = classroom;
        this.parent = parent;
        this.totalXP = totalXP;
        this.level = level;
        this.streak = streak;
        this.testSubmissions = testSubmissions;
        this.learningProgress = learningProgress;
        this.badges = badges;
    }

    // Getters and Setters
    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Classroom getClassroom() {
        return classroom;
    }

    public void setClassroom(Classroom classroom) {
        this.classroom = classroom;
    }

    public Parent getParent() {
        return parent;
    }

    public void setParent(Parent parent) {
        this.parent = parent;
    }

    public Integer getTotalXP() {
        return totalXP;
    }

    public void setTotalXP(Integer totalXP) {
        this.totalXP = totalXP;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getStreak() {
        return streak;
    }

    public void setStreak(Integer streak) {
        this.streak = streak;
    }

    public Set<TestSubmission> getTestSubmissions() {
        return testSubmissions;
    }

    public void setTestSubmissions(Set<TestSubmission> testSubmissions) {
        this.testSubmissions = testSubmissions;
    }

    public Set<LearningProgress> getLearningProgress() {
        return learningProgress;
    }

    public void setLearningProgress(Set<LearningProgress> learningProgress) {
        this.learningProgress = learningProgress;
    }

    public Set<StudentBadge> getBadges() {
        return badges;
    }

    public void setBadges(Set<StudentBadge> badges) {
        this.badges = badges;
    }
}
