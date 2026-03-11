package com.smartlearning.dto.vocabulary;

/**
 * Response DTO for learning progress data.
 */
public class LearningProgressDTO {

    private Long userId;
    private Long levelId;
    private String levelName;
    private Long topicId;
    private String topicName;
    private Integer totalWords;
    private Integer learnedWords;
    private Integer learningWords;
    private Integer reviewingWords;
    private Integer masteredWords;
    private Double progressPercentage;

    // Constructors
    public LearningProgressDTO() {}

    public LearningProgressDTO(Long userId, Long levelId, String levelName, Long topicId, 
                               String topicName, Integer totalWords, Integer learnedWords,
                               Integer learningWords, Integer reviewingWords, Integer masteredWords) {
        this.userId = userId;
        this.levelId = levelId;
        this.levelName = levelName;
        this.topicId = topicId;
        this.topicName = topicName;
        this.totalWords = totalWords;
        this.learnedWords = learnedWords;
        this.learningWords = learningWords;
        this.reviewingWords = reviewingWords;
        this.masteredWords = masteredWords;
        this.progressPercentage = totalWords > 0 
            ? (double) learnedWords / totalWords * 100 
            : 0.0;
    }

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public String getTopicName() { return topicName; }
    public void setTopicName(String topicName) { this.topicName = topicName; }

    public Integer getTotalWords() { return totalWords; }
    public void setTotalWords(Integer totalWords) { 
        this.totalWords = totalWords;
        recalculateProgress();
    }

    public Integer getLearnedWords() { return learnedWords; }
    public void setLearnedWords(Integer learnedWords) { 
        this.learnedWords = learnedWords;
        recalculateProgress();
    }

    public Integer getLearningWords() { return learningWords; }
    public void setLearningWords(Integer learningWords) { this.learningWords = learningWords; }

    public Integer getReviewingWords() { return reviewingWords; }
    public void setReviewingWords(Integer reviewingWords) { this.reviewingWords = reviewingWords; }

    public Integer getMasteredWords() { return masteredWords; }
    public void setMasteredWords(Integer masteredWords) { this.masteredWords = masteredWords; }

    public Double getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(Double progressPercentage) { this.progressPercentage = progressPercentage; }

    private void recalculateProgress() {
        if (totalWords != null && totalWords > 0 && learnedWords != null) {
            this.progressPercentage = (double) learnedWords / totalWords * 100;
        } else {
            this.progressPercentage = 0.0;
        }
    }
}
