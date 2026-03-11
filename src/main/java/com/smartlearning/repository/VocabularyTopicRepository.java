package com.smartlearning.repository;

import com.smartlearning.entity.VocabularyTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for VocabularyTopic entity.
 * Provides methods for topic management and querying.
 */
@Repository
public interface VocabularyTopicRepository extends JpaRepository<VocabularyTopic, Long> {

    /**
     * Find all topics by level ID.
     * Requirements: 2.3 - Filter topics by selected level
     */
    List<VocabularyTopic> findByLevelId(Long levelId);

    /**
     * Find active topics by level ID.
     * Requirements: 2.3, 2.6 - Filter active topics by level
     */
    List<VocabularyTopic> findByLevelIdAndIsActiveTrue(Long levelId);

    /**
     * Find all topics by level ID ordered by orderIndex.
     * Requirements: 2.5 - Display topics ordered by orderIndex within each level
     */
    List<VocabularyTopic> findByLevelIdOrderByOrderIndexAsc(Long levelId);

    /**
     * Find active topics by level ID ordered by orderIndex.
     * Requirements: 2.5, 2.6
     */
    List<VocabularyTopic> findByLevelIdAndIsActiveTrueOrderByOrderIndexAsc(Long levelId);

    /**
     * Find all active topics.
     */
    List<VocabularyTopic> findByIsActiveTrue();

    /**
     * Find all topics ordered by level and orderIndex.
     */
    List<VocabularyTopic> findAllByOrderByLevelIdAscOrderIndexAsc();

    /**
     * Check if topic name exists within a level.
     */
    boolean existsByNameAndLevelId(String name, Long levelId);

    /**
     * Check if topic name exists within a level excluding a specific topic.
     */
    boolean existsByNameAndLevelIdAndIdNot(String name, Long levelId, Long id);

    /**
     * Count vocabularies in a topic.
     */
    @Query("SELECT COUNT(v) FROM Vocabulary v WHERE v.topic.id = :topicId")
    Long countVocabulariesByTopicId(@Param("topicId") Long topicId);

    /**
     * Count active vocabularies in a topic.
     */
    @Query("SELECT COUNT(v) FROM Vocabulary v WHERE v.topic.id = :topicId AND v.status = 'ACTIVE'")
    Long countActiveVocabulariesByTopicId(@Param("topicId") Long topicId);

    /**
     * Find topics with vocabulary count.
     */
    @Query("SELECT t, COUNT(v) FROM VocabularyTopic t LEFT JOIN t.vocabularies v " +
           "WHERE t.level.id = :levelId GROUP BY t ORDER BY t.orderIndex ASC")
    List<Object[]> findTopicsWithVocabularyCountByLevelId(@Param("levelId") Long levelId);

    /**
     * Count topics by level ID.
     */
    Long countByLevelId(Long levelId);
}
