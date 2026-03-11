package com.smartlearning.dto;

import java.util.List;

/**
 * DTO for detailed Short Answer feedback
 * Requirements: 7.2, 7.3
 */
public class ShortAnswerFeedbackDTO {
    
    private Long questionId;
    private String questionContent;
    private String studentAnswer;
    private String modelAnswer;
    private Integer pointsEarned;
    private Integer maxPoints;
    private Double matchPercentage;
    
    // Key points analysis
    private List<KeyPointFeedback> keyPointsFeedback;
    private Integer totalKeyPoints;
    private Integer matchedKeyPointsCount;
    
    // Detailed explanation
    private String correctExplanation;
    private String reasoningSteps;
    private String examples;
    private String formulas;
    private String imageUrl;
    private String scoringRubric;
    
    // Constructors
    public ShortAnswerFeedbackDTO() {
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
    
    public String getStudentAnswer() {
        return studentAnswer;
    }
    
    public void setStudentAnswer(String studentAnswer) {
        this.studentAnswer = studentAnswer;
    }
    
    public String getModelAnswer() {
        return modelAnswer;
    }
    
    public void setModelAnswer(String modelAnswer) {
        this.modelAnswer = modelAnswer;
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
    
    public Double getMatchPercentage() {
        return matchPercentage;
    }
    
    public void setMatchPercentage(Double matchPercentage) {
        this.matchPercentage = matchPercentage;
    }
    
    public List<KeyPointFeedback> getKeyPointsFeedback() {
        return keyPointsFeedback;
    }
    
    public void setKeyPointsFeedback(List<KeyPointFeedback> keyPointsFeedback) {
        this.keyPointsFeedback = keyPointsFeedback;
    }
    
    public Integer getTotalKeyPoints() {
        return totalKeyPoints;
    }
    
    public void setTotalKeyPoints(Integer totalKeyPoints) {
        this.totalKeyPoints = totalKeyPoints;
    }
    
    public Integer getMatchedKeyPointsCount() {
        return matchedKeyPointsCount;
    }
    
    public void setMatchedKeyPointsCount(Integer matchedKeyPointsCount) {
        this.matchedKeyPointsCount = matchedKeyPointsCount;
    }
    
    public String getCorrectExplanation() {
        return correctExplanation;
    }
    
    public void setCorrectExplanation(String correctExplanation) {
        this.correctExplanation = correctExplanation;
    }
    
    public String getReasoningSteps() {
        return reasoningSteps;
    }
    
    public void setReasoningSteps(String reasoningSteps) {
        this.reasoningSteps = reasoningSteps;
    }
    
    public String getExamples() {
        return examples;
    }
    
    public void setExamples(String examples) {
        this.examples = examples;
    }
    
    public String getFormulas() {
        return formulas;
    }
    
    public void setFormulas(String formulas) {
        this.formulas = formulas;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public String getScoringRubric() {
        return scoringRubric;
    }
    
    public void setScoringRubric(String scoringRubric) {
        this.scoringRubric = scoringRubric;
    }
    
    /**
     * Inner class for key point feedback
     */
    public static class KeyPointFeedback {
        private String keyPointContent;
        private boolean matched;
        private Double matchScore;
        private List<String> matchedKeywords;
        private List<String> unmatchedKeywords;
        
        public KeyPointFeedback() {
        }
        
        public KeyPointFeedback(String keyPointContent, boolean matched, Double matchScore,
                               List<String> matchedKeywords, List<String> unmatchedKeywords) {
            this.keyPointContent = keyPointContent;
            this.matched = matched;
            this.matchScore = matchScore;
            this.matchedKeywords = matchedKeywords;
            this.unmatchedKeywords = unmatchedKeywords;
        }
        
        // Getters and Setters
        public String getKeyPointContent() {
            return keyPointContent;
        }
        
        public void setKeyPointContent(String keyPointContent) {
            this.keyPointContent = keyPointContent;
        }
        
        public boolean isMatched() {
            return matched;
        }
        
        public void setMatched(boolean matched) {
            this.matched = matched;
        }
        
        public Double getMatchScore() {
            return matchScore;
        }
        
        public void setMatchScore(Double matchScore) {
            this.matchScore = matchScore;
        }
        
        public List<String> getMatchedKeywords() {
            return matchedKeywords;
        }
        
        public void setMatchedKeywords(List<String> matchedKeywords) {
            this.matchedKeywords = matchedKeywords;
        }
        
        public List<String> getUnmatchedKeywords() {
            return unmatchedKeywords;
        }
        
        public void setUnmatchedKeywords(List<String> unmatchedKeywords) {
            this.unmatchedKeywords = unmatchedKeywords;
        }
    }
}
