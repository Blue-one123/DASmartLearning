package com.smartlearning.dto;

import java.util.List;

public class StudentProfileDTO {
    private Long id;
    private String fullName;
    private String studentCode;
    private Integer totalXP;
    private Integer level;
    private Integer streak;
    private Double avgScore;
    private List<TestResultDTO> recentTests;
    private List<String> weakTopics;
    private ProgressChartDTO progressChart;

    // Constructors
    public StudentProfileDTO() {
    }

    public StudentProfileDTO(Long id, String fullName, String studentCode, Integer totalXP,
                            Integer level, Integer streak, Double avgScore,
                            List<TestResultDTO> recentTests, List<String> weakTopics,
                            ProgressChartDTO progressChart) {
        this.id = id;
        this.fullName = fullName;
        this.studentCode = studentCode;
        this.totalXP = totalXP;
        this.level = level;
        this.streak = streak;
        this.avgScore = avgScore;
        this.recentTests = recentTests;
        this.weakTopics = weakTopics;
        this.progressChart = progressChart;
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

    public Integer getStreak() {
        return streak;
    }

    public void setStreak(Integer streak) {
        this.streak = streak;
    }

    public Double getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(Double avgScore) {
        this.avgScore = avgScore;
    }

    public List<TestResultDTO> getRecentTests() {
        return recentTests;
    }

    public void setRecentTests(List<TestResultDTO> recentTests) {
        this.recentTests = recentTests;
    }

    public List<String> getWeakTopics() {
        return weakTopics;
    }

    public void setWeakTopics(List<String> weakTopics) {
        this.weakTopics = weakTopics;
    }

    public ProgressChartDTO getProgressChart() {
        return progressChart;
    }

    public void setProgressChart(ProgressChartDTO progressChart) {
        this.progressChart = progressChart;
    }
}
