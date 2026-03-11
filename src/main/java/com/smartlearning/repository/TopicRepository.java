package com.smartlearning.repository;

import com.smartlearning.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findBySubjectId(Long subjectId);
    List<Topic> findByGrade(String grade);
    
    /**
     * Validate if a topic belongs to a specific subject
     * Requirements: 3.2, 10.5
     */
    @Query("SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END " +
           "FROM Topic t WHERE t.id = :topicId AND t.subject.id = :subjectId")
    boolean existsByIdAndSubjectId(@Param("topicId") Long topicId, @Param("subjectId") Long subjectId);
    
    /**
     * Find topic with subject validation
     * Requirements: 3.2, 10.5
     */
    @Query("SELECT t FROM Topic t WHERE t.id = :topicId AND t.subject.id = :subjectId")
    Topic findByIdAndSubjectId(@Param("topicId") Long topicId, @Param("subjectId") Long subjectId);
}
