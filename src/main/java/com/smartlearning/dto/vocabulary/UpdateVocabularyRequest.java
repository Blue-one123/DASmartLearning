package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing vocabulary entry.
 */
public class UpdateVocabularyRequest {

    @Size(max = 100, message = "Từ vựng không được quá 100 ký tự")
    private String word;

    @Size(max = 100, message = "Phiên âm không được quá 100 ký tự")
    private String phonetic;

    @Size(max = 500, message = "Nghĩa tiếng Việt không được quá 500 ký tự")
    private String meaningVi;

    @Size(max = 500, message = "URL hình ảnh không được quá 500 ký tự")
    private String imageUrl;

    @Size(max = 500, message = "URL audio không được quá 500 ký tự")
    private String audioUrl;

    @Min(value = 1, message = "Độ khó phải từ 1 đến 4")
    @Max(value = 4, message = "Độ khó phải từ 1 đến 4")
    private Integer baseDifficulty;

    @Size(max = 500, message = "Câu ví dụ không được quá 500 ký tự")
    private String exampleSentence;

    @Size(max = 500, message = "Nghĩa câu ví dụ không được quá 500 ký tự")
    private String exampleSentenceVi;

    // Constructors
    public UpdateVocabularyRequest() {}

    public UpdateVocabularyRequest(String word, String phonetic, String meaningVi, 
                                   String imageUrl, String audioUrl, Integer baseDifficulty) {
        this.word = word;
        this.phonetic = phonetic;
        this.meaningVi = meaningVi;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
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

    public Integer getBaseDifficulty() { return baseDifficulty; }
    public void setBaseDifficulty(Integer baseDifficulty) { this.baseDifficulty = baseDifficulty; }

    public String getExampleSentence() { return exampleSentence; }
    public void setExampleSentence(String exampleSentence) { this.exampleSentence = exampleSentence; }

    public String getExampleSentenceVi() { return exampleSentenceVi; }
    public void setExampleSentenceVi(String exampleSentenceVi) { this.exampleSentenceVi = exampleSentenceVi; }
}
