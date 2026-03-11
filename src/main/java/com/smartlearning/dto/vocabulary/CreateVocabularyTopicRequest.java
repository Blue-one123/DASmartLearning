package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new vocabulary topic.
 */
public class CreateVocabularyTopicRequest {

    @NotNull(message = "Cấp độ không được để trống")
    private Long levelId;

    @NotBlank(message = "Tên chủ đề không được để trống")
    @Size(max = 100, message = "Tên chủ đề không được quá 100 ký tự")
    private String name;

    @Size(max = 500, message = "Mô tả không được quá 500 ký tự")
    private String description;

    @Size(max = 500, message = "URL hình ảnh không được quá 500 ký tự")
    private String imageUrl;

    private Integer orderIndex;

    // Constructors
    public CreateVocabularyTopicRequest() {}

    public CreateVocabularyTopicRequest(Long levelId, String name, String description, 
                                        String imageUrl, Integer orderIndex) {
        this.levelId = levelId;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.orderIndex = orderIndex;
    }

    // Getters and Setters
    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
}
