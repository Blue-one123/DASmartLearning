package com.smartlearning.repository;

import com.smartlearning.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    List<Test> findByTeacherId(Long teacherId);
    List<Test> findByClassroomId(Long classroomId);
    List<Test> findBySubjectId(Long subjectId);
    
    /**
     * Find test by ID with questions eagerly loaded
     */
    @Query("SELECT DISTINCT t FROM Test t " +
           "LEFT JOIN FETCH t.questions " +
           "WHERE t.id = :id")
    Optional<Test> findByIdWithQuestions(@Param("id") Long id);
    
    /**
     * Find test by ID with questions and options eagerly loaded
     * Note: Due to Hibernate limitations with multiple bag fetches,
     * we fetch questions first, then options are loaded separately
     */
    @Query("SELECT DISTINCT t FROM Test t " +
           "LEFT JOIN FETCH t.questions q " +
           "LEFT JOIN FETCH q.options " +
           "WHERE t.id = :id")
    Optional<Test> findByIdWithQuestionsAndOptions(@Param("id") Long id);
}
