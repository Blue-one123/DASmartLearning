package com.smartlearning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateTopicRequest {
    
    @NotBlank(message = "Tên chủ đề không được để trống")
    @Size(max = 100, message = "Tên chủ đề không quá 100 ký tự")
    private String name;
    
    private String description;
    
    @NotNull(message = "ID môn học không được để trống")
    private Long subjectId;
    
    @Size(max = 10, message = "Khối học không quá 10 ký tự")
    private String grade;

    public CreateTopicRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
