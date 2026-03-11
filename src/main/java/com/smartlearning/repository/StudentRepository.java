package com.smartlearning.repository;

import com.smartlearning.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentCode(String studentCode);
    List<Student> findByClassroomId(Long classroomId);
    
    // For leaderboard - sort students by total XP descending
    List<Student> findByClassroomIdOrderByTotalXPDesc(Long classroomId);
    
    // Search students in a classroom by name
    @Query("SELECT s FROM Student s WHERE s.classroom.id = :classroomId " +
           "AND (LOWER(s.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Student> searchInClassroom(@Param("classroomId") Long classroomId, 
                                   @Param("search") String search);
    
    // Get student with test submissions for detailed profile
    @Query("SELECT DISTINCT s FROM Student s " +
           "LEFT JOIN FETCH s.testSubmissions ts " +
           "LEFT JOIN FETCH ts.test " +
           "WHERE s.id = :studentId")
    Optional<Student> findByIdWithTestSubmissions(@Param("studentId") Long studentId);
}
