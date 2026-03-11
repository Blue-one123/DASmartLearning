package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.PracticeTemplate;
import java.time.LocalDateTime;

/**
 * Response DTO for practice template data.
 */
public class PracticeTemplateDTO {

    private Long id;
    private Long practiceTypeId;
    private String practiceTypeCode;
    private String practiceTypeName;
    private Long levelId;
    private String levelCode;
    private String levelName;
    private Integer minDifficulty;
    private Integer maxDifficulty;
    private String configJson;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public PracticeTemplateDTO() {}

    /**
     * Create DTO from entity.
     */
    public static PracticeTemplateDTO fromEntity(PracticeTemplate template) {
        PracticeTemplateDTO dto = new PracticeTemplateDTO();
        dto.setId(template.getId());
        dto.setMinDifficulty(template.getMinDifficulty());
        dto.setMaxDifficulty(template.getMaxDifficulty());
        dto.setConfigJson(template.getConfigJson());
        dto.setIsActive(template.getIsActive());
        dto.setCreatedAt(template.getCreatedAt());
        dto.setUpdatedAt(template.getUpdatedAt());

        if (template.getPracticeType() != null) {
            dto.setPracticeTypeId(template.getPracticeType().getId());
            dto.setPracticeTypeCode(template.getPracticeType().getCode());
            dto.setPracticeTypeName(template.getPracticeType().getName());
        }

        if (template.getLevel() != null) {
            dto.setLevelId(template.getLevel().getId());
            dto.setLevelCode(template.getLevel().getCode());
            dto.setLevelName(template.getLevel().getName());
        }

        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPracticeTypeId() { return practiceTypeId; }
    public void setPracticeTypeId(Long practiceTypeId) { this.practiceTypeId = practiceTypeId; }

    public String getPracticeTypeCode() { return practiceTypeCode; }
    public void setPracticeTypeCode(String practiceTypeCode) { this.practiceTypeCode = practiceTypeCode; }

    public String getPracticeTypeName() { return practiceTypeName; }
    public void setPracticeTypeName(String practiceTypeName) { this.practiceTypeName = practiceTypeName; }

    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public String getLevelCode() { return levelCode; }
    public void setLevelCode(String levelCode) { this.levelCode = levelCode; }

    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }

    public Integer getMinDifficulty() { return minDifficulty; }
    public void setMinDifficulty(Integer minDifficulty) { this.minDifficulty = minDifficulty; }

    public Integer getMaxDifficulty() { return maxDifficulty; }
    public void setMaxDifficulty(Integer maxDifficulty) { this.maxDifficulty = maxDifficulty; }

    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
