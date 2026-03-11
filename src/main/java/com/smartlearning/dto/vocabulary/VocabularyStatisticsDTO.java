package com.smartlearning.dto.vocabulary;

import java.util.List;
import java.util.Map;

/**
 * Response DTO for vocabulary statistics.
 * Requirements: 18.1, 18.2, 18.3, 18.4, 18.5
 */
public class VocabularyStatisticsDTO {

    // Frontend expects these field names
    private Long totalWords;
    private Long draftCount;
    private Long reviewCount;
    private Long activeCount;
    private Long archivedCount;
    private Long totalLearners;
    private Long totalReviews;
    private Double averageCorrectRate;
    private Map<String, Long> vocabularyByLevel;
    private Map<String, Long> vocabularyByStatus;
    private List<DifficultWordDTO> mostDifficultWords;
    private List<TopicStatDTO> topicStats;

    // Constructors
    public VocabularyStatisticsDTO() {}

    // Getters and Setters
    public Long getTotalWords() { return totalWords; }
    public void setTotalWords(Long totalWords) { this.totalWords = totalWords; }

    public Long getDraftCount() { return draftCount; }
    public void setDraftCount(Long draftCount) { this.draftCount = draftCount; }

    public Long getReviewCount() { return reviewCount; }
    public void setReviewCount(Long reviewCount) { this.reviewCount = reviewCount; }

    public Long getActiveCount() { return activeCount; }
    public void setActiveCount(Long activeCount) { this.activeCount = activeCount; }

    public Long getArchivedCount() { return archivedCount; }
    public void setArchivedCount(Long archivedCount) { this.archivedCount = archivedCount; }

    public Long getTotalLearners() { return totalLearners; }
    public void setTotalLearners(Long totalLearners) { this.totalLearners = totalLearners; }

    public Long getTotalReviews() { return totalReviews; }
    public void setTotalReviews(Long totalReviews) { this.totalReviews = totalReviews; }

    public Double getAverageCorrectRate() { return averageCorrectRate; }
    public void setAverageCorrectRate(Double averageCorrectRate) { this.averageCorrectRate = averageCorrectRate; }

    public Map<String, Long> getVocabularyByLevel() { return vocabularyByLevel; }
    public void setVocabularyByLevel(Map<String, Long> vocabularyByLevel) { this.vocabularyByLevel = vocabularyByLevel; }

    public Map<String, Long> getVocabularyByStatus() { return vocabularyByStatus; }
    public void setVocabularyByStatus(Map<String, Long> vocabularyByStatus) { this.vocabularyByStatus = vocabularyByStatus; }

    public List<DifficultWordDTO> getMostDifficultWords() { return mostDifficultWords; }
    public void setMostDifficultWords(List<DifficultWordDTO> mostDifficultWords) { this.mostDifficultWords = mostDifficultWords; }

    public List<TopicStatDTO> getTopicStats() { return topicStats; }
    public void setTopicStats(List<TopicStatDTO> topicStats) { this.topicStats = topicStats; }

    /**
     * DTO for difficult word statistics.
     */
    public static class DifficultWordDTO {
        private Long vocabularyId;
        private String word;
        private String meaningVi;
        private String levelName;
        private String topicName;
        private Long wrongCount;
        private Long totalAttempts;  // Frontend expects this name
        private Double wrongRate;

        public DifficultWordDTO() {}

        public DifficultWordDTO(Long vocabularyId, String word, String meaningVi, 
                               String levelName, String topicName,
                               Long wrongCount, Long totalAttempts) {
            this.vocabularyId = vocabularyId;
            this.word = word;
            this.meaningVi = meaningVi;
            this.levelName = levelName;
            this.topicName = topicName;
            this.wrongCount = wrongCount;
            this.totalAttempts = totalAttempts;
            this.wrongRate = totalAttempts > 0 ? (double) wrongCount / totalAttempts * 100 : 0.0;
        }

        // Getters and Setters
        public Long getVocabularyId() { return vocabularyId; }
        public void setVocabularyId(Long vocabularyId) { this.vocabularyId = vocabularyId; }

        public String getWord() { return word; }
        public void setWord(String word) { this.word = word; }

        public String getMeaningVi() { return meaningVi; }
        public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }

        public String getLevelName() { return levelName; }
        public void setLevelName(String levelName) { this.levelName = levelName; }

        public String getTopicName() { return topicName; }
        public void setTopicName(String topicName) { this.topicName = topicName; }

        public Long getWrongCount() { return wrongCount; }
        public void setWrongCount(Long wrongCount) { this.wrongCount = wrongCount; }

        public Long getTotalAttempts() { return totalAttempts; }
        public void setTotalAttempts(Long totalAttempts) { this.totalAttempts = totalAttempts; }

        public Double getWrongRate() { return wrongRate; }
        public void setWrongRate(Double wrongRate) { this.wrongRate = wrongRate; }
    }

    /**
     * DTO for topic statistics.
     */
    public static class TopicStatDTO {
        private Long topicId;
        private String topicName;
        private String levelName;
        private Long totalWords;  // Frontend expects this
        private Long learnedWords;  // Frontend expects this
        private Long totalLearners;
        private Long totalReviews;
        private Double averageWrongRate;
        private Double averageDifficulty;

        public TopicStatDTO() {}

        // Getters and Setters
        public Long getTopicId() { return topicId; }
        public void setTopicId(Long topicId) { this.topicId = topicId; }

        public String getTopicName() { return topicName; }
        public void setTopicName(String topicName) { this.topicName = topicName; }

        public String getLevelName() { return levelName; }
        public void setLevelName(String levelName) { this.levelName = levelName; }

        public Long getTotalWords() { return totalWords; }
        public void setTotalWords(Long totalWords) { this.totalWords = totalWords; }

        public Long getLearnedWords() { return learnedWords; }
        public void setLearnedWords(Long learnedWords) { this.learnedWords = learnedWords; }

        public Long getTotalLearners() { return totalLearners; }
        public void setTotalLearners(Long totalLearners) { this.totalLearners = totalLearners; }

        public Long getTotalReviews() { return totalReviews; }
        public void setTotalReviews(Long totalReviews) { this.totalReviews = totalReviews; }

        public Double getAverageWrongRate() { return averageWrongRate; }
        public void setAverageWrongRate(Double averageWrongRate) { this.averageWrongRate = averageWrongRate; }

        public Double getAverageDifficulty() { return averageDifficulty; }
        public void setAverageDifficulty(Double averageDifficulty) { this.averageDifficulty = averageDifficulty; }
    }
}
