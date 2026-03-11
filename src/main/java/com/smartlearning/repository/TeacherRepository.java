package com.smartlearning.repository;

import com.smartlearning.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByTeacherCode(String teacherCode);
    
    @Query("SELECT t FROM Teacher t WHERE t.username = :username")
    Optional<Teacher> findByUsername(@Param("username") String username);
}
