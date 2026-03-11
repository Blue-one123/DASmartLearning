package com.smartlearning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateSubjectRequest {
    
    @NotBlank(message = "Tên môn học không được để trống")
    @Size(max = 50, message = "Tên môn học không quá 50 ký tự")
    private String name;
    
    @Size(max = 20, message = "Mã môn học không quá 20 ký tự")
    private String code;
    
    private String description;
    
    private String icon;

    public CreateSubjectRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
}
