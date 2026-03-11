package com.smartlearning.entity;

/**
 * Enum representing the type of practice session.
 */
public enum SessionType {
    /**
     * Daily learning session for new words.
     */
    LEARNING,
    
    /**
     * Regular review session using spaced repetition.
     */
    REVIEW,
    
    /**
     * Speed review session with time limits.
     */
    SPEED_REVIEW
}
