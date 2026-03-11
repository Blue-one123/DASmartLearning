package com.smartlearning.repository;

import com.smartlearning.entity.PracticeSession;
import com.smartlearning.entity.SessionStatus;
import com.smartlearning.entity.SessionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for PracticeSession entity.
 * Provides methods for practice session management and statistics.
 */
@Repository
public interface PracticeSessionRepository extends JpaRepository<PracticeSession, Long> {

    /**
     * Find sessions by user ID.
     */
    List<PracticeSession> findByUserId(Long userId);

    /**
     * Find sessions by user ID with pagination.
     */
    Page<PracticeSession> findByUserId(Long userId, Pageable pageable);

    /**
     * Find sessions by user ID and status.
     */
    List<PracticeSession> findByUserIdAndStatus(Long userId, SessionStatus status);

    /**
     * Find sessions by user ID and session type.
     */
    List<PracticeSession> findByUserIdAndSessionType(Long userId, SessionType sessionType);

    /**
     * Find the most recent in-progress session for a user.
     */
    @Query("SELECT ps FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.status = 'IN_PROGRESS' " +
           "ORDER BY ps.startedAt DESC")
    List<PracticeSession> findInProgressSessionsByUserId(@Param("userId") Long userId);

    /**
     * Find completed sessions by user within a date range.
     */
    @Query("SELECT ps FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.status = 'COMPLETED' " +
           "AND ps.completedAt BETWEEN :startDate AND :endDate " +
           "ORDER BY ps.completedAt DESC")
    List<PracticeSession> findCompletedSessionsByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Find sessions by user and level.
     */
    List<PracticeSession> findByUserIdAndLevelId(Long userId, Long levelId);

    /**
     * Find sessions by user and topic.
     */
    List<PracticeSession> findByUserIdAndTopicId(Long userId, Long topicId);

    /**
     * Count completed sessions by user.
     */
    Long countByUserIdAndStatus(Long userId, SessionStatus status);

    /**
     * Get average score for user.
     */
    @Query("SELECT AVG(ps.score) FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.status = 'COMPLETED' " +
           "AND ps.score IS NOT NULL")
    Double getAverageScoreByUserId(@Param("userId") Long userId);

    /**
     * Get average score for user by level.
     */
    @Query("SELECT AVG(ps.score) FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.level.id = :levelId " +
           "AND ps.status = 'COMPLETED' " +
           "AND ps.score IS NOT NULL")
    Double getAverageScoreByUserIdAndLevelId(
            @Param("userId") Long userId,
            @Param("levelId") Long levelId);

    /**
     * Get total correct answers for user.
     */
    @Query("SELECT COALESCE(SUM(ps.correctAnswers), 0) FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.status = 'COMPLETED'")
    Long getTotalCorrectAnswersByUserId(@Param("userId") Long userId);

    /**
     * Get total questions answered by user.
     */
    @Query("SELECT COALESCE(SUM(ps.totalQuestions), 0) FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.status = 'COMPLETED'")
    Long getTotalQuestionsByUserId(@Param("userId") Long userId);

    /**
     * Find recent sessions for user.
     */
    @Query("SELECT ps FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "ORDER BY ps.startedAt DESC")
    List<PracticeSession> findRecentSessionsByUserId(
            @Param("userId") Long userId,
            Pageable pageable);

    /**
     * Count sessions by date for user (for streak calculation).
     */
    @Query("SELECT DATE(ps.startedAt), COUNT(ps) FROM PracticeSession ps WHERE " +
           "ps.user.id = :userId " +
           "AND ps.status = 'COMPLETED' " +
           "GROUP BY DATE(ps.startedAt) " +
           "ORDER BY DATE(ps.startedAt) DESC")
    List<Object[]> countSessionsByDateForUser(@Param("userId") Long userId);
}
