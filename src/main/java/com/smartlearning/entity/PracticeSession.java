package com.smartlearning.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Entity representing a practice/review session for a user.
 * Tracks session progress, score, and completion status.
 */
@Entity
@Table(name = "practice_sessions")
public class PracticeSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id")
    private VocabularyLevel level;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id")
    private VocabularyTopic topic;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_type", nullable = false, length = 20)
    private SessionType sessionType = SessionType.REVIEW;

    @Column(name = "total_questions", nullable = false)
    private Integer totalQuestions = 0;

    @Column(name = "correct_answers", nullable = false)
    private Integer correctAnswers = 0;

    @Column(name = "wrong_answers", nullable = false)
    private Integer wrongAnswers = 0;

    @Column
    private Double score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    // Session tracking fields for enhanced review logic (stored as JSON)
    @Column(name = "session_words", columnDefinition = "JSON")
    private String sessionWords;  // JSON array of word objects with attempt tracking

    @Column(name = "word_attempts", columnDefinition = "JSON")
    private String wordAttempts;  // JSON object mapping vocabulary_id to attempt count

    @Column(name = "failed_words", columnDefinition = "JSON")
    private String failedWords;  // JSON array of vocabulary IDs that failed twice

    @Column(name = "completed_words", columnDefinition = "JSON")
    private String completedWords;  // JSON array of vocabulary IDs answered correctly

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PracticeAnswer> answers = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        startedAt = LocalDateTime.now();
        if (sessionType == null) sessionType = SessionType.REVIEW;
        if (totalQuestions == null) totalQuestions = 0;
        if (correctAnswers == null) correctAnswers = 0;
        if (wrongAnswers == null) wrongAnswers = 0;
        if (status == null) status = SessionStatus.IN_PROGRESS;
        
        // Initialize JSON fields with empty structures
        if (sessionWords == null) sessionWords = "[]";
        if (wordAttempts == null) wordAttempts = "{}";
        if (failedWords == null) failedWords = "[]";
        if (completedWords == null) completedWords = "[]";
    }

    // Constructors
    public PracticeSession() {}

    public PracticeSession(User user, VocabularyLevel level, VocabularyTopic topic, SessionType sessionType) {
        this.user = user;
        this.level = level;
        this.topic = topic;
        this.sessionType = sessionType;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public VocabularyLevel getLevel() { return level; }
    public void setLevel(VocabularyLevel level) { this.level = level; }

    public VocabularyTopic getTopic() { return topic; }
    public void setTopic(VocabularyTopic topic) { this.topic = topic; }

    public SessionType getSessionType() { return sessionType; }
    public void setSessionType(SessionType sessionType) { this.sessionType = sessionType; }

    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }

    public Integer getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(Integer correctAnswers) { this.correctAnswers = correctAnswers; }

    public Integer getWrongAnswers() { return wrongAnswers; }
    public void setWrongAnswers(Integer wrongAnswers) { this.wrongAnswers = wrongAnswers; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public List<PracticeAnswer> getAnswers() { return answers; }
    public void setAnswers(List<PracticeAnswer> answers) { this.answers = answers; }

    public String getSessionWords() { return sessionWords; }
    public void setSessionWords(String sessionWords) { this.sessionWords = sessionWords; }

    public String getWordAttempts() { return wordAttempts; }
    public void setWordAttempts(String wordAttempts) { this.wordAttempts = wordAttempts; }

    public String getFailedWords() { return failedWords; }
    public void setFailedWords(String failedWords) { this.failedWords = failedWords; }

    public String getCompletedWords() { return completedWords; }
    public void setCompletedWords(String completedWords) { this.completedWords = completedWords; }

    // Helper methods
    public void incrementCorrectAnswers() {
        this.correctAnswers++;
    }

    public void incrementWrongAnswers() {
        this.wrongAnswers++;
    }

    public void complete() {
        this.status = SessionStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        calculateScore();
    }

    public void abandon() {
        this.status = SessionStatus.ABANDONED;
        this.completedAt = LocalDateTime.now();
    }

    private void calculateScore() {
        if (totalQuestions > 0) {
            this.score = (double) correctAnswers / totalQuestions * 100;
        } else {
            this.score = 0.0;
        }
    }

    // JSON helper methods
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Get word attempts as a Map
     */
    public Map<Long, Integer> getWordAttemptsMap() {
        try {
            if (wordAttempts == null || wordAttempts.equals("{}")) {
                return new HashMap<>();
            }
            return objectMapper.readValue(wordAttempts, new TypeReference<Map<Long, Integer>>() {});
        } catch (JsonProcessingException e) {
            return new HashMap<>();
        }
    }

    /**
     * Set word attempts from a Map
     */
    public void setWordAttemptsMap(Map<Long, Integer> attempts) {
        try {
            this.wordAttempts = objectMapper.writeValueAsString(attempts);
        } catch (JsonProcessingException e) {
            this.wordAttempts = "{}";
        }
    }

    /**
     * Get failed words as a List
     */
    public List<Long> getFailedWordsList() {
        try {
            if (failedWords == null || failedWords.equals("[]")) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(failedWords, new TypeReference<List<Long>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    /**
     * Set failed words from a List
     */
    public void setFailedWordsList(List<Long> words) {
        try {
            this.failedWords = objectMapper.writeValueAsString(words);
        } catch (JsonProcessingException e) {
            this.failedWords = "[]";
        }
    }

    /**
     * Get completed words as a List
     */
    public List<Long> getCompletedWordsList() {
        try {
            if (completedWords == null || completedWords.equals("[]")) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(completedWords, new TypeReference<List<Long>>() {});
        } catch (JsonProcessingException e) {
            return new ArrayList<>();
        }
    }

    /**
     * Set completed words from a List
     */
    public void setCompletedWordsList(List<Long> words) {
        try {
            this.completedWords = objectMapper.writeValueAsString(words);
        } catch (JsonProcessingException e) {
            this.completedWords = "[]";
        }
    }

    /**
     * Increment attempt count for a vocabulary word
     */
    public void incrementAttempt(Long vocabularyId) {
        Map<Long, Integer> attempts = getWordAttemptsMap();
        attempts.put(vocabularyId, attempts.getOrDefault(vocabularyId, 0) + 1);
        setWordAttemptsMap(attempts);
    }

    /**
     * Get attempt count for a vocabulary word
     */
    public int getAttemptCount(Long vocabularyId) {
        Map<Long, Integer> attempts = getWordAttemptsMap();
        return attempts.getOrDefault(vocabularyId, 0);
    }

    /**
     * Mark word as failed (answered wrong twice)
     */
    public void markWordAsFailed(Long vocabularyId) {
        List<Long> failed = getFailedWordsList();
        if (!failed.contains(vocabularyId)) {
            failed.add(vocabularyId);
            setFailedWordsList(failed);
        }
    }

    /**
     * Mark word as completed (answered correctly)
     */
    public void markWordAsCompleted(Long vocabularyId) {
        List<Long> completed = getCompletedWordsList();
        if (!completed.contains(vocabularyId)) {
            completed.add(vocabularyId);
            setCompletedWordsList(completed);
        }
    }

    /**
     * Check if word has reached maximum attempts (2)
     */
    public boolean hasReachedMaxAttempts(Long vocabularyId) {
        return getAttemptCount(vocabularyId) >= 2;
    }

    /**
     * Check if word is completed
     */
    public boolean isWordCompleted(Long vocabularyId) {
        return getCompletedWordsList().contains(vocabularyId);
    }

    /**
     * Check if word has failed
     */
    public boolean isWordFailed(Long vocabularyId) {
        return getFailedWordsList().contains(vocabularyId);
    }
}
