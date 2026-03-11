package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Request DTO for self-assessment after review.
 */
public class SelfAssessRequest {

    @NotNull(message = "ID từ vựng không được để trống")
    private Long vocabularyId;

    @NotBlank(message = "Đánh giá không được để trống")
    @Pattern(regexp = "^(remembered|unsure|forgot)$", 
             message = "Đánh giá phải là: remembered, unsure, hoặc forgot")
    private String assessment;  // "remembered", "unsure", "forgot"

    // Constructors
    public SelfAssessRequest() {}

    public SelfAssessRequest(Long vocabularyId, String assessment) {
        this.vocabularyId = vocabularyId;
        this.assessment = assessment;
    }

    // Getters and Setters
    public Long getVocabularyId() { return vocabularyId; }
    public void setVocabularyId(Long vocabularyId) { this.vocabularyId = vocabularyId; }

    public String getAssessment() { return assessment; }
    public void setAssessment(String assessment) { this.assessment = assessment; }

    // Helper methods
    public boolean isRemembered() {
        return "remembered".equals(assessment);
    }

    public boolean isUnsure() {
        return "unsure".equals(assessment);
    }

    public boolean isForgot() {
        return "forgot".equals(assessment);
    }
}
