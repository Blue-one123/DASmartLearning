package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for getting daily learning words.
 */
public class DailyLearningRequest {

    @NotNull(message = "Cấp độ không được để trống")
    private Long levelId;

    @NotNull(message = "Chủ đề không được để trống")
    private Long topicId;

    @Min(value = 1, message = "Số lượng từ phải từ 1 đến 50")
    @Max(value = 50, message = "Số lượng từ phải từ 1 đến 50")
    private Integer count = 25;

    // Constructors
    public DailyLearningRequest() {}

    public DailyLearningRequest(Long levelId, Long topicId, Integer count) {
        this.levelId = levelId;
        this.topicId = topicId;
        this.count = count != null ? count : 25;
    }

    // Getters and Setters
    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count != null ? count : 25; }
}
