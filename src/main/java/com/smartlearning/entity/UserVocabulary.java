package com.smartlearning.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity representing a user's learning progress for a specific vocabulary.
 * Tracks difficulty, review schedule, and mastery level.
 */
@Entity
@Table(name = "user_vocabularies",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_user_vocabulary",
           columnNames = {"user_id", "vocabulary_id"}
       ))
public class UserVocabulary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vocabulary_id", nullable = false)
    private Vocabulary vocabulary;

    @Column(name = "user_difficulty", nullable = false)
    private Integer userDifficulty = 2;  // 1-4, personalized

    @Column(name = "last_learned_date")
    private LocalDate lastLearnedDate;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;

    @Column(name = "correct_count", nullable = false)
    private Integer correctCount = 0;

    @Column(name = "wrong_count", nullable = false)
    private Integer wrongCount = 0;

    @Column(name = "consecutive_correct_count", nullable = false)
    private Integer consecutiveCorrectCount = 0;  // Track consecutive correct answers for mastery

    @Column(name = "correct_streak", nullable = false)
    private Integer correctStreak = 0;  // Track consecutive correct answers for interval calculation (resets on wrong)

    @Column(name = "next_review_date")
    private LocalDate nextReviewDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "mastery_level", nullable = false, length = 20)
    private MasteryLevel masteryLevel = MasteryLevel.NEW;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (userDifficulty == null) userDifficulty = 2;
        if (reviewCount == null) reviewCount = 0;
        if (correctCount == null) correctCount = 0;
        if (wrongCount == null) wrongCount = 0;
        if (consecutiveCorrectCount == null) consecutiveCorrectCount = 0;
        if (correctStreak == null) correctStreak = 0;
        if (masteryLevel == null) masteryLevel = MasteryLevel.NEW;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public UserVocabulary() {}

    public UserVocabulary(User user, Vocabulary vocabulary, Integer userDifficulty) {
        this.user = user;
        this.vocabulary = vocabulary;
        this.userDifficulty = userDifficulty;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Vocabulary getVocabulary() { return vocabulary; }
    public void setVocabulary(Vocabulary vocabulary) { this.vocabulary = vocabulary; }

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

    public Integer getConsecutiveCorrectCount() { return consecutiveCorrectCount; }
    public void setConsecutiveCorrectCount(Integer consecutiveCorrectCount) { this.consecutiveCorrectCount = consecutiveCorrectCount; }

    public Integer getCorrectStreak() { return correctStreak; }
    public void setCorrectStreak(Integer correctStreak) { this.correctStreak = correctStreak; }

    public LocalDate getNextReviewDate() { return nextReviewDate; }
    public void setNextReviewDate(LocalDate nextReviewDate) { this.nextReviewDate = nextReviewDate; }

    public MasteryLevel getMasteryLevel() { return masteryLevel; }
    public void setMasteryLevel(MasteryLevel masteryLevel) { this.masteryLevel = masteryLevel; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Helper methods
    public void incrementReviewCount() {
        this.reviewCount++;
    }

    public void incrementCorrectCount() {
        this.correctCount++;
    }

    public void incrementWrongCount() {
        this.wrongCount++;
    }

    public void incrementConsecutiveCorrectCount() {
        this.consecutiveCorrectCount++;
    }

    public void resetConsecutiveCorrectCount() {
        this.consecutiveCorrectCount = 0;
    }

    public void incrementCorrectStreak() {
        this.correctStreak++;
    }

    public void resetCorrectStreak() {
        this.correctStreak = 0;
    }
}
