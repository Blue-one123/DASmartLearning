package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.VocabularyStatus;

/**
 * Request DTO for filtering vocabulary list.
 */
public class VocabularyFilterRequest {

    private Long levelId;
    private Long topicId;
    private VocabularyStatus status;
    private Integer baseDifficulty;
    private String keyword;  // Search by word or meaning

    // Constructors
    public VocabularyFilterRequest() {}

    public VocabularyFilterRequest(Long levelId, Long topicId, VocabularyStatus status, 
                                   Integer baseDifficulty, String keyword) {
        this.levelId = levelId;
        this.topicId = topicId;
        this.status = status;
        this.baseDifficulty = baseDifficulty;
        this.keyword = keyword;
    }

    // Getters and Setters
    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public VocabularyStatus getStatus() { return status; }
    public void setStatus(VocabularyStatus status) { this.status = status; }

    public Integer getBaseDifficulty() { return baseDifficulty; }
    public void setBaseDifficulty(Integer baseDifficulty) { this.baseDifficulty = baseDifficulty; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
