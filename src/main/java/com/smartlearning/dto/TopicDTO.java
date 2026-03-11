package com.smartlearning.dto;

public class TopicDTO {
    private Long id;
    private String name;
    private String description;
    private String grade;
    private Long subjectId;
    private String subjectName;

    public TopicDTO() {}

    public TopicDTO(Long id, String name, String description, String grade, Long subjectId, String subjectName) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.grade = grade;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
}
