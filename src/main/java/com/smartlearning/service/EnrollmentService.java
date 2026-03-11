package com.smartlearning.service;

import com.smartlearning.dto.EnrollmentRequestDTO;
import com.smartlearning.entity.Classroom;
import com.smartlearning.entity.EnrollmentRequest;
import com.smartlearning.entity.EnrollmentRequest.RequestStatus;
import com.smartlearning.entity.Student;
import com.smartlearning.exception.ClassroomNotFoundException;
import com.smartlearning.exception.UnauthorizedAccessException;
import com.smartlearning.repository.ClassroomRepository;
import com.smartlearning.repository.EnrollmentRequestRepository;
import com.smartlearning.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EnrollmentService {

    @Autowired
    private EnrollmentRequestRepository enrollmentRequestRepository;

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private StudentRepository studentRepository;

    /**
     * Học sinh gửi yêu cầu tham gia lớp
     */
    public EnrollmentRequestDTO requestEnrollment(Long studentId, String classCode, String message) {
        // Tìm lớp học
        Classroom classroom = classroomRepository.findByClassCode(classCode)
                .orElseThrow(() -> new RuntimeException("Mã lớp không tồn tại"));

        if (!classroom.getIsActive()) {
            throw new RuntimeException("Lớp học này đã bị vô hiệu hóa");
        }

        // Tìm học sinh
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));

        // Kiểm tra học sinh đã có lớp chưa
        if (student.getClassroom() != null) {
            throw new RuntimeException("Bạn đã tham gia lớp học khác. Vui lòng rời lớp trước khi gửi yêu cầu.");
        }

        // Kiểm tra đã có yêu cầu đang chờ chưa
        if (enrollmentRequestRepository.existsByStudentIdAndClassroomIdAndStatus(
                studentId, classroom.getId(), RequestStatus.PENDING)) {
            throw new RuntimeException("Bạn đã gửi yêu cầu tham gia lớp này. Vui lòng đợi giáo viên duyệt.");
        }

        // Tạo yêu cầu mới
        EnrollmentRequest request = new EnrollmentRequest(student, classroom);
        request.setMessage(message);
        
        EnrollmentRequest savedRequest = enrollmentRequestRepository.save(request);
        return convertToDTO(savedRequest);
    }

    /**
     * Giáo viên lấy danh sách yêu cầu đang chờ duyệt của một lớp
     */
    public List<EnrollmentRequestDTO> getPendingRequests(Long classroomId, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        List<EnrollmentRequest> requests = enrollmentRequestRepository.findPendingByClassroomId(classroomId);
        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Giáo viên lấy tất cả yêu cầu đang chờ duyệt của tất cả lớp
     */
    public List<EnrollmentRequestDTO> getAllPendingRequests(Long teacherId) {
        List<EnrollmentRequest> requests = enrollmentRequestRepository.findPendingByTeacherId(teacherId);
        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Đếm số yêu cầu đang chờ duyệt của giáo viên
     */
    public long countPendingRequests(Long teacherId) {
        return enrollmentRequestRepository.countPendingByTeacherId(teacherId);
    }

    /**
     * Đếm số yêu cầu đang chờ duyệt của một lớp
     */
    public long countPendingRequestsForClassroom(Long classroomId) {
        return enrollmentRequestRepository.countByClassroomIdAndStatus(classroomId, RequestStatus.PENDING);
    }

    /**
     * Giáo viên duyệt yêu cầu tham gia lớp
     */
    public EnrollmentRequestDTO approveRequest(Long requestId, Long teacherId) {
        EnrollmentRequest request = enrollmentRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));

        // Verify ownership
        verifyClassroomOwnership(request.getClassroom().getId(), teacherId);

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Yêu cầu này đã được xử lý");
        }

        // Kiểm tra học sinh đã có lớp chưa
        Student student = request.getStudent();
        if (student.getClassroom() != null) {
            throw new RuntimeException("Học sinh đã tham gia lớp học khác");
        }

        // Duyệt yêu cầu
        request.setStatus(RequestStatus.APPROVED);
        request.setProcessedAt(LocalDateTime.now());

        // Thêm học sinh vào lớp
        student.setClassroom(request.getClassroom());
        studentRepository.save(student);

        EnrollmentRequest savedRequest = enrollmentRequestRepository.save(request);
        return convertToDTO(savedRequest);
    }

    /**
     * Giáo viên duyệt nhiều yêu cầu cùng lúc
     */
    public int approveMultipleRequests(List<Long> requestIds, Long teacherId) {
        int approvedCount = 0;
        for (Long requestId : requestIds) {
            try {
                approveRequest(requestId, teacherId);
                approvedCount++;
            } catch (Exception e) {
                // Log error but continue with other requests
            }
        }
        return approvedCount;
    }

    /**
     * Giáo viên từ chối yêu cầu tham gia lớp
     */
    public EnrollmentRequestDTO rejectRequest(Long requestId, Long teacherId, String reason) {
        EnrollmentRequest request = enrollmentRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));

        // Verify ownership
        verifyClassroomOwnership(request.getClassroom().getId(), teacherId);

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Yêu cầu này đã được xử lý");
        }

        // Từ chối yêu cầu
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectReason(reason);
        request.setProcessedAt(LocalDateTime.now());

        EnrollmentRequest savedRequest = enrollmentRequestRepository.save(request);
        return convertToDTO(savedRequest);
    }

    /**
     * Học sinh hủy yêu cầu đang chờ
     */
    public void cancelRequest(Long requestId, Long studentId) {
        EnrollmentRequest request = enrollmentRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));

        if (!request.getStudent().getId().equals(studentId)) {
            throw new UnauthorizedAccessException("Bạn không có quyền hủy yêu cầu này");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Chỉ có thể hủy yêu cầu đang chờ duyệt");
        }

        enrollmentRequestRepository.delete(request);
    }

    /**
     * Học sinh xem các yêu cầu của mình
     */
    public List<EnrollmentRequestDTO> getStudentRequests(Long studentId) {
        List<EnrollmentRequest> requests = enrollmentRequestRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
        return requests.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Học sinh xem yêu cầu đang chờ của mình
     */
    public EnrollmentRequestDTO getPendingRequest(Long studentId) {
        return enrollmentRequestRepository.findByStudentIdAndStatus(studentId, RequestStatus.PENDING)
                .map(this::convertToDTO)
                .orElse(null);
    }

    // ==================== HELPER METHODS ====================

    private void verifyClassroomOwnership(Long classroomId, Long teacherId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));

        if (!classroom.getTeacher().getId().equals(teacherId)) {
            throw new UnauthorizedAccessException("Bạn không có quyền truy cập lớp học này");
        }
    }

    private EnrollmentRequestDTO convertToDTO(EnrollmentRequest request) {
        EnrollmentRequestDTO dto = new EnrollmentRequestDTO();
        dto.setId(request.getId());
        dto.setStudentId(request.getStudent().getId());
        dto.setStudentName(request.getStudent().getFullName());
        dto.setStudentCode(request.getStudent().getStudentCode());
        dto.setStudentAvatar(request.getStudent().getAvatar());
        dto.setClassroomId(request.getClassroom().getId());
        dto.setClassroomName(request.getClassroom().getName());
        dto.setStatus(request.getStatus().name());
        dto.setMessage(request.getMessage());
        dto.setRejectReason(request.getRejectReason());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setProcessedAt(request.getProcessedAt());
        return dto;
    }
}
