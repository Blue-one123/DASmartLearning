package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Request DTO for creating a review session.
 */
public class CreateReviewSessionRequest {

    private Long levelId;
    private Long topicId;

    @Min(value = 5, message = "Số lượng từ phải từ 5 đến 50")
    @Max(value = 50, message = "Số lượng từ phải từ 5 đến 50")
    private Integer wordCount = 10;

    // Constructors
    public CreateReviewSessionRequest() {}

    public CreateReviewSessionRequest(Long levelId, Long topicId, Integer wordCount) {
        this.levelId = levelId;
        this.topicId = topicId;
        this.wordCount = wordCount != null ? wordCount : 10;
    }

    // Getters and Setters
    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public Integer getWordCount() { return wordCount; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount != null ? wordCount : 10; }
}
