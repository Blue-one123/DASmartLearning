package com.smartlearning.entity;

/**
 * Enum representing the status of a vocabulary entry.
 * Workflow: DRAFT → REVIEW → ACTIVE → ARCHIVED
 */
public enum VocabularyStatus {
    /**
     * Initial status when vocabulary is created.
     * All fields can be edited.
     */
    DRAFT,
    
    /**
     * Vocabulary is under review by teacher/admin.
     * Ready for approval.
     */
    REVIEW,
    
    /**
     * Vocabulary is active and visible to students.
     * Included in learning sessions.
     */
    ACTIVE,
    
    /**
     * Vocabulary is archived and hidden from students.
     * Excluded from all learning sessions.
     */
    ARCHIVED
}
