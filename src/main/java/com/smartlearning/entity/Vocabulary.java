package com.smartlearning.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a vocabulary entry.
 * Contains word, phonetic, meaning, image, audio, and difficulty information.
 */
@Entity
@Table(name = "vocabularies",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_word_topic_level",
           columnNames = {"word", "topic_id", "level_id"}
       ))
public class Vocabulary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String word;

    @Column(length = 100)
    private String phonetic;

    @Column(name = "meaning_vi", nullable = false, length = 500)
    private String meaningVi;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id", nullable = false)
    private VocabularyLevel level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private VocabularyTopic topic;

    @Column(name = "base_difficulty", nullable = false)
    private Integer baseDifficulty = 2;  // 1-4

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VocabularyStatus status = VocabularyStatus.DRAFT;

    @Column(name = "example_sentence", length = 500)
    private String exampleSentence;

    @Column(name = "example_sentence_vi", length = 500)
    private String exampleSentenceVi;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "vocabulary", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserVocabulary> userVocabularies = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (baseDifficulty == null) baseDifficulty = 2;
        if (status == null) status = VocabularyStatus.DRAFT;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public Vocabulary() {}

    public Vocabulary(String word, String phonetic, String meaningVi, String imageUrl, 
                      String audioUrl, VocabularyLevel level, VocabularyTopic topic, 
                      Integer baseDifficulty) {
        this.word = word;
        this.phonetic = phonetic;
        this.meaningVi = meaningVi;
        this.imageUrl = imageUrl;
        this.audioUrl = audioUrl;
        this.level = level;
        this.topic = topic;
        this.baseDifficulty = baseDifficulty;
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

    public VocabularyLevel getLevel() { return level; }
    public void setLevel(VocabularyLevel level) { this.level = level; }

    public VocabularyTopic getTopic() { return topic; }
    public void setTopic(VocabularyTopic topic) { this.topic = topic; }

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

    public List<UserVocabulary> getUserVocabularies() { return userVocabularies; }
    public void setUserVocabularies(List<UserVocabulary> userVocabularies) { this.userVocabularies = userVocabularies; }
}
