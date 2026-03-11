package com.smartlearning.repository;

import com.smartlearning.entity.Classroom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    Optional<Classroom> findByClassCode(String classCode);
    List<Classroom> findByTeacherId(Long teacherId);
    List<Classroom> findByGrade(String grade);
    
    // Find classroom with students using JOIN FETCH to avoid N+1 queries
    @Query("SELECT c FROM Classroom c " +
           "LEFT JOIN FETCH c.students " +
           "WHERE c.id = :id")
    Optional<Classroom> findByIdWithStudents(@Param("id") Long id);
    
    // Find classrooms by teacher and active status
    List<Classroom> findByTeacherIdAndIsActive(Long teacherId, Boolean isActive);
    
    // Get classroom with statistics (student count, tests count)
    @Query("SELECT c FROM Classroom c " +
           "LEFT JOIN FETCH c.students " +
           "LEFT JOIN FETCH c.tests " +
           "WHERE c.id = :id")
    Optional<Classroom> findByIdWithStatistics(@Param("id") Long id);
    
    // Find classrooms by teacher and grade (for publishing test to same grade classes)
    List<Classroom> findByTeacherIdAndGradeAndIsActive(Long teacherId, String grade, Boolean isActive);
}
