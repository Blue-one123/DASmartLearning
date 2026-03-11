package com.smartlearning.repository;

import com.smartlearning.entity.VocabularyLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VocabularyLevelRepository extends JpaRepository<VocabularyLevel, Long> {

    List<VocabularyLevel> findByIsActiveTrue();

    List<VocabularyLevel> findAllByOrderByOrderIndexAsc();

    List<VocabularyLevel> findByIsActiveTrueOrderByOrderIndexAsc();

    Optional<VocabularyLevel> findByCode(String code);
}