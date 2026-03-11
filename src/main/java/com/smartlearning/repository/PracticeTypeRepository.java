package com.smartlearning.repository;

import com.smartlearning.entity.PracticeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PracticeType entity.
 * Provides methods for practice type management.
 */
@Repository
public interface PracticeTypeRepository extends JpaRepository<PracticeType, Long> {

    /**
     * Find practice type by code.
     */
    Optional<PracticeType> findByCode(String code);

    /**
     * Find all active practice types.
     * Requirements: 15.3 - Include/exclude practice types from review sessions
     */
    List<PracticeType> findByIsActiveTrue();

    /**
     * Find all practice types ordered by name.
     */
    List<PracticeType> findAllByOrderByNameAsc();

    /**
     * Check if practice type code exists.
     */
    boolean existsByCode(String code);

    /**
     * Check if practice type code exists excluding a specific type.
     */
    boolean existsByCodeAndIdNot(String code, Long id);
}
