package com.smartlearning.dto;

import java.time.LocalDateTime;

public class StudentSummaryDTO {
    private Long id;
    private String fullName;
    private String studentCode;
    private Integer totalXP;
    private Integer level;
    private Double avgScore;
    private LocalDateTime joinedAt;

    // Constructors
    public StudentSummaryDTO() {
    }

    public StudentSummaryDTO(Long id, String fullName, String studentCode, Integer totalXP,
                            Integer level, Double avgScore, LocalDateTime joinedAt) {
        this.id = id;
        this.fullName = fullName;
        this.studentCode = studentCode;
        this.totalXP = totalXP;
        this.level = level;
        this.avgScore = avgScore;
        this.joinedAt = joinedAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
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

    public Double getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(Double avgScore) {
        this.avgScore = avgScore;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
