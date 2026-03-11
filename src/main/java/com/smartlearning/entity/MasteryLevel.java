package com.smartlearning.entity;

/**
 * Enum representing the mastery level of a user's vocabulary learning progress.
 */
public enum MasteryLevel {
    /**
     * User has not learned this word yet.
     * reviewCount = 0
     */
    NEW,
    
    /**
     * User is currently learning this word.
     * reviewCount < 3
     */
    LEARNING,
    
    /**
     * User is reviewing this word.
     * correctCount/reviewCount < 0.8
     */
    REVIEWING,
    
    /**
     * User has mastered this word.
     * correctCount/reviewCount >= 0.8 AND reviewCount >= 5
     */
    MASTERED
}
