package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new vocabulary level.
 */
public class CreateVocabularyLevelRequest {

    @NotBlank(message = "Mã cấp độ không được để trống")
    @Size(max = 20, message = "Mã cấp độ không được quá 20 ký tự")
    private String code;

    @NotBlank(message = "Tên cấp độ không được để trống")
    @Size(max = 100, message = "Tên cấp độ không được quá 100 ký tự")
    private String name;

    @Size(max = 500, message = "Mô tả không được quá 500 ký tự")
    private String description;

    private Integer orderIndex;

    // Constructors
    public CreateVocabularyLevelRequest() {}

    public CreateVocabularyLevelRequest(String code, String name, String description, Integer orderIndex) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.orderIndex = orderIndex;
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
}
