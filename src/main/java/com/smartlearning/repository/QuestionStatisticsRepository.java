package com.smartlearning.repository;

import com.smartlearning.entity.QuestionStatistics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionStatisticsRepository extends JpaRepository<QuestionStatistics, Long> {
    
    /**
     * Tìm statistics theo question ID
     */
    Optional<QuestionStatistics> findByQuestionId(Long questionId);
    
    /**
     * Kiểm tra xem question có statistics chưa
     */
    boolean existsByQuestionId(Long questionId);
    
    /**
     * Tìm các câu hỏi có tỷ lệ sai cao nhất
     * Requirements: 8.2
     */
    @Query("SELECT qs FROM QuestionStatistics qs WHERE qs.totalAttempts > 0 " +
           "ORDER BY qs.incorrectPercentage DESC")
    List<QuestionStatistics> findMostMissedQuestions();
    
    /**
     * Tìm các câu hỏi có tỷ lệ sai cao nhất với limit
     */
    @Query("SELECT qs FROM QuestionStatistics qs WHERE qs.totalAttempts > 0 " +
           "ORDER BY qs.incorrectPercentage DESC LIMIT :limit")
    List<QuestionStatistics> findTopMostMissedQuestions(@Param("limit") int limit);
    
    /**
     * Thống kê tổng hợp theo subject
     * Requirements: 8.2
     */
    @Query("SELECT qs FROM QuestionStatistics qs WHERE qs.question.subject.id = :subjectId")
    List<QuestionStatistics> findBySubjectId(@Param("subjectId") Long subjectId);
    
    /**
     * Thống kê tổng hợp theo topic
     * Requirements: 8.3
     */
    @Query("SELECT qs FROM QuestionStatistics qs WHERE qs.question.topic.id = :topicId")
    List<QuestionStatistics> findByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Tính tổng số attempts cho một topic
     */
    @Query("SELECT SUM(qs.totalAttempts) FROM QuestionStatistics qs " +
           "WHERE qs.question.topic.id = :topicId")
    Long sumTotalAttemptsByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Tính tổng số incorrect attempts cho một topic
     */
    @Query("SELECT SUM(qs.incorrectAttempts) FROM QuestionStatistics qs " +
           "WHERE qs.question.topic.id = :topicId")
    Long sumIncorrectAttemptsByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Tính tỷ lệ trung bình incorrect percentage theo topic
     */
    @Query("SELECT AVG(qs.incorrectPercentage) FROM QuestionStatistics qs " +
           "WHERE qs.question.topic.id = :topicId AND qs.totalAttempts > 0")
    Double averageIncorrectPercentageByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Tính tổng số attempts cho một subject
     */
    @Query("SELECT SUM(qs.totalAttempts) FROM QuestionStatistics qs " +
           "WHERE qs.question.subject.id = :subjectId")
    Long sumTotalAttemptsBySubjectId(@Param("subjectId") Long subjectId);
    
    /**
     * Tìm statistics theo difficulty level
     */
    @Query("SELECT qs FROM QuestionStatistics qs " +
           "WHERE qs.question.difficulty = :difficulty")
    List<QuestionStatistics> findByDifficulty(
        @Param("difficulty") com.smartlearning.entity.Question.Difficulty difficulty);
    
    /**
     * Tìm statistics theo cognitive level
     */
    @Query("SELECT qs FROM QuestionStatistics qs " +
           "WHERE qs.question.cognitiveLevel = :cognitiveLevel")
    List<QuestionStatistics> findByCognitiveLevel(
        @Param("cognitiveLevel") com.smartlearning.entity.Question.CognitiveLevel cognitiveLevel);
    
    /**
     * Đếm số câu hỏi có incorrect percentage trên một ngưỡng
     */
    @Query("SELECT COUNT(qs) FROM QuestionStatistics qs " +
           "WHERE qs.incorrectPercentage >= :threshold AND qs.totalAttempts > 0")
    Long countQuestionsAboveIncorrectThreshold(@Param("threshold") Double threshold);
}
