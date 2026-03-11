package com.smartlearning.repository;

import com.smartlearning.entity.MasteryLevel;
import com.smartlearning.entity.UserVocabulary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for UserVocabulary entity.
 * Provides methods for tracking user learning progress.
 */
@Repository
public interface UserVocabularyRepository extends JpaRepository<UserVocabulary, Long> {

    /**
     * Find user vocabulary by user ID and vocabulary ID.
     * Requirements: 6.1 - Track user progress for specific vocabulary
     */
    Optional<UserVocabulary> findByUserIdAndVocabularyId(Long userId, Long vocabularyId);

    /**
     * Find vocabularies due for review.
     * Requirements: 7.8 - Prioritize words where currentDate >= nextReviewDate
     */
    List<UserVocabulary> findByUserIdAndNextReviewDateLessThanEqual(Long userId, LocalDate date);

    /**
     * Find vocabularies due for review with pagination.
     * Requirements: 7.8
     */
    Page<UserVocabulary> findByUserIdAndNextReviewDateLessThanEqual(Long userId, LocalDate date, Pageable pageable);

    /**
     * Find vocabularies due for review ordered by difficulty (higher difficulty first).
     * Requirements: 7.9 - Weight difficult words to appear more frequently
     */
    @Query("SELECT uv FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.nextReviewDate <= :date " +
           "ORDER BY uv.userDifficulty DESC, uv.nextReviewDate ASC")
    List<UserVocabulary> findDueForReviewOrderedByDifficulty(
            @Param("userId") Long userId,
            @Param("date") LocalDate date,
            Pageable pageable);

    /**
     * Find all user vocabularies by user ID.
     */
    List<UserVocabulary> findByUserId(Long userId);

    /**
     * Find user vocabularies by user ID and level ID.
     */
    @Query("SELECT uv FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.level.id = :levelId")
    List<UserVocabulary> findByUserIdAndLevelId(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId);

    /**
     * Find user vocabularies by user ID and topic ID.
     */
    @Query("SELECT uv FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.topic.id = :topicId")
    List<UserVocabulary> findByUserIdAndTopicId(
            @Param("userId") Long userId,
            @Param("topicId") Long topicId);

    /**
     * Find user vocabularies by user ID, level ID, and topic ID.
     */
    @Query("SELECT uv FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.level.id = :levelId " +
           "AND uv.vocabulary.topic.id = :topicId")
    List<UserVocabulary> findByUserIdAndLevelIdAndTopicId(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId,
            @Param("topicId") Long topicId);

    /**
     * Find user vocabularies by mastery level.
     */
    List<UserVocabulary> findByUserIdAndMasteryLevel(Long userId, MasteryLevel masteryLevel);

    /**
     * Find user vocabularies NOT at a specific mastery level.
     * Used to get all words that are not yet mastered for continuous review.
     */
    List<UserVocabulary> findByUserIdAndMasteryLevelNot(Long userId, MasteryLevel masteryLevel);

    /**
     * Count learned vocabularies by user and level.
     */
    @Query("SELECT COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.level.id = :levelId " +
           "AND uv.masteryLevel != 'NEW'")
    Long countLearnedByUserIdAndLevelId(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId);

    /**
     * Count learned vocabularies by user and topic.
     */
    @Query("SELECT COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.topic.id = :topicId " +
           "AND uv.masteryLevel != 'NEW'")
    Long countLearnedByUserIdAndTopicId(
            @Param("userId") Long userId,
            @Param("topicId") Long topicId);

    /**
     * Count mastered vocabularies by user and level.
     * Requirements: 6.5, 6.6 - Track mastery level
     */
    @Query("SELECT COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.level.id = :levelId " +
           "AND uv.masteryLevel = 'MASTERED'")
    Long countMasteredByUserIdAndLevelId(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId);

    /**
     * Count mastered vocabularies by user and topic.
     */
    @Query("SELECT COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.topic.id = :topicId " +
           "AND uv.masteryLevel = 'MASTERED'")
    Long countMasteredByUserIdAndTopicId(
            @Param("userId") Long userId,
            @Param("topicId") Long topicId);

    /**
     * Count vocabularies due for review.
     */
    @Query("SELECT COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.nextReviewDate <= :date")
    Long countDueForReview(
            @Param("userId") Long userId,
            @Param("date") LocalDate date);

    /**
     * Get learning statistics by mastery level.
     */
    @Query("SELECT uv.masteryLevel, COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "GROUP BY uv.masteryLevel")
    List<Object[]> countByMasteryLevel(@Param("userId") Long userId);

    /**
     * Get learning statistics by mastery level for a specific level.
     */
    @Query("SELECT uv.masteryLevel, COUNT(uv) FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.vocabulary.level.id = :levelId " +
           "GROUP BY uv.masteryLevel")
    List<Object[]> countByMasteryLevelAndLevelId(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId);

    /**
     * Check if user has learned a vocabulary.
     */
    boolean existsByUserIdAndVocabularyId(Long userId, Long vocabularyId);

    /**
     * Find vocabularies with high wrong count for a user.
     */
    @Query("SELECT uv FROM UserVocabulary uv WHERE " +
           "uv.user.id = :userId " +
           "AND uv.wrongCount > 0 " +
           "ORDER BY uv.wrongCount DESC")
    List<UserVocabulary> findMostMissedByUserId(
            @Param("userId") Long userId,
            Pageable pageable);

    /**
     * Count how many users are learning a specific vocabulary.
     * Used to prevent deletion of vocabularies in use.
     */
    long countByVocabularyId(Long vocabularyId);
}
