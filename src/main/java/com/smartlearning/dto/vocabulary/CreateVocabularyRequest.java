package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new vocabulary entry.
 */
public class CreateVocabularyRequest {

    @NotBlank(message = "Từ vựng không được để trống")
    @Size(max = 100, message = "Từ vựng không được quá 100 ký tự")
    private String word;

    @Size(max = 100, message = "Phiên âm không được quá 100 ký tự")
    private String phonetic;

    @NotBlank(message = "Nghĩa tiếng Việt không được để trống")
    @Size(max = 500, message = "Nghĩa tiếng Việt không được quá 500 ký tự")
    private String meaningVi;

    @Size(max = 500, message = "URL hình ảnh không được quá 500 ký tự")
    private String imageUrl;

    @Size(max = 500, message = "URL audio không được quá 500 ký tự")
    private String audioUrl;

    @NotNull(message = "Cấp độ không được để trống")
    private Long levelId;

    @NotNull(message = "Chủ đề không được để trống")
    private Long topicId;

    @Min(value = 1, message = "Độ khó phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó phải từ 1 đến 4")
    private Integer baseDifficulty = 2;

    @Size(max = 500, message = "Câu ví dụ không được quá 500 ký tự")
    private String exampleSentence;

    @Size(max = 500, message = "Nghĩa câu ví dụ không được quá 500 ký tự")
    private String exampleSentenceVi;

    // Constructors
    public CreateVocabularyRequest() {}

    public CreateVocabularyRequest(String word, String phonetic, String meaningVi, 
                                   String imageUrl, String audioUrl, Long levelId, 
                                   Long topicId, Integer baseDifficulty) {
        this.word = word;
        this.phonetic = phonetic;
        this.meaningVi = meaningVi;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.levelId = levelId;
        this.topicId = topicId;
        this.baseDifficulty = baseDifficulty;
    }

    // Getters and Setters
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

    public Long getTopicId() { return topicId; }
    public void setTopicId(Long topicId) { this.topicId = topicId; }

    public Integer getBaseDifficulty() { return baseDifficulty; }
    public void setBaseDifficulty(Integer baseDifficulty) { this.baseDifficulty = baseDifficulty; }

    public String getExampleSentence() { return exampleSentence; }
    public void setExampleSentence(String exampleSentence) { this.exampleSentence = exampleSentence; }

    public String getExampleSentenceVi() { return exampleSentenceVi; }
    public void setExampleSentenceVi(String exampleSentenceVi) { this.exampleSentenceVi = exampleSentenceVi; }
}
