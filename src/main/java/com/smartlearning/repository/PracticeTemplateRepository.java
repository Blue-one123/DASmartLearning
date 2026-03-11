package com.smartlearning.repository;

import com.smartlearning.entity.PracticeTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for PracticeTemplate entity.
 * Provides methods for practice template management and selection.
 */
@Repository
public interface PracticeTemplateRepository extends JpaRepository<PracticeTemplate, Long> {

    /**
     * Find templates by practice type ID.
     */
    List<PracticeTemplate> findByPracticeTypeId(Long practiceTypeId);

    /**
     * Find templates by level ID.
     */
    List<PracticeTemplate> findByLevelId(Long levelId);

    /**
     * Find active templates by level ID.
     */
    List<PracticeTemplate> findByLevelIdAndIsActiveTrue(Long levelId);

    /**
     * Find templates by practice type and level.
     */
    List<PracticeTemplate> findByPracticeTypeIdAndLevelId(Long practiceTypeId, Long levelId);

    /**
     * Find active templates by practice type and level.
     */
    List<PracticeTemplate> findByPracticeTypeIdAndLevelIdAndIsActiveTrue(Long practiceTypeId, Long levelId);

    /**
     * Find templates applicable for a specific difficulty.
     * Requirements: 16.3 - Select templates based on userDifficulty
     */
    @Query("SELECT pt FROM PracticeTemplate pt WHERE " +
           "pt.level.id = :levelId " +
           "AND pt.isActive = true " +
           "AND pt.minDifficulty <= :difficulty " +
           "AND pt.maxDifficulty >= :difficulty")
    List<PracticeTemplate> findByLevelIdAndDifficulty(
            @Param("levelId") Long levelId,
            @Param("difficulty") Integer difficulty);

    /**
     * Find templates by practice type applicable for a specific difficulty.
     * Requirements: 16.4, 16.5, 16.6 - Template selection by difficulty
     */
    @Query("SELECT pt FROM PracticeTemplate pt WHERE " +
           "pt.practiceType.id = :practiceTypeId " +
           "AND pt.level.id = :levelId " +
           "AND pt.isActive = true " +
           "AND pt.minDifficulty <= :difficulty " +
           "AND pt.maxDifficulty >= :difficulty")
    List<PracticeTemplate> findByPracticeTypeIdAndLevelIdAndDifficulty(
            @Param("practiceTypeId") Long practiceTypeId,
            @Param("levelId") Long levelId,
            @Param("difficulty") Integer difficulty);

    /**
     * Find templates by practice type code and level.
     */
    @Query("SELECT pt FROM PracticeTemplate pt WHERE " +
           "pt.practiceType.code = :practiceTypeCode " +
           "AND pt.level.id = :levelId " +
           "AND pt.isActive = true")
    List<PracticeTemplate> findByPracticeTypeCodeAndLevelId(
            @Param("practiceTypeCode") String practiceTypeCode,
            @Param("levelId") Long levelId);

    /**
     * Find all active templates.
     */
    List<PracticeTemplate> findByIsActiveTrue();

    /**
     * Find templates for easy difficulty (1-2) - MC_MEANING and MATCHING preferred.
     * Requirements: 16.4
     */
    @Query("SELECT pt FROM PracticeTemplate pt WHERE " +
           "pt.level.id = :levelId " +
           "AND pt.isActive = true " +
           "AND pt.practiceType.code IN ('MC_MEANING', 'MATCHING') " +
           "AND pt.minDifficulty <= 2 " +
           "AND pt.maxDifficulty >= 1")
    List<PracticeTemplate> findEasyDifficultyTemplates(@Param("levelId") Long levelId);

    /**
     * Find templates for medium difficulty (3) - VI_TO_EN preferred.
     * Requirements: 16.5
     */
    @Query("SELECT pt FROM PracticeTemplate pt WHERE " +
           "pt.level.id = :levelId " +
           "AND pt.isActive = true " +
           "AND pt.practiceType.code = 'VI_TO_EN' " +
           "AND pt.minDifficulty <= 3 " +
           "AND pt.maxDifficulty >= 3")
    List<PracticeTemplate> findMediumDifficultyTemplates(@Param("levelId") Long levelId);

    /**
     * Find templates for hard difficulty (4) - LISTEN_WRITE and FILL_BLANK preferred.
     * Requirements: 16.6
     */
    @Query("SELECT pt FROM PracticeTemplate pt WHERE " +
           "pt.level.id = :levelId " +
           "AND pt.isActive = true " +
           "AND pt.practiceType.code IN ('LISTEN_WRITE', 'FILL_BLANK') " +
           "AND pt.minDifficulty <= 4 " +
           "AND pt.maxDifficulty >= 4")
    List<PracticeTemplate> findHardDifficultyTemplates(@Param("levelId") Long levelId);

    /**
     * Count templates by practice type ID.
     */
    Long countByPracticeTypeId(Long practiceTypeId);
}
