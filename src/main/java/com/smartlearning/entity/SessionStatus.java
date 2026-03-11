package com.smartlearning.entity;

/**
 * Enum representing the status of a practice session.
 */
public enum SessionStatus {
    /**
     * Session is currently in progress.
     */
    IN_PROGRESS,
    
    /**
     * Session has been completed successfully.
     */
    COMPLETED,
    
    /**
     * Session was abandoned before completion.
     */
    ABANDONED
}
