package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.VocabularyLevel;
import java.time.LocalDateTime;

/**
 * Response DTO for vocabulary level data.
 */
public class VocabularyLevelDTO {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer orderIndex;
    private Boolean isActive;
    private Integer topicCount;
    private Integer vocabularyCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public VocabularyLevelDTO() {}

    public VocabularyLevelDTO(Long id, String code, String name, String description, 
                              Integer orderIndex, Boolean isActive, Integer topicCount, 
                              Integer vocabularyCount, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.orderIndex = orderIndex;
        this.isActive = isActive;
        this.topicCount = topicCount;
        this.vocabularyCount = vocabularyCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Create DTO from entity with counts.
     */
    public static VocabularyLevelDTO fromEntity(VocabularyLevel level, Integer topicCount, Integer vocabularyCount) {
        VocabularyLevelDTO dto = new VocabularyLevelDTO();
        dto.setId(level.getId());
        dto.setCode(level.getCode());
        dto.setName(level.getName());
        dto.setDescription(level.getDescription());
        dto.setOrderIndex(level.getOrderIndex());
        dto.setIsActive(level.getIsActive());
        dto.setTopicCount(topicCount != null ? topicCount : 0);
        dto.setVocabularyCount(vocabularyCount != null ? vocabularyCount : 0);
        dto.setCreatedAt(level.getCreatedAt());
        dto.setUpdatedAt(level.getUpdatedAt());
        return dto;
    }

    /**
     * Create DTO from entity without counts.
     */
    public static VocabularyLevelDTO fromEntity(VocabularyLevel level) {
        return fromEntity(level, 0, 0);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Integer getTopicCount() { return topicCount; }
    public void setTopicCount(Integer topicCount) { this.topicCount = topicCount; }

    public Integer getVocabularyCount() { return vocabularyCount; }
    public void setVocabularyCount(Integer vocabularyCount) { this.vocabularyCount = vocabularyCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
