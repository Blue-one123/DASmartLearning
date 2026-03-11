package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for recording learning progress.
 */
public class RecordLearningRequest {

    @NotNull(message = "ID từ vựng không được để trống")
    private Long vocabularyId;

    @NotNull(message = "Độ khó không được để trống")
    @Min(value = 1, message = "Độ khó phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó phải từ 1 đến 4")
    private Integer userDifficulty;

    // Constructors
    public RecordLearningRequest() {}

    public RecordLearningRequest(Long vocabularyId, Integer userDifficulty) {
        this.vocabularyId = vocabularyId;
        this.userDifficulty = userDifficulty;
    }

    // Getters and Setters
    public Long getVocabularyId() { return vocabularyId; }
    public void setVocabularyId(Long vocabularyId) { this.vocabularyId = vocabularyId; }

    public Integer getUserDifficulty() { return userDifficulty; }
    public void setUserDifficulty(Integer userDifficulty) { this.userDifficulty = userDifficulty; }
}
