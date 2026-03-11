package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating a new practice template.
 */
public class CreatePracticeTemplateRequest {

    @NotNull(message = "Loại bài tập không được để trống")
    private Long practiceTypeId;

    @NotNull(message = "Cấp độ không được để trống")
    private Long levelId;

    @NotNull(message = "Độ khó tối thiểu không được để trống")
    @Min(value = 1, message = "Độ khó tối thiểu phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó tối thiểu phải từ 1 đến 4")
    private Integer minDifficulty;

    @NotNull(message = "Độ khó tối đa không được để trống")
    @Min(value = 1, message = "Độ khó tối đa phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó tối đa phải từ 1 đến 4")
    private Integer maxDifficulty;

    private String configJson;

    // Constructors
    public CreatePracticeTemplateRequest() {}

    public CreatePracticeTemplateRequest(Long practiceTypeId, Long levelId, 
                                         Integer minDifficulty, Integer maxDifficulty, 
                                         String configJson) {
        this.practiceTypeId = practiceTypeId;
        this.levelId = levelId;
        this.minDifficulty = minDifficulty;
        this.maxDifficulty = maxDifficulty;
        this.configJson = configJson;
    }

    // Getters and Setters
    public Long getPracticeTypeId() { return practiceTypeId; }
    public void setPracticeTypeId(Long practiceTypeId) { this.practiceTypeId = practiceTypeId; }

    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public Integer getMinDifficulty() { return minDifficulty; }
    public void setMinDifficulty(Integer minDifficulty) { this.minDifficulty = minDifficulty; }

    public Integer getMaxDifficulty() { return maxDifficulty; }
    public void setMaxDifficulty(Integer maxDifficulty) { this.maxDifficulty = maxDifficulty; }

    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }
}
