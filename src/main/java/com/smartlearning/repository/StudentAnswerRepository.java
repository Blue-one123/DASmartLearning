package com.smartlearning.repository;

import com.smartlearning.entity.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    
    /**
     * Find all answers for a specific question
     */
    List<StudentAnswer> findByQuestionId(Long questionId);
    
    /**
     * Find all answers by a specific student
     */
    @Query("SELECT sa FROM StudentAnswer sa WHERE sa.submission.student.id = :studentId")
    List<StudentAnswer> findByStudentId(@Param("studentId") Long studentId);
    
    /**
     * Find incorrect answers by a specific student
     * Requirements: 8.4
     */
    @Query("SELECT sa FROM StudentAnswer sa " +
           "WHERE sa.submission.student.id = :studentId " +
           "AND sa.isCorrect = false " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    List<StudentAnswer> findIncorrectAnswersByStudentId(@Param("studentId") Long studentId);
    
    /**
     * Find incorrect answers by student for a specific topic
     */
    @Query("SELECT sa FROM StudentAnswer sa " +
           "WHERE sa.submission.student.id = :studentId " +
           "AND sa.question.topic.id = :topicId " +
           "AND sa.isCorrect = false " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    List<StudentAnswer> findIncorrectAnswersByStudentIdAndTopicId(
        @Param("studentId") Long studentId, 
        @Param("topicId") Long topicId);
    
    /**
     * Count total answers for a question
     */
    @Query("SELECT COUNT(sa) FROM StudentAnswer sa " +
           "WHERE sa.question.id = :questionId " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    Long countByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * Count correct answers for a question
     */
    @Query("SELECT COUNT(sa) FROM StudentAnswer sa " +
           "WHERE sa.question.id = :questionId " +
           "AND sa.isCorrect = true " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    Long countCorrectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * Count incorrect answers for a question
     */
    @Query("SELECT COUNT(sa) FROM StudentAnswer sa " +
           "WHERE sa.question.id = :questionId " +
           "AND sa.isCorrect = false " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    Long countIncorrectByQuestionId(@Param("questionId") Long questionId);
    
    /**
     * Find all answers for questions in a specific topic
     */
    @Query("SELECT sa FROM StudentAnswer sa " +
           "WHERE sa.question.topic.id = :topicId " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    List<StudentAnswer> findByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Count total answers for a topic
     */
    @Query("SELECT COUNT(sa) FROM StudentAnswer sa " +
           "WHERE sa.question.topic.id = :topicId " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    Long countByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Count incorrect answers for a topic
     */
    @Query("SELECT COUNT(sa) FROM StudentAnswer sa " +
           "WHERE sa.question.topic.id = :topicId " +
           "AND sa.isCorrect = false " +
           "AND sa.submission.status IN ('SUBMITTED', 'GRADED')")
    Long countIncorrectByTopicId(@Param("topicId") Long topicId);
}
