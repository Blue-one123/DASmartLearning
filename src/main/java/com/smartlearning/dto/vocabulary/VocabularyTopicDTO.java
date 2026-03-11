package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.VocabularyTopic;
import java.time.LocalDateTime;

/**
 * Response DTO for vocabulary topic data.
 */
public class VocabularyTopicDTO {

    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private Integer orderIndex;
    private Boolean isActive;
    private Long levelId;
    private String levelCode;
    private String levelName;
    private Integer vocabularyCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public VocabularyTopicDTO() {}

    public VocabularyTopicDTO(Long id, String name, String description, String imageUrl,
                              Integer orderIndex, Boolean isActive, Long levelId, 
                              String levelCode, String levelName, Integer vocabularyCount,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.orderIndex = orderIndex;
        this.isActive = isActive;
        this.levelId = levelId;
        this.levelCode = levelCode;
        this.levelName = levelName;
        this.vocabularyCount = vocabularyCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Create DTO from entity with vocabulary count.
     */
    public static VocabularyTopicDTO fromEntity(VocabularyTopic topic, Integer vocabularyCount) {
        VocabularyTopicDTO dto = new VocabularyTopicDTO();
        dto.setId(topic.getId());
        dto.setName(topic.getName());
        dto.setDescription(topic.getDescription());
        dto.setImageUrl(topic.getImageUrl());
        dto.setOrderIndex(topic.getOrderIndex());
        dto.setIsActive(topic.getIsActive());
        
        if (topic.getLevel() != null) {
            dto.setLevelId(topic.getLevel().getId());
            dto.setLevelCode(topic.getLevel().getCode());
            dto.setLevelName(topic.getLevel().getName());
        }
        
        dto.setVocabularyCount(vocabularyCount != null ? vocabularyCount : 0);
        dto.setCreatedAt(topic.getCreatedAt());
        dto.setUpdatedAt(topic.getUpdatedAt());
        return dto;
    }

    /**
     * Create DTO from entity without vocabulary count.
     */
    public static VocabularyTopicDTO fromEntity(VocabularyTopic topic) {
        return fromEntity(topic, 0);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public String getLevelCode() { return levelCode; }
    public void setLevelCode(String levelCode) { this.levelCode = levelCode; }

    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }

    public Integer getVocabularyCount() { return vocabularyCount; }
    public void setVocabularyCount(Integer vocabularyCount) { this.vocabularyCount = vocabularyCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
