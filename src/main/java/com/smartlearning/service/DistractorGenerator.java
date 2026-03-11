package com.smartlearning.service;

import com.smartlearning.entity.Vocabulary;
import com.smartlearning.repository.VocabularyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for generating distractor options for vocabulary practice questions.
 * Distractors are incorrect answer choices that follow specific selection criteria.
 */
@Service
@Transactional(readOnly = true)
public class DistractorGenerator {

    private final VocabularyRepository vocabularyRepository;

    public DistractorGenerator(VocabularyRepository vocabularyRepository) {
        this.vocabularyRepository = vocabularyRepository;
    }

    /**
     * Generate meaning distractors for a target vocabulary word.
     * Distractors are selected from the same topic and level, with similar difficulty,
     * but different meanings.
     *
     * @param target The target vocabulary word
     * @param count Number of distractors to generate
     * @return List of distractor vocabularies
     * @throws IllegalArgumentException if insufficient distractors are available
     */
    public List<Vocabulary> generateMeaningDistractors(Vocabulary target, int count) {
        if (target == null) {
            throw new IllegalArgumentException("Target vocabulary cannot be null");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }

        // Find candidate vocabularies from same topic and level
        List<Vocabulary> candidates = vocabularyRepository.findByTopicIdAndLevelId(
            target.getTopic().getId(),
            target.getLevel().getId()
        );

        // Filter candidates based on distractor criteria
        List<Vocabulary> validDistractors = candidates.stream()
            .filter(v -> !v.getId().equals(target.getId())) // Exclude target itself
            .filter(v -> !v.getMeaningVi().equalsIgnoreCase(target.getMeaningVi())) // Different meaning
            .filter(v -> Math.abs(v.getBaseDifficulty() - target.getBaseDifficulty()) <= 1) // Similar difficulty (within 1 level)
            .collect(Collectors.toList());

        // Check if we have enough distractors
        if (validDistractors.size() < count) {
            throw new IllegalArgumentException(
                String.format("Insufficient distractors available. Required: %d, Available: %d", 
                    count, validDistractors.size())
            );
        }

        // Shuffle and select the requested number of distractors
        Collections.shuffle(validDistractors);
        return validDistractors.subList(0, count);
    }

    /**
     * Generate word distractors for a target vocabulary word.
     * Similar to meaning distractors but focuses on word selection rather than meaning.
     *
     * @param target The target vocabulary word
     * @param count Number of distractors to generate
     * @return List of distractor vocabularies
     * @throws IllegalArgumentException if insufficient distractors are available
     */
    public List<Vocabulary> generateWordDistractors(Vocabulary target, int count) {
        if (target == null) {
            throw new IllegalArgumentException("Target vocabulary cannot be null");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }

        // Find candidate vocabularies from same topic and level
        List<Vocabulary> candidates = vocabularyRepository.findByTopicIdAndLevelId(
            target.getTopic().getId(),
            target.getLevel().getId()
        );

        // Filter candidates based on distractor criteria
        List<Vocabulary> validDistractors = candidates.stream()
            .filter(v -> !v.getId().equals(target.getId())) // Exclude target itself
            .filter(v -> !v.getWord().equalsIgnoreCase(target.getWord())) // Different word
            .filter(v -> Math.abs(v.getBaseDifficulty() - target.getBaseDifficulty()) <= 1) // Similar difficulty (within 1 level)
            .collect(Collectors.toList());

        // Check if we have enough distractors
        if (validDistractors.size() < count) {
            throw new IllegalArgumentException(
                String.format("Insufficient distractors available. Required: %d, Available: %d", 
                    count, validDistractors.size())
            );
        }

        // Shuffle and select the requested number of distractors
        Collections.shuffle(validDistractors);
        return validDistractors.subList(0, count);
    }

    /**
     * Generate distractors with custom configuration.
     * This method provides more flexibility for different practice types.
     *
     * @param target The target vocabulary word
     * @param count Number of distractors to generate
     * @param config Configuration for distractor selection
     * @return List of distractor vocabularies
     * @throws IllegalArgumentException if insufficient distractors are available
     */
    public List<Vocabulary> generateDistractors(Vocabulary target, int count, DistractorConfig config) {
        if (target == null) {
            throw new IllegalArgumentException("Target vocabulary cannot be null");
        }
        if (count <= 0) {
            throw new IllegalArgumentException("Count must be positive");
        }
        if (config == null) {
            throw new IllegalArgumentException("Config cannot be null");
        }

        // Find candidate vocabularies based on config scope
        List<Vocabulary> candidates;
        if (config.isSameTopic()) {
            candidates = vocabularyRepository.findByTopicIdAndLevelId(
                target.getTopic().getId(),
                target.getLevel().getId()
            );
        } else {
            candidates = vocabularyRepository.findByLevelId(target.getLevel().getId());
        }

        // Filter candidates based on distractor criteria
        List<Vocabulary> validDistractors = candidates.stream()
            .filter(v -> !v.getId().equals(target.getId())) // Exclude target itself
            .filter(v -> config.isAllowSameMeaning() || !v.getMeaningVi().equalsIgnoreCase(target.getMeaningVi())) // Meaning check
            .filter(v -> Math.abs(v.getBaseDifficulty() - target.getBaseDifficulty()) <= config.getDifficultyTolerance()) // Difficulty tolerance
            .collect(Collectors.toList());

        // Check if we have enough distractors
        if (validDistractors.size() < count) {
            throw new IllegalArgumentException(
                String.format("Insufficient distractors available. Required: %d, Available: %d", 
                    count, validDistractors.size())
            );
        }

        // Shuffle and select the requested number of distractors
        Collections.shuffle(validDistractors);
        return validDistractors.subList(0, count);
    }

    /**
     * Configuration class for distractor generation.
     */
    public static class DistractorConfig {
        private boolean sameTopic = true;
        private boolean allowSameMeaning = false;
        private int difficultyTolerance = 1;

        public DistractorConfig() {
        }

        public DistractorConfig(boolean sameTopic, boolean allowSameMeaning, int difficultyTolerance) {
            this.sameTopic = sameTopic;
            this.allowSameMeaning = allowSameMeaning;
            this.difficultyTolerance = difficultyTolerance;
        }

        public boolean isSameTopic() {
            return sameTopic;
        }

        public void setSameTopic(boolean sameTopic) {
            this.sameTopic = sameTopic;
        }

        public boolean isAllowSameMeaning() {
            return allowSameMeaning;
        }

        public void setAllowSameMeaning(boolean allowSameMeaning) {
            this.allowSameMeaning = allowSameMeaning;
        }

        public int getDifficultyTolerance() {
            return difficultyTolerance;
        }

        public void setDifficultyTolerance(int difficultyTolerance) {
            this.difficultyTolerance = difficultyTolerance;
        }
    }
}
