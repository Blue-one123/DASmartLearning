package com.smartlearning.repository;

import com.smartlearning.entity.TestSubmission;
import com.smartlearning.entity.TestSubmission.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestSubmissionRepository extends JpaRepository<TestSubmission, Long> {
    List<TestSubmission> findByStudentId(Long studentId);
    List<TestSubmission> findByTestId(Long testId);
    
    /**
     * Find submission by ID with answers, selected options, and test eagerly loaded
     */
    @Query("SELECT DISTINCT ts FROM TestSubmission ts " +
           "LEFT JOIN FETCH ts.answers a " +
           "LEFT JOIN FETCH a.selectedOption " +
           "LEFT JOIN FETCH a.question q " +
           "LEFT JOIN FETCH q.options " +
           "LEFT JOIN FETCH ts.test " +
           "WHERE ts.id = :id")
    Optional<TestSubmission> findByIdWithAnswers(@Param("id") Long id);
    
    /**
     * Find submission by student and test
     */
    Optional<TestSubmission> findByStudentIdAndTestId(Long studentId, Long testId);
    
    /**
     * Check if student has submitted a test (status is SUBMITTED or GRADED)
     */
    @Query("SELECT CASE WHEN COUNT(ts) > 0 THEN true ELSE false END FROM TestSubmission ts " +
           "WHERE ts.student.id = :studentId AND ts.test.id = :testId " +
           "AND ts.status IN ('SUBMITTED', 'GRADED')")
    boolean hasStudentSubmittedTest(@Param("studentId") Long studentId, @Param("testId") Long testId);
    
    /**
     * Find all submitted or graded submissions for a student
     */
    List<TestSubmission> findByStudentIdAndStatusIn(Long studentId, List<SubmissionStatus> statuses);
    
    /**
     * Check if a question was answered by a student in any submitted test
     */
    @Query("SELECT CASE WHEN COUNT(sa) > 0 THEN true ELSE false END FROM StudentAnswer sa " +
           "WHERE sa.submission.student.id = :studentId AND sa.question.id = :questionId " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    boolean hasStudentAnsweredQuestion(@Param("studentId") Long studentId, @Param("questionId") Long questionId);
}
