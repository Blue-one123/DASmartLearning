package com.smartlearning.repository;

import com.smartlearning.entity.PracticeAnswer;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for PracticeAnswer entity.
 * Provides methods for practice answer management and statistics.
 */
@Repository
public interface PracticeAnswerRepository extends JpaRepository<PracticeAnswer, Long> {

    /**
     * Find answers by session ID.
     */
    List<PracticeAnswer> findBySessionId(Long sessionId);

    /**
     * Find answers by session ID ordered by answered time.
     */
    List<PracticeAnswer> findBySessionIdOrderByAnsweredAtAsc(Long sessionId);

    /**
     * Find answers by vocabulary ID.
     */
    List<PracticeAnswer> findByVocabularyId(Long vocabularyId);

    /**
     * Find answers by practice type ID.
     */
    List<PracticeAnswer> findByPracticeTypeId(Long practiceTypeId);

    /**
     * Count correct answers by session.
     */
    Long countBySessionIdAndIsCorrectTrue(Long sessionId);

    /**
     * Count wrong answers by session.
     */
    Long countBySessionIdAndIsCorrectFalse(Long sessionId);

    /**
     * Count answers by vocabulary and correctness.
     */
    Long countByVocabularyIdAndIsCorrect(Long vocabularyId, Boolean isCorrect);

    /**
     * Get average time spent on a vocabulary.
     */
    @Query("SELECT AVG(pa.timeSpentSeconds) FROM PracticeAnswer pa WHERE " +
           "pa.vocabulary.id = :vocabularyId " +
           "AND pa.timeSpentSeconds IS NOT NULL")
    Double getAverageTimeSpentByVocabularyId(@Param("vocabularyId") Long vocabularyId);

    /**
     * Find most missed vocabularies by user.
     */
    @Query("SELECT pa.vocabulary.id, COUNT(pa) as wrongCount FROM PracticeAnswer pa WHERE " +
           "pa.session.user.id = :userId " +
           "AND pa.isCorrect = false " +
           "GROUP BY pa.vocabulary.id " +
           "ORDER BY wrongCount DESC")
    List<Object[]> findMostMissedVocabulariesByUserId(
            @Param("userId") Long userId,
            Pageable pageable);

    /**
     * Find answers by user within a date range.
     */
    @Query("SELECT pa FROM PracticeAnswer pa WHERE " +
           "pa.session.user.id = :userId " +
           "AND pa.answeredAt BETWEEN :startDate AND :endDate " +
           "ORDER BY pa.answeredAt DESC")
    List<PracticeAnswer> findByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Get accuracy rate by practice type for user.
     */
    @Query("SELECT pa.practiceType.code, " +
           "COUNT(CASE WHEN pa.isCorrect = true THEN 1 END), " +
           "COUNT(pa) " +
           "FROM PracticeAnswer pa WHERE " +
           "pa.session.user.id = :userId " +
           "GROUP BY pa.practiceType.code")
    List<Object[]> getAccuracyByPracticeTypeForUser(@Param("userId") Long userId);

    /**
     * Get accuracy rate by vocabulary for user.
     */
    @Query("SELECT pa.vocabulary.id, pa.vocabulary.word, " +
           "COUNT(CASE WHEN pa.isCorrect = true THEN 1 END), " +
           "COUNT(pa) " +
           "FROM PracticeAnswer pa WHERE " +
           "pa.session.user.id = :userId " +
           "GROUP BY pa.vocabulary.id, pa.vocabulary.word " +
           "ORDER BY COUNT(pa) DESC")
    List<Object[]> getAccuracyByVocabularyForUser(
            @Param("userId") Long userId,
            Pageable pageable);

    /**
     * Count total answers by user.
     */
    @Query("SELECT COUNT(pa) FROM PracticeAnswer pa WHERE " +
           "pa.session.user.id = :userId")
    Long countByUserId(@Param("userId") Long userId);

    /**
     * Count correct answers by user.
     */
    @Query("SELECT COUNT(pa) FROM PracticeAnswer pa WHERE " +
           "pa.session.user.id = :userId " +
           "AND pa.isCorrect = true")
    Long countCorrectByUserId(@Param("userId") Long userId);
}
