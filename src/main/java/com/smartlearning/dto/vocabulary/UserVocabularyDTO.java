package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.MasteryLevel;
import com.smartlearning.entity.UserVocabulary;
import java.time.LocalDate;

/**
 * Response DTO for user vocabulary progress data.
 */
public class UserVocabularyDTO {

    private Long id;
    private Long userId;
    private Long vocabularyId;
    private String word;
    private String meaningVi;
    private String imageUrl;
    private String audioUrl;
    private Integer userDifficulty;
    private LocalDate lastLearnedDate;
    private Integer reviewCount;
    private Integer correctCount;
    private Integer wrongCount;
    private LocalDate nextReviewDate;
    private MasteryLevel masteryLevel;

    // Constructors
    public UserVocabularyDTO() {}

    /**
     * Create DTO from entity.
     */
    public static UserVocabularyDTO fromEntity(UserVocabulary userVocabulary) {
        UserVocabularyDTO dto = new UserVocabularyDTO();
        dto.setId(userVocabulary.getId());
        dto.setUserId(userVocabulary.getUser() != null ? userVocabulary.getUser().getId() : null);
        dto.setVocabularyId(userVocabulary.getVocabulary() != null ? userVocabulary.getVocabulary().getId() : null);
        
        if (userVocabulary.getVocabulary() != null) {
            dto.setWord(userVocabulary.getVocabulary().getWord());
            dto.setMeaningVi(userVocabulary.getVocabulary().getMeaningVi());
            dto.setImageUrl(userVocabulary.getVocabulary().getImageUrl());
            dto.setAudioUrl(userVocabulary.getVocabulary().getAudioUrl());
        }
        
        dto.setUserDifficulty(userVocabulary.getUserDifficulty());
        dto.setLastLearnedDate(userVocabulary.getLastLearnedDate());
        dto.setReviewCount(userVocabulary.getReviewCount());
        dto.setCorrectCount(userVocabulary.getCorrectCount());
        dto.setWrongCount(userVocabulary.getWrongCount());
        dto.setNextReviewDate(userVocabulary.getNextReviewDate());
        dto.setMasteryLevel(userVocabulary.getMasteryLevel());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getVocabularyId() { return vocabularyId; }
    public void setVocabularyId(Long vocabularyId) { this.vocabularyId = vocabularyId; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }

    public String getMeaningVi() { return meaningVi; }
    public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

    public Integer getUserDifficulty() { return userDifficulty; }
    public void setUserDifficulty(Integer userDifficulty) { this.userDifficulty = userDifficulty; }

    public LocalDate getLastLearnedDate() { return lastLearnedDate; }
    public void setLastLearnedDate(LocalDate lastLearnedDate) { this.lastLearnedDate = lastLearnedDate; }

    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }

    public Integer getCorrectCount() { return correctCount; }
    public void setCorrectCount(Integer correctCount) { this.correctCount = correctCount; }

    public Integer getWrongCount() { return wrongCount; }
    public void setWrongCount(Integer wrongCount) { this.wrongCount = wrongCount; }

    public LocalDate getNextReviewDate() { return nextReviewDate; }
    public void setNextReviewDate(LocalDate nextReviewDate) { this.nextReviewDate = nextReviewDate; }

    public MasteryLevel getMasteryLevel() { return masteryLevel; }
    public void setMasteryLevel(MasteryLevel masteryLevel) { this.masteryLevel = masteryLevel; }
}
