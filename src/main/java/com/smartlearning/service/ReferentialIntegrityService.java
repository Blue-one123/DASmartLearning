package com.smartlearning.service;

import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Topic;
import com.smartlearning.exception.ReferentialIntegrityException;
import com.smartlearning.repository.SubjectRepository;
import com.smartlearning.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for validating referential integrity constraints
 * Requirements: 3.2, 10.5
 */
@Service
@Transactional(readOnly = true)
public class ReferentialIntegrityService {
    
    @Autowired
    private TopicRepository topicRepository;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    /**
     * Validate that a topic belongs to a specific subject
     * Requirements: 3.2
     * 
     * @param topicId The topic ID to validate
     * @param subjectId The subject ID that the topic should belong to
     * @throws ReferentialIntegrityException if topic doesn't belong to subject
     */
    public void validateTopicBelongsToSubject(Long topicId, Long subjectId) {
        if (topicId == null) {
            return; // Topic is optional
        }
        
        if (subjectId == null) {
            throw new ReferentialIntegrityException("Subject ID cannot be null when topic is specified");
        }
        
        // Check if topic exists and belongs to the subject
        boolean isValid = topicRepository.existsByIdAndSubjectId(topicId, subjectId);
        
        if (!isValid) {
            throw ReferentialIntegrityException.topicSubjectMismatch(topicId, subjectId);
        }
    }
    
    /**
     * Validate that a topic exists and belongs to a specific subject
     * Returns the topic if valid
     * Requirements: 3.2
     * 
     * @param topicId The topic ID to validate
     * @param subjectId The subject ID that the topic should belong to
     * @return The validated Topic entity
     * @throws ReferentialIntegrityException if topic doesn't exist or doesn't belong to subject
     */
    public Topic validateAndGetTopic(Long topicId, Long subjectId) {
        if (topicId == null) {
            return null; // Topic is optional
        }
        
        if (subjectId == null) {
            throw new ReferentialIntegrityException("Subject ID cannot be null when topic is specified");
        }
        
        Topic topic = topicRepository.findByIdAndSubjectId(topicId, subjectId);
        
        if (topic == null) {
            throw ReferentialIntegrityException.topicSubjectMismatch(topicId, subjectId);
        }
        
        return topic;
    }
    
    /**
     * Validate that a subject exists
     * Requirements: 10.5
     * 
     * @param subjectId The subject ID to validate
     * @return The validated Subject entity
     * @throws ReferentialIntegrityException if subject doesn't exist
     */
    public Subject validateAndGetSubject(Long subjectId) {
        if (subjectId == null) {
            throw new ReferentialIntegrityException("Subject ID cannot be null");
        }
        
        return subjectRepository.findById(subjectId)
            .orElseThrow(() -> ReferentialIntegrityException.invalidReference("Môn học", subjectId));
    }
    
    /**
     * Validate subject and topic relationship together
     * Requirements: 3.2, 10.5
     * 
     * @param subjectId The subject ID
     * @param topicId The topic ID (can be null)
     * @return Array containing [Subject, Topic] where Topic can be null
     */
    public Object[] validateSubjectAndTopic(Long subjectId, Long topicId) {
        Subject subject = validateAndGetSubject(subjectId);
        Topic topic = null;
        
        if (topicId != null) {
            topic = validateAndGetTopic(topicId, subjectId);
        }
        
        return new Object[]{subject, topic};
    }
}
