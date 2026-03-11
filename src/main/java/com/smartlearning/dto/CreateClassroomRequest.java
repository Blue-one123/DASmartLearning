package com.smartlearning.dto;

import com.smartlearning.validation.SchoolYear;
import com.smartlearning.validation.ValidGrade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateClassroomRequest {
    
    @NotBlank(message = "Tên lớp không được để trống")
    @Size(min = 3, max = 50, message = "Tên lớp phải có từ 3 đến 50 ký tự")
    private String name;
    
    @NotBlank(message = "Khối học không được để trống")
    @ValidGrade
    private String grade;
    
    @NotBlank(message = "Năm học không được để trống")
    @SchoolYear
    private String schoolYear;

    // Constructors
    public CreateClassroomRequest() {
    }

    public CreateClassroomRequest(String name, String grade, String schoolYear) {
        this.name = name;
        this.grade = grade;
        this.schoolYear = schoolYear;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }
}
