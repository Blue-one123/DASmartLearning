package com.smartlearning.dto;

import java.util.Map;

public class ClassroomStatsDTO {
    private Integer totalStudents;
    private Double avgScore;
    private Integer totalTests;
    private Double completionRate;
    private Map<String, Integer> scoreDistribution;

    // Constructors
    public ClassroomStatsDTO() {
    }

    public ClassroomStatsDTO(Integer totalStudents, Double avgScore, Integer totalTests,
                            Double completionRate, Map<String, Integer> scoreDistribution) {
        this.totalStudents = totalStudents;
        this.avgScore = avgScore;
        this.totalTests = totalTests;
        this.completionRate = completionRate;
        this.scoreDistribution = scoreDistribution;
    }

    // Getters and Setters
    public Integer getTotalStudents() {
        return totalStudents;
    }

    public void setTotalStudents(Integer totalStudents) {
        this.totalStudents = totalStudents;
    }

    public Double getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(Double avgScore) {
        this.avgScore = avgScore;
    }

    public Integer getTotalTests() {
        return totalTests;
    }

    public void setTotalTests(Integer totalTests) {
        this.totalTests = totalTests;
    }

    public Double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(Double completionRate) {
        this.completionRate = completionRate;
    }

    public Map<String, Integer> getScoreDistribution() {
        return scoreDistribution;
    }

    public void setScoreDistribution(Map<String, Integer> scoreDistribution) {
        this.scoreDistribution = scoreDistribution;
    }
}
