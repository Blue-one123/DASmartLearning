package com.smartlearning.dto;

import java.util.List;

public class ProgressChartDTO {
    private List<String> labels;
    private List<Double> scores;
    private String period;

    // Constructors
    public ProgressChartDTO() {
    }

    public ProgressChartDTO(List<String> labels, List<Double> scores, String period) {
        this.labels = labels;
        this.scores = scores;
        this.period = period;
    }

    // Getters and Setters
    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<Double> getScores() {
        return scores;
    }

    public void setScores(List<Double> scores) {
        this.scores = scores;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }
}
