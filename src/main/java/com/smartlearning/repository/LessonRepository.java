package com.smartlearning.repository;

import com.smartlearning.entity.Lesson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findBySubjectId(Long subjectId);
    
    List<Lesson> findByTopicId(Long topicId);
    
    List<Lesson> findByCreatedById(Long teacherId);
    
    List<Lesson> findByIsPublishedTrue();
    
    Page<Lesson> findByIsPublishedTrue(Pageable pageable);

    @Query("SELECT l FROM Lesson l WHERE l.isPublished = true " +
           "AND (:subjectId IS NULL OR l.subject.id = :subjectId) " +
           "AND (:topicId IS NULL OR l.topic.id = :topicId) " +
           "AND (:grade IS NULL OR l.grade = :grade) " +
           "ORDER BY l.orderIndex ASC, l.createdAt DESC")
    Page<Lesson> findPublishedWithFilters(
            @Param("subjectId") Long subjectId,
            @Param("topicId") Long topicId,
            @Param("grade") String grade,
            Pageable pageable);

    @Query("SELECT l FROM Lesson l WHERE " +
           "(:searchText IS NULL OR LOWER(l.title) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
           "AND (:subjectId IS NULL OR l.subject.id = :subjectId) " +
           "AND (:topicId IS NULL OR l.topic.id = :topicId) " +
           "AND (:creatorId IS NULL OR l.createdBy.id = :creatorId) " +
           "ORDER BY l.createdAt DESC")
    Page<Lesson> searchWithFilters(
            @Param("searchText") String searchText,
            @Param("subjectId") Long subjectId,
            @Param("topicId") Long topicId,
            @Param("creatorId") Long creatorId,
            Pageable pageable);

    @Query("SELECT l FROM Lesson l WHERE l.isPublished = true " +
           "AND (:searchText IS NULL OR LOWER(l.title) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
           "AND (:subjectId IS NULL OR l.subject.id = :subjectId) " +
           "ORDER BY l.viewCount DESC")
    Page<Lesson> findPopularLessons(
            @Param("searchText") String searchText,
            @Param("subjectId") Long subjectId,
            Pageable pageable);

    Long countBySubjectId(Long subjectId);
    
    Long countByCreatedById(Long teacherId);
}
