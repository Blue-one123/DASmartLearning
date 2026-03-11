package com.smartlearning.dto;

public class LeaderboardDTO {
    private Integer rank;
    private Long studentId;
    private String fullName;
    private Integer totalXP;
    private Integer level;
    private Integer testsCompleted;
    private String avatar;

    // Constructors
    public LeaderboardDTO() {
    }

    public LeaderboardDTO(Integer rank, Long studentId, String fullName, Integer totalXP,
                         Integer level, Integer testsCompleted, String avatar) {
        this.rank = rank;
        this.studentId = studentId;
        this.fullName = fullName;
        this.totalXP = totalXP;
        this.level = level;
        this.testsCompleted = testsCompleted;
        this.avatar = avatar;
    }

    // Getters and Setters
    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public Integer getTestsCompleted() {
        return testsCompleted;
    }

    public void setTestsCompleted(Integer testsCompleted) {
        this.testsCompleted = testsCompleted;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
