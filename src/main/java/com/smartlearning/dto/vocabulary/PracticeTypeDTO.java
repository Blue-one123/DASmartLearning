package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.PracticeType;
import java.time.LocalDateTime;

/**
 * Response DTO for practice type data.
 */
public class PracticeTypeDTO {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Boolean isActive;
    private Integer templateCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public PracticeTypeDTO() {}

    public PracticeTypeDTO(Long id, String code, String name, String description,
                           Boolean isActive, Integer templateCount,
                           LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.templateCount = templateCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Create DTO from entity.
     */
    public static PracticeTypeDTO fromEntity(PracticeType practiceType) {
        return fromEntity(practiceType, 0);
    }

    /**
     * Create DTO from entity with template count.
     */
    public static PracticeTypeDTO fromEntity(PracticeType practiceType, Integer templateCount) {
        PracticeTypeDTO dto = new PracticeTypeDTO();
        dto.setId(practiceType.getId());
        dto.setCode(practiceType.getCode());
        dto.setName(practiceType.getName());
        dto.setDescription(practiceType.getDescription());
        dto.setIsActive(practiceType.getIsActive());
        dto.setTemplateCount(templateCount != null ? templateCount : 0);
        dto.setCreatedAt(practiceType.getCreatedAt());
        dto.setUpdatedAt(practiceType.getUpdatedAt());
        return dto;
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

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Integer getTemplateCount() { return templateCount; }
    public void setTemplateCount(Integer templateCount) { this.templateCount = templateCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
