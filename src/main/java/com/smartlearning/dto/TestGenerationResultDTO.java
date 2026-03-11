package com.smartlearning.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO for test generation result
 * Requirements: 9.2, 9.4
 */
public class TestGenerationResultDTO {
    
    private boolean success;
    private String message;
    
    private List<QuestionListItemDTO> selectedQuestions;
    
    private Integer totalQuestionsRequested;
    private Integer totalQuestionsSelected;
    
    /**
     * Actual distribution achieved
     */
    private Map<String, Integer> actualDifficultyDistribution;
    private Map<String, Integer> actualCognitiveLevelDistribution;
    
    /**
     * Statistics about available questions
     */
    private Integer totalAvailableQuestions;
    private Map<String, Integer> availableByDifficulty;
    private Map<String, Integer> availableByCognitiveLevel;
    
    /**
     * Suggestions if not enough questions
     */
    private List<String> suggestions;

    // Constructors
    public TestGenerationResultDTO() {
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<QuestionListItemDTO> getSelectedQuestions() {
        return selectedQuestions;
    }

    public void setSelectedQuestions(List<QuestionListItemDTO> selectedQuestions) {
        this.selectedQuestions = selectedQuestions;
    }

    public Integer getTotalQuestionsRequested() {
        return totalQuestionsRequested;
    }

    public void setTotalQuestionsRequested(Integer totalQuestionsRequested) {
        this.totalQuestionsRequested = totalQuestionsRequested;
    }

    public Integer getTotalQuestionsSelected() {
        return totalQuestionsSelected;
    }

    public void setTotalQuestionsSelected(Integer totalQuestionsSelected) {
        this.totalQuestionsSelected = totalQuestionsSelected;
    }

    public Map<String, Integer> getActualDifficultyDistribution() {
        return actualDifficultyDistribution;
    }

    public void setActualDifficultyDistribution(Map<String, Integer> actualDifficultyDistribution) {
        this.actualDifficultyDistribution = actualDifficultyDistribution;
    }

    public Map<String, Integer> getActualCognitiveLevelDistribution() {
        return actualCognitiveLevelDistribution;
    }

    public void setActualCognitiveLevelDistribution(Map<String, Integer> actualCognitiveLevelDistribution) {
        this.actualCognitiveLevelDistribution = actualCognitiveLevelDistribution;
    }

    public Integer getTotalAvailableQuestions() {
        return totalAvailableQuestions;
    }

    public void setTotalAvailableQuestions(Integer totalAvailableQuestions) {
        this.totalAvailableQuestions = totalAvailableQuestions;
    }

    public Map<String, Integer> getAvailableByDifficulty() {
        return availableByDifficulty;
    }

    public void setAvailableByDifficulty(Map<String, Integer> availableByDifficulty) {
        this.availableByDifficulty = availableByDifficulty;
    }

    public Map<String, Integer> getAvailableByCognitiveLevel() {
        return availableByCognitiveLevel;
    }

    public void setAvailableByCognitiveLevel(Map<String, Integer> availableByCognitiveLevel) {
        this.availableByCognitiveLevel = availableByCognitiveLevel;
    }

    public List<String> getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(List<String> suggestions) {
        this.suggestions = suggestions;
    }
}
