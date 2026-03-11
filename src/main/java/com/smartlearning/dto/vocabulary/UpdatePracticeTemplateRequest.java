package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Request DTO for updating an existing practice template.
 */
public class UpdatePracticeTemplateRequest {

    @Min(value = 1, message = "Độ khó tối thiểu phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó tối thiểu phải từ 1 đến 4")
    private Integer minDifficulty;

    @Min(value = 1, message = "Độ khó tối đa phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó tối đa phải từ 1 đến 4")
    private Integer maxDifficulty;

    private String configJson;

    private Boolean isActive;

    // Constructors
    public UpdatePracticeTemplateRequest() {}

    public UpdatePracticeTemplateRequest(Integer minDifficulty, Integer maxDifficulty, 
                                         String configJson, Boolean isActive) {
        this.minDifficulty = minDifficulty;
        this.maxDifficulty = maxDifficulty;
        this.configJson = configJson;
        this.isActive = isActive;
    }

    // Getters and Setters
    public Integer getMinDifficulty() { return minDifficulty; }
    public void setMinDifficulty(Integer minDifficulty) { this.minDifficulty = minDifficulty; }

    public Integer getMaxDifficulty() { return maxDifficulty; }
    public void setMaxDifficulty(Integer maxDifficulty) { this.maxDifficulty = maxDifficulty; }

    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
