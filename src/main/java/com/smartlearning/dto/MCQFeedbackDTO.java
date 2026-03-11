package com.smartlearning.dto;

import java.util.List;

/**
 * DTO for detailed MCQ feedback
 * Requirements: 6.2, 6.3, 6.4
 */
public class MCQFeedbackDTO {
    
    private Long questionId;
    private String questionContent;
    private boolean correct;
    private Integer pointsEarned;
    private Integer maxPoints;
    
    // Selected answer info
    private List<OptionFeedback> selectedOptions;
    
    // Correct answer info
    private List<OptionFeedback> correctOptions;
    
    // All options with explanations
    private List<OptionFeedback> allOptions;
    
    // Detailed explanation
    private String correctExplanation;
    private String imageUrl;
    private String formulas;
    private String examples;
    
    // Constructors
    public MCQFeedbackDTO() {
    }
    
    // Getters and Setters
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }
    
    public String getQuestionContent() {
        return questionContent;
    }
    
    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }
    
    public boolean isCorrect() {
        return correct;
    }
    
    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
    
    public Integer getPointsEarned() {
        return pointsEarned;
    }
    
    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
    
    public Integer getMaxPoints() {
        return maxPoints;
    }
    
    public void setMaxPoints(Integer maxPoints) {
        this.maxPoints = maxPoints;
    }
    
    public List<OptionFeedback> getSelectedOptions() {
        return selectedOptions;
    }
    
    public void setSelectedOptions(List<OptionFeedback> selectedOptions) {
        this.selectedOptions = selectedOptions;
    }
    
    public List<OptionFeedback> getCorrectOptions() {
        return correctOptions;
    }
    
    public void setCorrectOptions(List<OptionFeedback> correctOptions) {
        this.correctOptions = correctOptions;
    }
    
    public List<OptionFeedback> getAllOptions() {
        return allOptions;
    }
    
    public void setAllOptions(List<OptionFeedback> allOptions) {
        this.allOptions = allOptions;
    }
    
    public String getCorrectExplanation() {
        return correctExplanation;
    }
    
    public void setCorrectExplanation(String correctExplanation) {
        this.correctExplanation = correctExplanation;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getFormulas() {
        return formulas;
    }
    
    public void setFormulas(String formulas) {
        this.formulas = formulas;
    }
    
    public String getExamples() {
        return examples;
    }
    
    public void setExamples(String examples) {
        this.examples = examples;
    }
    
    /**
     * Inner class for option feedback
     */
    public static class OptionFeedback {
        private Long optionId;
        private String content;
        private boolean isCorrect;
        private boolean isSelected;
        private String explanation;
        private String imageUrl;
        private Integer order;
        
        public OptionFeedback() {
        }
        
        public OptionFeedback(Long optionId, String content, boolean isCorrect, 
                             boolean isSelected, String explanation, String imageUrl, Integer order) {
            this.optionId = optionId;
            this.content = content;
            this.isCorrect = isCorrect;
            this.isSelected = isSelected;
            this.explanation = explanation;
            this.imageUrl = imageUrl;
            this.order = order;
        }
        
        // Getters and Setters
        public Long getOptionId() {
            return optionId;
        }
        
        public void setOptionId(Long optionId) {
            this.optionId = optionId;
        }
        
        public String getContent() {
            return content;
        }
        
        public void setContent(String content) {
            this.content = content;
        }
        
        public boolean isCorrect() {
            return isCorrect;
        }
        
        public void setCorrect(boolean correct) {
            isCorrect = correct;
        }
        
        public boolean isSelected() {
            return isSelected;
        }
        
        public void setSelected(boolean selected) {
            isSelected = selected;
        }
        
        public String getExplanation() {
            return explanation;
        }
        
        public void setExplanation(String explanation) {
            this.explanation = explanation;
        }
        
        public String getImageUrl() {
            return imageUrl;
        }
        
        public void setImageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
        }
        
        public Integer getOrder() {
            return order;
        }
        
        public void setOrder(Integer order) {
            this.order = order;
        }
    }
}
