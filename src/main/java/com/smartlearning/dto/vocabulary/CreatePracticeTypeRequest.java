package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new practice type.
 */
public class CreatePracticeTypeRequest {

    @NotBlank(message = "Mã loại bài tập không được để trống")
    @Size(max = 50, message = "Mã loại bài tập không được quá 50 ký tự")
    private String code;

    @NotBlank(message = "Tên loại bài tập không được để trống")
    @Size(max = 100, message = "Tên loại bài tập không được quá 100 ký tự")
    private String name;

    @Size(max = 500, message = "Mô tả không được quá 500 ký tự")
    private String description;

    // Constructors
    public CreatePracticeTypeRequest() {}

    public CreatePracticeTypeRequest(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
