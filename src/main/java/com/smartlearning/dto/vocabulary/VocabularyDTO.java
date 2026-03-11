package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.Vocabulary;
import com.smartlearning.entity.VocabularyStatus;
import java.time.LocalDateTime;

/**
 * Response DTO for vocabulary data.
 */
public class VocabularyDTO {

    private Long id;
    private String word;
    private String phonetic;
    private String meaningVi;
    private String imageUrl;
    private String audioUrl;
    private Long levelId;
    private String levelCode;
    private String levelName;
    private Long topicId;
    private String topicName;
    private Integer baseDifficulty;
    private VocabularyStatus status;
    private String exampleSentence;
    private String exampleSentenceVi;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public VocabularyDTO() {}

    public VocabularyDTO(Long id, String word, String phonetic, String meaningVi,
                         String imageUrl, String audioUrl, Long levelId, String levelCode,
                         String levelName, Long topicId, String topicName, Integer baseDifficulty,
                         VocabularyStatus status, String exampleSentence, String exampleSentenceVi,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.word = word;
        this.phonetic = phonetic;
        this.meaningVi = meaningVi;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.levelId = levelId;
        this.levelCode = levelCode;
        this.levelName = levelName;
        this.topicId = topicId;
        this.topicName = topicName;
        this.baseDifficulty = baseDifficulty;
        this.status = status;
        this.exampleSentence = exampleSentence;
        this.exampleSentenceVi = exampleSentenceVi;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Create DTO from entity.
     */
    public static VocabularyDTO fromEntity(Vocabulary vocabulary) {
        VocabularyDTO dto = new VocabularyDTO();
        dto.setId(vocabulary.getId());
        dto.setWord(vocabulary.getWord());
        dto.setPhonetic(vocabulary.getPhonetic());
        dto.setMeaningVi(vocabulary.getMeaningVi());
        dto.setImageUrl(vocabulary.getImageUrl());
        dto.setAudioUrl(vocabulary.getAudioUrl());
        dto.setBaseDifficulty(vocabulary.getBaseDifficulty());
        dto.setStatus(vocabulary.getStatus());
        dto.setExampleSentence(vocabulary.getExampleSentence());
        dto.setExampleSentenceVi(vocabulary.getExampleSentenceVi());
        dto.setCreatedAt(vocabulary.getCreatedAt());
        dto.setUpdatedAt(vocabulary.getUpdatedAt());

        if (vocabulary.getLevel() != null) {
            dto.setLevelId(vocabulary.getLevel().getId());
            dto.setLevelCode(vocabulary.getLevel().getCode());
            dto.setLevelName(vocabulary.getLevel().getName());
        }

        if (vocabulary.getTopic() != null) {
            dto.setTopicId(vocabulary.getTopic().getId());
            dto.setTopicName(vocabulary.getTopic().getName());
        }

        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }

    public String getPhonetic() { return phonetic; }
    public void setPhonetic(String phonetic) { this.phonetic = phonetic; }

    public String getMeaningVi() { return meaningVi; }
    public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

    public Long getLevelId() { return levelId; }
    public void setLevelId(Long levelId) { this.levelId = levelId; }

    public String getLevelCode() { return levelCode; }
    public void setLevelCode(String levelCode) { this.levelCode = levelCode; }

    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public String getTopicName() { return topicName; }
    public void setTopicName(String topicName) { this.topicName = topicName; }

    public Integer getBaseDifficulty() { return baseDifficulty; }
    public void setBaseDifficulty(Integer baseDifficulty) { this.baseDifficulty = baseDifficulty; }

    public VocabularyStatus getStatus() { return status; }
    public void setStatus(VocabularyStatus status) { this.status = status; }

    public String getExampleSentence() { return exampleSentence; }
    public void setExampleSentence(String exampleSentence) { this.exampleSentence = exampleSentence; }

    public String getExampleSentenceVi() { return exampleSentenceVi; }
    public void setExampleSentenceVi(String exampleSentenceVi) { this.exampleSentenceVi = exampleSentenceVi; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
