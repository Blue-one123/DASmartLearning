package com.smartlearning.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teachers")
public class Teacher extends User {
    
    @Column(length = 100)
    private String specialization; // Chuyên môn: Toán, Tiếng Việt, Tiếng Anh
    
    @Column(length = 20)
    private String teacherCode; // Mã giáo viên
    
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL)
    private Set<Classroom> classrooms = new HashSet<>();
    
    @OneToMany(mappedBy = "teacher", cascade = CascadeType.ALL)
    private Set<Test> tests = new HashSet<>();

    // Constructors
    public Teacher() {
        super();
    }

    public Teacher(String specialization, String teacherCode, Set<Classroom> classrooms, Set<Test> tests) {
        this.specialization = specialization;
        this.teacherCode = teacherCode;
        this.classrooms = classrooms;
        this.tests = tests;
    }

    // Getters and Setters
    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getTeacherCode() {
        return teacherCode;
    }

    public void setTeacherCode(String teacherCode) {
        this.teacherCode = teacherCode;
    }

    public Set<Classroom> getClassrooms() {
        return classrooms;
    }

    public void setClassrooms(Set<Classroom> classrooms) {
        this.classrooms = classrooms;
    }

    public Set<Test> getTests() {
        return tests;
    }

    public void setTests(Set<Test> tests) {
        this.tests = tests;
    }
}
