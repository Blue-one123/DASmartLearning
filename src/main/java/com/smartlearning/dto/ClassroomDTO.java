package com.smartlearning.dto;

import java.time.LocalDateTime;

public class ClassroomDTO {
    private Long id;
    private String name;
    private String classCode;
    private String grade;
    private String schoolYear;
    private Long teacherId;
    private String teacherName;
    private Integer studentCount;
    private Boolean isActive;
    private LocalDateTime createdAt;

    // Constructors
    public ClassroomDTO() {
    }

    public ClassroomDTO(Long id, String name, String classCode, String grade, String schoolYear,
                       Long teacherId, String teacherName, Integer studentCount, Boolean isActive,
                       LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.classCode = classCode;
        this.grade = grade;
        this.schoolYear = schoolYear;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.studentCount = studentCount;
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

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public Integer getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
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
