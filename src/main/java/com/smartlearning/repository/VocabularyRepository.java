package com.smartlearning.repository;

import com.smartlearning.entity.Vocabulary;
import com.smartlearning.entity.VocabularyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Vocabulary entity.
 * Provides methods for vocabulary management and querying.
 */
@Repository
public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {

    /**
     * Find vocabularies by topic ID and status.
     * Requirements: 3.7, 3.8 - Filter by status for learning sessions
     */
    List<Vocabulary> findByTopicIdAndStatus(Long topicId, VocabularyStatus status);

    /**
     * Find vocabularies by level ID, topic ID, and status.
     */
    List<Vocabulary> findByLevelIdAndTopicIdAndStatus(Long levelId, Long topicId, VocabularyStatus status);

    /**
     * Find vocabularies by level and status.
     */
    List<Vocabulary> findByLevelIdAndStatus(Long levelId, VocabularyStatus status);

    /**
     * Find all active vocabularies by topic.
     */
    List<Vocabulary> findByTopicIdAndStatusOrderByWordAsc(Long topicId, VocabularyStatus status);

    /**
     * Find vocabularies by level with pagination.
     */
    Page<Vocabulary> findByLevelId(Long levelId, Pageable pageable);

    /**
     * Find vocabularies by topic with pagination.
     */
    Page<Vocabulary> findByTopicId(Long topicId, Pageable pageable);

    /**
     * Find vocabularies by status with pagination.
     */
    Page<Vocabulary> findByStatus(VocabularyStatus status, Pageable pageable);

    /**
     * Find vocabularies by level and topic with pagination.
     */
    Page<Vocabulary> findByLevelIdAndTopicId(Long levelId, Long topicId, Pageable pageable);

    /**
     * Find vocabularies by level and status with pagination.
     */
    Page<Vocabulary> findByLevelIdAndStatus(Long levelId, VocabularyStatus status, Pageable pageable);

    /**
     * Find vocabularies by topic and status with pagination.
     */
    Page<Vocabulary> findByTopicIdAndStatus(Long topicId, VocabularyStatus status, Pageable pageable);

    /**
     * Find vocabularies by level, topic, and status with pagination.
     */
    Page<Vocabulary> findByLevelIdAndTopicIdAndStatus(Long levelId, Long topicId, VocabularyStatus status, Pageable pageable);

    /**
     * Check if vocabulary exists with same word, topic, and level.
     * Requirements: 3.2 - Validate uniqueness
     */
    boolean existsByWordAndTopicIdAndLevelId(String word, Long topicId, Long levelId);

    /**
     * Check if vocabulary exists with same word, topic, and level excluding a specific vocabulary.
     */
    boolean existsByWordAndTopicIdAndLevelIdAndIdNot(String word, Long topicId, Long levelId, Long id);

    /**
     * Find vocabulary by word, topic, and level.
     */
    Optional<Vocabulary> findByWordAndTopicIdAndLevelId(String word, Long topicId, Long levelId);

    /**
     * Search vocabularies with filters.
     */
    @Query("SELECT v FROM Vocabulary v WHERE " +
           "(:levelId IS NULL OR v.level.id = :levelId) " +
           "AND (:topicId IS NULL OR v.topic.id = :topicId) " +
           "AND (:status IS NULL OR v.status = :status) " +
           "AND (:difficulty IS NULL OR v.baseDifficulty = :difficulty) " +
           "AND (:searchText IS NULL OR LOWER(v.word) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
           "     OR LOWER(v.meaningVi) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
           "ORDER BY v.word ASC")
    Page<Vocabulary> searchWithFilters(
            @Param("levelId") Long levelId,
            @Param("topicId") Long topicId,
            @Param("status") VocabularyStatus status,
            @Param("difficulty") Integer difficulty,
            @Param("searchText") String searchText,
            Pageable pageable);

    /**
     * Find distractors for MC questions - same topic, same level, different meaning.
     * Requirements: 8.3, 8.4, 17.2, 17.3 - Distractor selection criteria
     */
    @Query("SELECT v FROM Vocabulary v WHERE " +
           "v.topic.id = :topicId " +
           "AND v.level.id = :levelId " +
           "AND v.status = 'ACTIVE' " +
           "AND v.id != :excludeId " +
           "AND v.meaningVi != :excludeMeaning " +
           "AND v.baseDifficulty BETWEEN :minDifficulty AND :maxDifficulty " +
           "ORDER BY FUNCTION('RAND')")
    List<Vocabulary> findDistractors(
            @Param("topicId") Long topicId,
            @Param("levelId") Long levelId,
            @Param("excludeId") Long excludeId,
            @Param("excludeMeaning") String excludeMeaning,
            @Param("minDifficulty") Integer minDifficulty,
            @Param("maxDifficulty") Integer maxDifficulty,
            Pageable pageable);

    /**
     * Find words for daily learning - not yet learned by user.
     * Requirements: 5.1 - Get 25 new words for daily learning
     */
    @Query("SELECT v FROM Vocabulary v WHERE " +
           "v.level.id = :levelId " +
           "AND v.topic.id = :topicId " +
           "AND v.status = 'ACTIVE' " +
           "AND v.id NOT IN (SELECT uv.vocabulary.id FROM UserVocabulary uv WHERE uv.user.id = :userId) " +
           "ORDER BY v.baseDifficulty ASC, v.word ASC")
    List<Vocabulary> findUnlearnedVocabularies(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId,
            @Param("topicId") Long topicId,
            Pageable pageable);

    /**
     * Find vocabularies by topic and level (for distractor generation).
     * Requirements: 8.3, 17.2 - Same topic and level for distractors
     */
    List<Vocabulary> findByTopicIdAndLevelId(Long topicId, Long levelId);

    /**
     * Find vocabularies by level only (for broader distractor selection).
     * Requirements: 17.2 - Level-based distractor selection
     */
    List<Vocabulary> findByLevelId(Long levelId);

    /**
     * Count vocabularies by level ID.
     */
    Long countByLevelId(Long levelId);

    /**
     * Count vocabularies by status.
     */
    Long countByStatus(VocabularyStatus status);

    /**
     * Count vocabularies by level and status.
     */
    Long countByLevelIdAndStatus(Long levelId, VocabularyStatus status);

    /**
     * Count vocabularies by topic and status.
     */
    Long countByTopicIdAndStatus(Long topicId, VocabularyStatus status);

    /**
     * Find vocabularies with highest wrong answer rate.
     * Requirements: 18.1 - Display most frequently wrong words
     */
    @Query("SELECT v, " +
           "(SELECT COALESCE(SUM(uv.wrongCount), 0) FROM UserVocabulary uv WHERE uv.vocabulary.id = v.id) as wrongTotal, " +
           "(SELECT COALESCE(SUM(uv.reviewCount), 0) FROM UserVocabulary uv WHERE uv.vocabulary.id = v.id) as reviewTotal " +
           "FROM Vocabulary v WHERE v.status = 'ACTIVE' " +
           "AND (:levelId IS NULL OR v.level.id = :levelId) " +
           "AND (:topicId IS NULL OR v.topic.id = :topicId) " +
           "ORDER BY wrongTotal DESC")
    List<Object[]> findMostDifficultVocabularies(
            @Param("levelId") Long levelId,
            @Param("topicId") Long topicId,
            Pageable pageable);
}
