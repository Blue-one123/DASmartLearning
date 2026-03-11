package com.smartlearning.repository;

import com.smartlearning.entity.EnrollmentRequest;
import com.smartlearning.entity.EnrollmentRequest.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRequestRepository extends JpaRepository<EnrollmentRequest, Long> {
    
    /**
     * Tìm yêu cầu theo học sinh và lớp học
     */
    Optional<EnrollmentRequest> findByStudentIdAndClassroomId(Long studentId, Long classroomId);
    
    /**
     * Tìm yêu cầu đang chờ duyệt của một lớp
     */
    List<EnrollmentRequest> findByClassroomIdAndStatus(Long classroomId, RequestStatus status);
    
    /**
     * Tìm tất cả yêu cầu của một lớp
     */
    List<EnrollmentRequest> findByClassroomIdOrderByCreatedAtDesc(Long classroomId);
    
    /**
     * Tìm yêu cầu đang chờ duyệt của một lớp (sắp xếp theo thời gian)
     */
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.classroom.id = :classroomId AND er.status = 'PENDING' ORDER BY er.createdAt ASC")
    List<EnrollmentRequest> findPendingByClassroomId(@Param("classroomId") Long classroomId);
    
    /**
     * Đếm số yêu cầu đang chờ duyệt của một lớp
     */
    long countByClassroomIdAndStatus(Long classroomId, RequestStatus status);
    
    /**
     * Đếm số yêu cầu đang chờ duyệt của tất cả lớp của một giáo viên
     */
    @Query("SELECT COUNT(er) FROM EnrollmentRequest er WHERE er.classroom.teacher.id = :teacherId AND er.status = 'PENDING'")
    long countPendingByTeacherId(@Param("teacherId") Long teacherId);
    
    /**
     * Tìm tất cả yêu cầu đang chờ duyệt của tất cả lớp của một giáo viên
     */
    @Query("SELECT er FROM EnrollmentRequest er WHERE er.classroom.teacher.id = :teacherId AND er.status = 'PENDING' ORDER BY er.createdAt ASC")
    List<EnrollmentRequest> findPendingByTeacherId(@Param("teacherId") Long teacherId);
    
    /**
     * Tìm yêu cầu của một học sinh
     */
    List<EnrollmentRequest> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    
    /**
     * Tìm yêu cầu đang chờ của một học sinh
     */
    Optional<EnrollmentRequest> findByStudentIdAndStatus(Long studentId, RequestStatus status);
    
    /**
     * Kiểm tra học sinh đã có yêu cầu đang chờ cho lớp này chưa
     */
    boolean existsByStudentIdAndClassroomIdAndStatus(Long studentId, Long classroomId, RequestStatus status);
}
