package com.smartlearning.repository;

import com.smartlearning.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    // Existing methods
    List<Question> findBySubjectId(Long subjectId);
    List<Question> findByTopicId(Long topicId);
    List<Question> findByCreatedById(Long teacherId);
    List<Question> findByGrade(String grade);
    
    /**
     * Lọc theo môn học với pagination
     * Requirements: 5.2
     */
    Page<Question> findBySubjectId(Long subjectId, Pageable pageable);
    
    /**
     * Lọc theo môn học và teacher
     */
    List<Question> findBySubjectIdAndCreatedById(Long subjectId, Long teacherId);
    
    /**
     * Lọc theo độ khó
     * Requirements: 5.3
     */
    List<Question> findByDifficulty(Question.Difficulty difficulty);
    
    /**
     * Lọc theo độ khó với pagination
     */
    Page<Question> findByDifficulty(Question.Difficulty difficulty, Pageable pageable);
    
    /**
     * Lọc theo độ khó và subject
     */
    List<Question> findByDifficultyAndSubjectId(Question.Difficulty difficulty, Long subjectId);
    
    /**
     * Lọc theo chủ đề với pagination
     */
    Page<Question> findByTopicId(Long topicId, Pageable pageable);
    
    /**
     * Lọc theo chủ đề và độ khó
     */
    List<Question> findByTopicIdAndDifficulty(Long topicId, Question.Difficulty difficulty);
    
    /**
     * Lọc theo cognitive level
     */
    List<Question> findByCognitiveLevel(Question.CognitiveLevel cognitiveLevel);
    
    /**
     * Lọc theo question type
     */
    List<Question> findByType(Question.QuestionType type);
    
    /**
     * Tìm kiếm theo nội dung câu hỏi (full-text search)
     * Requirements: 5.4
     */
    @Query("SELECT q FROM Question q WHERE LOWER(q.content) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    List<Question> searchByContent(@Param("searchText") String searchText);
    
    /**
     * Tìm kiếm theo nội dung với pagination
     */
    @Query("SELECT q FROM Question q WHERE LOWER(q.content) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    Page<Question> searchByContent(@Param("searchText") String searchText, Pageable pageable);
    
    /**
     * Tìm kiếm theo nội dung và subject
     */
    @Query("SELECT q FROM Question q WHERE LOWER(q.content) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
           "AND q.subject.id = :subjectId")
    List<Question> searchByContentAndSubject(@Param("searchText") String searchText, 
                                             @Param("subjectId") Long subjectId);
    
    /**
     * Tìm kiếm theo nội dung, subject và difficulty
     */
    @Query("SELECT q FROM Question q WHERE LOWER(q.content) LIKE LOWER(CONCAT('%', :searchText, '%')) " +
           "AND q.subject.id = :subjectId AND q.difficulty = :difficulty")
    List<Question> searchByContentSubjectAndDifficulty(@Param("searchText") String searchText,
                                                        @Param("subjectId") Long subjectId,
                                                        @Param("difficulty") Question.Difficulty difficulty);
    
    /**
     * Tìm kiếm nâng cao với nhiều filters
     */
    @Query("SELECT q FROM Question q WHERE " +
           "(:searchText IS NULL OR LOWER(q.content) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
           "AND (:subjectId IS NULL OR q.subject.id = :subjectId) " +
           "AND (:topicId IS NULL OR q.topic.id = :topicId) " +
           "AND (:difficulty IS NULL OR q.difficulty = :difficulty) " +
           "AND (:cognitiveLevel IS NULL OR q.cognitiveLevel = :cognitiveLevel) " +
           "AND (:type IS NULL OR q.type = :type) " +
           "AND (:teacherId IS NULL OR q.createdBy.id = :teacherId)")
    Page<Question> searchWithFilters(@Param("searchText") String searchText,
                                     @Param("subjectId") Long subjectId,
                                     @Param("topicId") Long topicId,
                                     @Param("difficulty") Question.Difficulty difficulty,
                                     @Param("cognitiveLevel") Question.CognitiveLevel cognitiveLevel,
                                     @Param("type") Question.QuestionType type,
                                     @Param("teacherId") Long teacherId,
                                     Pageable pageable);
    
    /**
     * Tìm câu hỏi chưa được sử dụng trong test
     */
    List<Question> findByIsUsedInTest(Boolean isUsedInTest);
    
    /**
     * Tìm câu hỏi chưa được sử dụng trong test theo subject và difficulty
     */
    List<Question> findByIsUsedInTestAndSubjectIdAndDifficulty(Boolean isUsedInTest, 
                                                                Long subjectId, 
                                                                Question.Difficulty difficulty);
    
    /**
     * Đếm số câu hỏi theo subject
     */
    Long countBySubjectId(Long subjectId);
    
    /**
     * Đếm số câu hỏi theo topic
     */
    Long countByTopicId(Long topicId);
    
    /**
     * Đếm số câu hỏi theo difficulty
     */
    Long countByDifficulty(Question.Difficulty difficulty);
    
    /**
     * Tìm câu hỏi theo nhiều topics
     */
    @Query("SELECT q FROM Question q WHERE q.topic.id IN :topicIds")
    List<Question> findByTopicIdIn(@Param("topicIds") List<Long> topicIds);
    
    /**
     * Tìm câu hỏi có detailed answer
     */
    @Query("SELECT q FROM Question q WHERE q.detailedAnswer IS NOT NULL")
    List<Question> findQuestionsWithDetailedAnswer();
    
    /**
     * Tìm câu hỏi không có detailed answer
     */
    @Query("SELECT q FROM Question q WHERE q.detailedAnswer IS NULL")
    List<Question> findQuestionsWithoutDetailedAnswer();
}
