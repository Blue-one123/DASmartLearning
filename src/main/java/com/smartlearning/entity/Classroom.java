package com.smartlearning.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "classrooms")
@EntityListeners(AuditingEntityListener.class)
public class Classroom {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 50)
    private String name; // Ví dụ: 4A, 5B
    
    @Column(nullable = false, unique = true, length = 20)
    private String classCode; // Mã lớp để học sinh tham gia
    
    @Column(length = 10)
    private String grade; // Khối: 1, 2, 3, 4, 5
    
    @Column(length = 20)
    private String schoolYear; // Năm học: 2024-2025
    
    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;
    
    @OneToMany(mappedBy = "classroom", cascade = CascadeType.ALL)
    private Set<Student> students = new HashSet<>();
    
    @OneToMany(mappedBy = "classroom", cascade = CascadeType.ALL)
    private Set<Test> tests = new HashSet<>();
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Constructors
    public Classroom() {
    }

    public Classroom(Long id, String name, String classCode, String grade, String schoolYear,
                     Teacher teacher, Set<Student> students, Set<Test> tests, 
                     Boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.classCode = classCode;
        this.grade = grade;
        this.schoolYear = schoolYear;
        this.teacher = teacher;
        this.students = students;
        this.tests = tests;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    public Set<Student> getStudents() {
        return students;
    }

    public void setStudents(Set<Student> students) {
        this.students = students;
    }

    public Set<Test> getTests() {
        return tests;
    }

    public void setTests(Set<Test> tests) {
        this.tests = tests;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
