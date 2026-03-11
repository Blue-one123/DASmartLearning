package com.smartlearning.repository;

import com.smartlearning.entity.DetailedAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DetailedAnswerRepository extends JpaRepository<DetailedAnswer, Long> {
    
    /**
     * Tìm detailed answer theo question ID
     */
    Optional<DetailedAnswer> findByQuestionId(Long questionId);
    
    /**
     * Kiểm tra xem question có detailed answer chưa
     */
    boolean existsByQuestionId(Long questionId);
    
    /**
     * Xóa detailed answer theo question ID
     */
    void deleteByQuestionId(Long questionId);
    
    /**
     * Tìm tất cả detailed answers có hình ảnh
     */
    @Query("SELECT da FROM DetailedAnswer da WHERE da.imageUrl IS NOT NULL")
    java.util.List<DetailedAnswer> findAllWithImages();
    
    /**
     * Tìm detailed answers theo subject ID (thông qua question)
     */
    @Query("SELECT da FROM DetailedAnswer da WHERE da.question.subject.id = :subjectId")
    java.util.List<DetailedAnswer> findBySubjectId(@Param("subjectId") Long subjectId);
    
    /**
     * Tìm detailed answers theo topic ID (thông qua question)
     */
    @Query("SELECT da FROM DetailedAnswer da WHERE da.question.topic.id = :topicId")
    java.util.List<DetailedAnswer> findByTopicId(@Param("topicId") Long topicId);
    
    /**
     * Đếm số lượng detailed answers theo question type
     */
    @Query("SELECT COUNT(da) FROM DetailedAnswer da WHERE da.question.type = :questionType")
    Long countByQuestionType(@Param("questionType") com.smartlearning.entity.Question.QuestionType questionType);
}
