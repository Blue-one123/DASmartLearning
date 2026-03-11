package com.smartlearning.service;

import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Topic;
import com.smartlearning.exception.ReferentialIntegrityException;
import com.smartlearning.repository.SubjectRepository;
import com.smartlearning.repository.TopicRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ReferentialIntegrityService
 * Requirements: 3.2, 10.5
 */
@ExtendWith(MockitoExtension.class)
class ReferentialIntegrityServiceTest {
    
    @Mock
    private TopicRepository topicRepository;
    
    @Mock
    private SubjectRepository subjectRepository;
    
    @InjectMocks
    private ReferentialIntegrityService referentialIntegrityService;
    
    private Subject subject;
    private Topic topic;
    
    @BeforeEach
    void setUp() {
        subject = new Subject();
        subject.setId(1L);
        subject.setName("Toán học");
        
        topic = new Topic();
        topic.setId(1L);
        topic.setName("Đại số");
        topic.setSubject(subject);
    }
    
    @Test
    void testValidateTopicBelongsToSubject_ValidRelationship_Success() {
        // Arrange
        when(topicRepository.existsByIdAndSubjectId(1L, 1L)).thenReturn(true);
        
        // Act & Assert
        assertDoesNotThrow(() -> {
            referentialIntegrityService.validateTopicBelongsToSubject(1L, 1L);
        });
        
        verify(topicRepository, times(1)).existsByIdAndSubjectId(1L, 1L);
    }
    
    @Test
    void testValidateTopicBelongsToSubject_InvalidRelationship_ThrowsException() {
        // Arrange
        when(topicRepository.existsByIdAndSubjectId(1L, 2L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateTopicBelongsToSubject(1L, 2L);
        });
        
        verify(topicRepository, times(1)).existsByIdAndSubjectId(1L, 2L);
    }
    
    @Test
    void testValidateTopicBelongsToSubject_NullTopic_Success() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            referentialIntegrityService.validateTopicBelongsToSubject(null, 1L);
        });
        
        verify(topicRepository, never()).existsByIdAndSubjectId(any(), any());
    }
    
    @Test
    void testValidateTopicBelongsToSubject_NullSubject_ThrowsException() {
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateTopicBelongsToSubject(1L, null);
        });
    }
    
    @Test
    void testValidateAndGetTopic_ValidRelationship_ReturnsTopic() {
        // Arrange
        when(topicRepository.findByIdAndSubjectId(1L, 1L)).thenReturn(topic);
        
        // Act
        Topic result = referentialIntegrityService.validateAndGetTopic(1L, 1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Đại số", result.getName());
        verify(topicRepository, times(1)).findByIdAndSubjectId(1L, 1L);
    }
    
    @Test
    void testValidateAndGetTopic_InvalidRelationship_ThrowsException() {
        // Arrange
        when(topicRepository.findByIdAndSubjectId(1L, 2L)).thenReturn(null);
        
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateAndGetTopic(1L, 2L);
        });
        
        verify(topicRepository, times(1)).findByIdAndSubjectId(1L, 2L);
    }
    
    @Test
    void testValidateAndGetTopic_NullTopic_ReturnsNull() {
        // Act
        Topic result = referentialIntegrityService.validateAndGetTopic(null, 1L);
        
        // Assert
        assertNull(result);
        verify(topicRepository, never()).findByIdAndSubjectId(any(), any());
    }
    
    @Test
    void testValidateAndGetSubject_ValidSubject_ReturnsSubject() {
        // Arrange
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        
        // Act
        Subject result = referentialIntegrityService.validateAndGetSubject(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Toán học", result.getName());
        verify(subjectRepository, times(1)).findById(1L);
    }
    
    @Test
    void testValidateAndGetSubject_InvalidSubject_ThrowsException() {
        // Arrange
        when(subjectRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateAndGetSubject(999L);
        });
        
        verify(subjectRepository, times(1)).findById(999L);
    }
    
    @Test
    void testValidateAndGetSubject_NullSubject_ThrowsException() {
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateAndGetSubject(null);
        });
    }
    
    @Test
    void testValidateSubjectAndTopic_ValidRelationship_ReturnsArray() {
        // Arrange
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(topicRepository.findByIdAndSubjectId(1L, 1L)).thenReturn(topic);
        
        // Act
        Object[] result = referentialIntegrityService.validateSubjectAndTopic(1L, 1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(subject, result[0]);
        assertEquals(topic, result[1]);
        verify(subjectRepository, times(1)).findById(1L);
        verify(topicRepository, times(1)).findByIdAndSubjectId(1L, 1L);
    }
    
    @Test
    void testValidateSubjectAndTopic_NullTopic_ReturnsArrayWithNullTopic() {
        // Arrange
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        
        // Act
        Object[] result = referentialIntegrityService.validateSubjectAndTopic(1L, null);
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(subject, result[0]);
        assertNull(result[1]);
        verify(subjectRepository, times(1)).findById(1L);
        verify(topicRepository, never()).findByIdAndSubjectId(any(), any());
    }
    
    @Test
    void testValidateSubjectAndTopic_InvalidSubject_ThrowsException() {
        // Arrange
        when(subjectRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateSubjectAndTopic(999L, 1L);
        });
        
        verify(subjectRepository, times(1)).findById(999L);
        verify(topicRepository, never()).findByIdAndSubjectId(any(), any());
    }
    
    @Test
    void testValidateSubjectAndTopic_InvalidTopicSubjectRelationship_ThrowsException() {
        // Arrange
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(topicRepository.findByIdAndSubjectId(1L, 1L)).thenReturn(null);
        
        // Act & Assert
        assertThrows(ReferentialIntegrityException.class, () -> {
            referentialIntegrityService.validateSubjectAndTopic(1L, 1L);
        });
        
        verify(subjectRepository, times(1)).findById(1L);
        verify(topicRepository, times(1)).findByIdAndSubjectId(1L, 1L);
    }
}
