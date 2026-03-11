package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing vocabulary level.
 */
public class UpdateVocabularyLevelRequest {

    @Size(max = 100, message = "Tên cấp độ không được quá 100 ký tự")
    private String name;

    @Size(max = 500, message = "Mô tả không được quá 500 ký tự")
    private String description;

    private Integer orderIndex;

    // Constructors
    public UpdateVocabularyLevelRequest() {}

    public UpdateVocabularyLevelRequest(String name, String description, Integer orderIndex) {
        this.name = name;
        this.description = description;
        this.orderIndex = orderIndex;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
}
