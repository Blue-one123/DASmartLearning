package com.smartlearning.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity representing a practice template configuration.
 * Templates define how practice questions are generated based on level and difficulty.
 */
@Entity
@Table(name = "practice_templates")
public class PracticeTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "practice_type_id", nullable = false)
    private PracticeType practiceType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id", nullable = false)
    private VocabularyLevel level;

    @Column(name = "min_difficulty", nullable = false)
    private Integer minDifficulty = 1;  // 1-4

    @Column(name = "max_difficulty", nullable = false)
    private Integer maxDifficulty = 4;  // 1-4

    @Column(name = "config_json", columnDefinition = "JSON")
    private String configJson;  // {"choiceCount": 4, "maxTime": 30, ...}

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (minDifficulty == null) minDifficulty = 1;
        if (maxDifficulty == null) maxDifficulty = 4;
        if (isActive == null) isActive = true;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public PracticeTemplate() {}

    public PracticeTemplate(PracticeType practiceType, VocabularyLevel level, 
                            Integer minDifficulty, Integer maxDifficulty, String configJson) {
        this.practiceType = practiceType;
        this.level = level;
        this.minDifficulty = minDifficulty;
        this.maxDifficulty = maxDifficulty;
        this.configJson = configJson;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PracticeType getPracticeType() { return practiceType; }
    public void setPracticeType(PracticeType practiceType) { this.practiceType = practiceType; }

    public VocabularyLevel getLevel() { return level; }
    public void setLevel(VocabularyLevel level) { this.level = level; }

    public Integer getMinDifficulty() { return minDifficulty; }
    public void setMinDifficulty(Integer minDifficulty) { this.minDifficulty = minDifficulty; }

    public Integer getMaxDifficulty() { return maxDifficulty; }
    public void setMaxDifficulty(Integer maxDifficulty) { this.maxDifficulty = maxDifficulty; }

    public String getConfigJson() { return configJson; }
    public void setConfigJson(String configJson) { this.configJson = configJson; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    /**
     * Check if this template applies to the given difficulty level.
     */
    public boolean appliesTo(Integer difficulty) {
        return difficulty >= minDifficulty && difficulty <= maxDifficulty;
    }
}
