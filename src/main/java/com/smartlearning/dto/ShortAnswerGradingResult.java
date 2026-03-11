package com.smartlearning.dto;

import java.util.List;

/**
 * Result DTO for auto-grading short answer questions
 * Requirements: 7.4, 7.5
 */
public class ShortAnswerGradingResult {
    
    private Long questionId;
    private String studentAnswer;
    private String modelAnswer;
    private Integer pointsEarned;
    private Integer maxPoints;
    private Double matchPercentage;
    private Integer totalKeyPoints;
    private Integer matchedKeyPointsCount;
    private List<KeyPointMatchResult> keyPointMatches;
    
    // Constructors
    public ShortAnswerGradingResult() {
    }
    
    // Getters and Setters
    public Long getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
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
    
    public List<KeyPointMatchResult> getKeyPointMatches() {
        return keyPointMatches;
    }
    
    public void setKeyPointMatches(List<KeyPointMatchResult> keyPointMatches) {
        this.keyPointMatches = keyPointMatches;
    }
    
    /**
     * Inner class for key point match result
     */
    public static class KeyPointMatchResult {
        private String keyPointContent;
        private boolean matched;
        private Double matchScore;
        private List<String> matchedKeywords;
        private List<String> unmatchedKeywords;
        
        public KeyPointMatchResult() {
        }
        
        public KeyPointMatchResult(String keyPointContent, boolean matched, Double matchScore,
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
