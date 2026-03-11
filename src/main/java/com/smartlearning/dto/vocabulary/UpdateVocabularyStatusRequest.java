package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.VocabularyStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for updating vocabulary status.
 */
public class UpdateVocabularyStatusRequest {

    @NotNull(message = "Trạng thái không được để trống")
    private VocabularyStatus status;

    // Constructors
    public UpdateVocabularyStatusRequest() {}

    public UpdateVocabularyStatusRequest(VocabularyStatus status) {
        this.status = status;
    }

    // Getters and Setters
    public VocabularyStatus getStatus() { return status; }
    public void setStatus(VocabularyStatus status) { this.status = status; }
}
