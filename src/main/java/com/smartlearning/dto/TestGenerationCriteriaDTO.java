package com.smartlearning.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * DTO for test generation criteria
 * Requirements: 9.1
 */
public class TestGenerationCriteriaDTO {
    
    @NotNull(message = "Môn học là bắt buộc")
    private Long subjectId;
    
    private List<Long> topicIds; // Optional: specific topics
    
    @NotNull(message = "Số lượng câu hỏi là bắt buộc")
    @Min(value = 1, message = "Số lượng câu hỏi phải lớn hơn 0")
    private Integer totalQuestions;
    
    /**
     * Phân bổ độ khó theo tỷ lệ phần trăm
     * Key: EASY, MEDIUM, HARD
     * Value: percentage (0-100)
     * Tổng phải bằng 100
     */
    private Map<String, Integer> difficultyDistribution;
    
    /**
     * Phân bổ mức độ tư duy theo tỷ lệ phần trăm
     * Key: REMEMBER, UNDERSTAND, APPLY, ANALYZE
     * Value: percentage (0-100)
     * Tổng phải bằng 100
     */
    private Map<String, Integer> cognitiveLevelDistribution;
    
    private String grade; // Optional: filter by grade
    
    private Long teacherId; // Optional: filter by teacher
    
    private Boolean excludeUsedQuestions = true; // Default: exclude questions already used in tests

    // Constructors
    public TestGenerationCriteriaDTO() {
    }

    public TestGenerationCriteriaDTO(Long subjectId, List<Long> topicIds, Integer totalQuestions,
                                     Map<String, Integer> difficultyDistribution,
                                     Map<String, Integer> cognitiveLevelDistribution,
                                     String grade, Long teacherId, Boolean excludeUsedQuestions) {
        this.subjectId = subjectId;
        this.topicIds = topicIds;
        this.totalQuestions = totalQuestions;
        this.difficultyDistribution = difficultyDistribution;
        this.cognitiveLevelDistribution = cognitiveLevelDistribution;
        this.grade = grade;
        this.teacherId = teacherId;
        this.excludeUsedQuestions = excludeUsedQuestions;
    }

    // Getters and Setters
    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public List<Long> getTopicIds() {
        return topicIds;
    }

    public void setTopicIds(List<Long> topicIds) {
        this.topicIds = topicIds;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Map<String, Integer> getDifficultyDistribution() {
        return difficultyDistribution;
    }

    public void setDifficultyDistribution(Map<String, Integer> difficultyDistribution) {
        this.difficultyDistribution = difficultyDistribution;
    }

    public Map<String, Integer> getCognitiveLevelDistribution() {
        return cognitiveLevelDistribution;
    }

    public void setCognitiveLevelDistribution(Map<String, Integer> cognitiveLevelDistribution) {
        this.cognitiveLevelDistribution = cognitiveLevelDistribution;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public Boolean getExcludeUsedQuestions() {
        return excludeUsedQuestions;
    }

    public void setExcludeUsedQuestions(Boolean excludeUsedQuestions) {
        this.excludeUsedQuestions = excludeUsedQuestions;
    }
}
