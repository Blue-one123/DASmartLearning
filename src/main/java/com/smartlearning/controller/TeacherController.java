package com.smartlearning.controller;

import com.smartlearning.dto.*;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.Test;
import com.smartlearning.entity.User;
import com.smartlearning.repository.*;
import com.smartlearning.service.ClassroomService;
import com.smartlearning.service.EnrollmentService;
import com.smartlearning.service.StudentProfileService;
import com.smartlearning.validation.ValidPeriod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teacher")
@PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
@Validated
public class TeacherController {
    
    private final QuestionRepository questionRepository;
    private final TestRepository testRepository;
    private final UserRepository userRepository;
    private final ClassroomService classroomService;
    private final StudentProfileService studentProfileService;
    private final StudentAnswerRepository studentAnswerRepository;
    private final TestSubmissionRepository testSubmissionRepository;
    private final EnrollmentService enrollmentService;

    @Autowired
    public TeacherController(QuestionRepository questionRepository, TestRepository testRepository, 
            UserRepository userRepository, ClassroomService classroomService, 
            StudentProfileService studentProfileService, StudentAnswerRepository studentAnswerRepository,
            TestSubmissionRepository testSubmissionRepository, EnrollmentService enrollmentService) {
        this.questionRepository = questionRepository;
        this.testRepository = testRepository;
        this.userRepository = userRepository;
        this.classroomService = classroomService;
        this.studentProfileService = studentProfileService;
        this.studentAnswerRepository = studentAnswerRepository;
        this.testSubmissionRepository = testSubmissionRepository;
        this.enrollmentService = enrollmentService;
    }
    
    // ==================== CLASSROOM MANAGEMENT ENDPOINTS ====================
    
    /**
     * Create a new classroom
     * POST /teacher/classrooms
     */
    @PostMapping("/classrooms")
    public ResponseEntity<?> createClassroom(
            @Valid @RequestBody CreateClassroomRequest request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            ClassroomDTO classroom = classroomService.createClassroom(request, teacherId);
            return ResponseEntity.ok(ApiResponse.success("Tạo lớp học thành công", classroom));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi khi tạo lớp học: " + e.getMessage()));
        }
    }
    
    /**
     * Get teacher's classrooms with optional filter
     * GET /teacher/classrooms?isActive=true
     */
    @GetMapping("/classrooms")
    public ResponseEntity<?> getMyClassrooms(
            @RequestParam(required = false) Boolean isActive,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            List<ClassroomDTO> classrooms;
            
            if (isActive != null) {
                classrooms = classroomService.getTeacherClassroomsByStatus(teacherId, isActive);
            } else {
                classrooms = classroomService.getTeacherClassrooms(teacherId);
            }
            
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách lớp học thành công", classrooms));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi khi lấy danh sách lớp học: " + e.getMessage()));
        }
    }
    
    /**
     * Get classroom detail with students
     * GET /teacher/classrooms/{id}
     */
    @GetMapping("/classrooms/{id}")
    public ResponseEntity<?> getClassroomDetail(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        ClassroomDTO classroom = classroomService.getClassroomDetail(id, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin lớp học thành công", classroom));
    }
    
    /**
     * Update classroom information
     * PUT /teacher/classrooms/{id}
     */
    @PutMapping("/classrooms/{id}")
    public ResponseEntity<?> updateClassroom(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            @Valid @RequestBody UpdateClassroomRequest request,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        ClassroomDTO classroom = classroomService.updateClassroom(id, request, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật lớp học thành công", classroom));
    }
    
    /**
     * Toggle classroom active status
     * PATCH /teacher/classrooms/{id}/status
     */
    @PatchMapping("/classrooms/{id}/status")
    public ResponseEntity<?> toggleClassroomStatus(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            @RequestParam @NotNull(message = "Trạng thái không được để trống") Boolean isActive,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        ClassroomDTO classroom = classroomService.toggleClassroomStatus(id, isActive, teacherId);
        String message = isActive ? "Kích hoạt lớp học thành công" : "Vô hiệu hóa lớp học thành công";
        return ResponseEntity.ok(ApiResponse.success(message, classroom));
    }
    
    // ==================== STUDENT MANAGEMENT ENDPOINTS ====================
    
    /**
     * Get students in classroom with optional search
     * GET /teacher/classrooms/{id}/students?search=keyword
     * Note: Search query is sanitized in the service layer to prevent injection attacks
     */
    @GetMapping("/classrooms/{id}/students")
    public ResponseEntity<?> getClassroomStudents(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            @RequestParam(required = false) String search,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        List<StudentSummaryDTO> students;
        
        if (search != null && !search.trim().isEmpty()) {
            students = classroomService.searchStudents(id, search, teacherId);
        } else {
            students = classroomService.getClassroomStudents(id, teacherId);
        }
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách học sinh thành công", students));
    }
    
    /**
     * Remove student from classroom
     * DELETE /teacher/classrooms/{id}/students/{studentId}
     */
    @DeleteMapping("/classrooms/{id}/students/{studentId}")
    public ResponseEntity<?> removeStudent(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            @PathVariable @NotNull @Positive(message = "ID học sinh phải là số dương") Long studentId,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        classroomService.removeStudentFromClassroom(id, studentId, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Xóa học sinh khỏi lớp thành công", null));
    }
    
    /**
     * Get detailed student profile
     * GET /teacher/students/{id}/profile?classroomId=123
     */
    @GetMapping("/students/{id}/profile")
    public ResponseEntity<?> getStudentProfile(
            @PathVariable @NotNull @Positive(message = "ID học sinh phải là số dương") Long id,
            @RequestParam @NotNull @Positive(message = "ID lớp học phải là số dương") Long classroomId,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        // Verify teacher owns the classroom
        classroomService.verifyClassroomOwnership(classroomId, teacherId);
        
        StudentProfileDTO profile = studentProfileService.getStudentProfile(id, classroomId);
        return ResponseEntity.ok(ApiResponse.success("Lấy hồ sơ học sinh thành công", profile));
    }
    
    // ==================== ENROLLMENT REQUEST MANAGEMENT ====================
    
    /**
     * Get all pending enrollment requests for teacher's classrooms
     * GET /teacher/enrollment-requests
     */
    @GetMapping("/enrollment-requests")
    public ResponseEntity<?> getAllPendingEnrollmentRequests(Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            List<EnrollmentRequestDTO> requests = enrollmentService.getAllPendingRequests(teacherId);
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách yêu cầu thành công", requests));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Get pending enrollment requests count for teacher
     * GET /teacher/enrollment-requests/count
     */
    @GetMapping("/enrollment-requests/count")
    public ResponseEntity<?> getPendingEnrollmentRequestsCount(Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            long count = enrollmentService.countPendingRequests(teacherId);
            return ResponseEntity.ok(ApiResponse.success("Lấy số lượng yêu cầu thành công", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Get pending enrollment requests for a specific classroom
     * GET /teacher/classrooms/{id}/enrollment-requests
     */
    @GetMapping("/classrooms/{id}/enrollment-requests")
    public ResponseEntity<?> getClassroomEnrollmentRequests(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            List<EnrollmentRequestDTO> requests = enrollmentService.getPendingRequests(id, teacherId);
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách yêu cầu thành công", requests));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Approve an enrollment request
     * POST /teacher/enrollment-requests/{id}/approve
     */
    @PostMapping("/enrollment-requests/{id}/approve")
    public ResponseEntity<?> approveEnrollmentRequest(
            @PathVariable @NotNull @Positive(message = "ID yêu cầu phải là số dương") Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            EnrollmentRequestDTO result = enrollmentService.approveRequest(id, teacherId);
            return ResponseEntity.ok(ApiResponse.success("Đã duyệt học sinh vào lớp", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Approve multiple enrollment requests
     * POST /teacher/enrollment-requests/approve-multiple
     */
    @PostMapping("/enrollment-requests/approve-multiple")
    public ResponseEntity<?> approveMultipleEnrollmentRequests(
            @RequestBody java.util.Map<String, Object> request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            @SuppressWarnings("unchecked")
            List<Number> requestIds = (List<Number>) request.get("requestIds");
            
            if (requestIds == null || requestIds.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Vui lòng chọn ít nhất một yêu cầu"));
            }
            
            List<Long> ids = requestIds.stream().map(Number::longValue).toList();
            int approvedCount = enrollmentService.approveMultipleRequests(ids, teacherId);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Đã duyệt " + approvedCount + "/" + ids.size() + " yêu cầu", approvedCount));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Reject an enrollment request
     * POST /teacher/enrollment-requests/{id}/reject
     */
    @PostMapping("/enrollment-requests/{id}/reject")
    public ResponseEntity<?> rejectEnrollmentRequest(
            @PathVariable @NotNull @Positive(message = "ID yêu cầu phải là số dương") Long id,
            @RequestBody(required = false) java.util.Map<String, String> request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            String reason = request != null ? request.get("reason") : null;
            EnrollmentRequestDTO result = enrollmentService.rejectRequest(id, teacherId, reason);
            return ResponseEntity.ok(ApiResponse.success("Đã từ chối yêu cầu", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    // ==================== STATISTICS ENDPOINTS ====================
    
    /**
     * Get classroom statistics
     * GET /teacher/classrooms/{id}/stats
     */
    @GetMapping("/classrooms/{id}/stats")
    public ResponseEntity<?> getClassroomStats(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        ClassroomStatsDTO stats = classroomService.getClassroomStats(id, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê lớp học thành công", stats));
    }
    
    /**
     * Get classroom leaderboard with period filter
     * GET /teacher/classrooms/{id}/leaderboard?period=week
     */
    @GetMapping("/classrooms/{id}/leaderboard")
    public ResponseEntity<?> getClassroomLeaderboard(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            @RequestParam(defaultValue = "all") @ValidPeriod String period,
            Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        List<LeaderboardDTO> leaderboard = classroomService.getLeaderboard(id, period, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Lấy bảng xếp hạng thành công", leaderboard));
    }
    
    /**
     * Get student performance analysis
     * GET /teacher/classrooms/{classroomId}/students/{studentId}/analysis
     */
    @GetMapping("/classrooms/{classroomId}/students/{studentId}/analysis")
    public ResponseEntity<?> getStudentAnalysis(
            @PathVariable @NotNull @Positive Long classroomId,
            @PathVariable @NotNull @Positive Long studentId,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            classroomService.verifyClassroomOwnership(classroomId, teacherId);
            
            java.util.Map<String, Object> analysis = buildStudentAnalysis(studentId, classroomId);
            return ResponseEntity.ok(ApiResponse.success("Lấy phân tích học sinh thành công", analysis));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    // ==================== CLASSROOM TESTS MANAGEMENT ====================
    
    /**
     * Get tests assigned to a classroom
     * GET /teacher/classrooms/{id}/tests
     */
    @GetMapping("/classrooms/{id}/tests")
    public ResponseEntity<?> getClassroomTests(
            @PathVariable @NotNull @Positive(message = "ID lớp học phải là số dương") Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            classroomService.verifyClassroomOwnership(id, teacherId);
            
            List<Test> tests = testRepository.findByClassroomId(id);
            
            List<java.util.Map<String, Object>> testDTOs = tests.stream().map(test -> {
                java.util.Map<String, Object> dto = new java.util.HashMap<>();
                dto.put("id", test.getId());
                dto.put("title", test.getTitle());
                dto.put("description", test.getDescription());
                dto.put("duration", test.getDuration());
                dto.put("totalPoints", test.getTotalPoints());
                dto.put("status", test.getStatus());
                dto.put("startTime", test.getStartTime());
                dto.put("endTime", test.getEndTime());
                dto.put("questionCount", test.getQuestions() != null ? test.getQuestions().size() : 0);
                
                if (test.getSubject() != null) {
                    java.util.Map<String, Object> subject = new java.util.HashMap<>();
                    subject.put("id", test.getSubject().getId());
                    subject.put("name", test.getSubject().getName());
                    dto.put("subject", subject);
                }
                return dto;
            }).toList();
            
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bài kiểm tra thành công", testDTOs));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Assign a test to a classroom
     * POST /teacher/classrooms/{classroomId}/tests/{testId}
     */
    @PostMapping("/classrooms/{classroomId}/tests/{testId}")
    public ResponseEntity<?> assignTestToClassroom(
            @PathVariable @NotNull @Positive Long classroomId,
            @PathVariable @NotNull @Positive Long testId,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            classroomService.verifyClassroomOwnership(classroomId, teacherId);
            
            Test test = testRepository.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền gán bài kiểm tra này"));
            }
            
            if (test.getClassroom() != null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Bài kiểm tra đã được gán cho lớp khác"));
            }
            
            var classroom = new com.smartlearning.entity.Classroom();
            classroom.setId(classroomId);
            test.setClassroom(classroom);
            testRepository.save(test);
            
            return ResponseEntity.ok(ApiResponse.success("Gán bài kiểm tra thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Remove a test from a classroom
     * DELETE /teacher/classrooms/{classroomId}/tests/{testId}
     */
    @DeleteMapping("/classrooms/{classroomId}/tests/{testId}")
    public ResponseEntity<?> removeTestFromClassroom(
            @PathVariable @NotNull @Positive Long classroomId,
            @PathVariable @NotNull @Positive Long testId,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            classroomService.verifyClassroomOwnership(classroomId, teacherId);
            
            Test test = testRepository.findById(testId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền gỡ bài kiểm tra này"));
            }
            
            if (test.getStatus() == Test.TestStatus.ONGOING) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Không thể gỡ bài kiểm tra đang diễn ra"));
            }
            
            test.setClassroom(null);
            testRepository.save(test);
            
            return ResponseEntity.ok(ApiResponse.success("Gỡ bài kiểm tra thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Publish a test
     * POST /teacher/tests/{id}/publish
     */
    @PostMapping("/tests/{id}/publish")
    public ResponseEntity<?> publishTest(
            @PathVariable @NotNull @Positive Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền phát hành bài kiểm tra này"));
            }
            
            if (test.getStatus() != Test.TestStatus.DRAFT) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Chỉ có thể phát hành bài kiểm tra ở trạng thái nháp"));
            }
            
            if (test.getClassroom() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Vui lòng gán bài kiểm tra cho lớp trước khi phát hành"));
            }
            
            if (test.getQuestions() == null || test.getQuestions().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Bài kiểm tra phải có ít nhất một câu hỏi"));
            }
            
            test.setStatus(Test.TestStatus.PUBLISHED);
            testRepository.save(test);
            
            return ResponseEntity.ok(ApiResponse.success("Phát hành bài kiểm tra thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Update test schedule (start time and end time)
     * PUT /teacher/tests/{id}/schedule
     */
    @PutMapping("/tests/{id}/schedule")
    public ResponseEntity<?> updateTestSchedule(
            @PathVariable @NotNull @Positive Long id,
            @RequestBody java.util.Map<String, String> scheduleData,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền chỉnh sửa bài kiểm tra này"));
            }
            
            if (test.getStatus() != Test.TestStatus.DRAFT) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Chỉ có thể cài đặt thời gian cho bài kiểm tra ở trạng thái nháp"));
            }
            
            String startTimeStr = scheduleData.get("startTime");
            String endTimeStr = scheduleData.get("endTime");
            
            if (startTimeStr != null && !startTimeStr.isEmpty()) {
                java.time.LocalDateTime startTime = java.time.LocalDateTime.parse(startTimeStr);
                test.setStartTime(startTime);
            }
            
            if (endTimeStr != null && !endTimeStr.isEmpty()) {
                java.time.LocalDateTime endTime = java.time.LocalDateTime.parse(endTimeStr);
                test.setEndTime(endTime);
            }
            
            // Validate end time is after start time
            if (test.getStartTime() != null && test.getEndTime() != null) {
                if (!test.getEndTime().isAfter(test.getStartTime())) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.error("Hạn chót phải sau thời gian bắt đầu"));
                }
            }
            
            testRepository.save(test);
            
            return ResponseEntity.ok(ApiResponse.success("Cập nhật lịch kiểm tra thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    // ==================== LEGACY ENDPOINTS (Questions & Tests) ====================
    
    @PostMapping("/questions")
    public ResponseEntity<?> createQuestion(@RequestBody Question question) {
        Question savedQuestion = questionRepository.save(question);
        return ResponseEntity.ok(ApiResponse.success("Tạo câu hỏi thành công", savedQuestion));
    }
    
    @GetMapping("/questions")
    public ResponseEntity<?> getMyQuestions(@RequestParam Long teacherId) {
        List<Question> questions = questionRepository.findByCreatedById(teacherId);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách câu hỏi thành công", questions));
    }
    
    @PostMapping("/tests")
    public ResponseEntity<?> createTest(@RequestBody CreateTestRequest request, Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            
            // Get teacher entity
            com.smartlearning.entity.Teacher teacher = (com.smartlearning.entity.Teacher) userRepository.findById(teacherId)
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));
            
            Test test = new Test();
            test.setTitle(request.getTitle());
            test.setDescription(request.getDescription());
            test.setDuration(request.getDuration());
            test.setTotalPoints(request.getTotalPoints());
            test.setTeacher(teacher);
            test.setStatus(Test.TestStatus.DRAFT);
            test.setIsAIGenerated(request.getIsAIGenerated() != null ? request.getIsAIGenerated() : false);
            
            // Set subject if provided
            if (request.getSubjectId() != null) {
                var subject = new com.smartlearning.entity.Subject();
                subject.setId(request.getSubjectId());
                test.setSubject(subject);
            }
            
            // Add questions if provided
            if (request.getQuestionIds() != null && !request.getQuestionIds().isEmpty()) {
                for (Long questionId : request.getQuestionIds()) {
                    Question question = questionRepository.findById(questionId)
                            .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));
                    test.getQuestions().add(question);
                }
            }
            
            Test savedTest = testRepository.save(test);
            return ResponseEntity.ok(ApiResponse.success("Tạo bài kiểm tra thành công", savedTest));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi khi tạo bài kiểm tra: " + e.getMessage()));
        }
    }
    
    @GetMapping("/tests")
    public ResponseEntity<?> getMyTests(Authentication authentication) {
        Long teacherId = getTeacherIdFromAuth(authentication);
        List<Test> tests = testRepository.findByTeacherId(teacherId);
        
        // Convert to simple DTOs to avoid lazy loading issues
        List<java.util.Map<String, Object>> testDTOs = tests.stream().map(test -> {
            java.util.Map<String, Object> dto = new java.util.HashMap<>();
            dto.put("id", test.getId());
            dto.put("title", test.getTitle());
            dto.put("description", test.getDescription());
            dto.put("duration", test.getDuration());
            dto.put("totalPoints", test.getTotalPoints());
            dto.put("status", test.getStatus());
            dto.put("isAIGenerated", test.getIsAIGenerated());
            dto.put("createdAt", test.getCreatedAt());
            dto.put("questionCount", test.getQuestions() != null ? test.getQuestions().size() : 0);
            
            // Subject info
            if (test.getSubject() != null) {
                java.util.Map<String, Object> subject = new java.util.HashMap<>();
                subject.put("id", test.getSubject().getId());
                subject.put("name", test.getSubject().getName());
                dto.put("subject", subject);
            }
            
            // Classroom info
            if (test.getClassroom() != null) {
                java.util.Map<String, Object> classroom = new java.util.HashMap<>();
                classroom.put("id", test.getClassroom().getId());
                classroom.put("name", test.getClassroom().getName());
                dto.put("classroom", classroom);
            }
            
            return dto;
        }).toList();
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bài kiểm tra thành công", testDTOs));
    }
    
    /**
     * Get test detail by ID
     * GET /teacher/tests/{id}
     */
    @GetMapping("/tests/{id}")
    public ResponseEntity<?> getTestDetail(
            @PathVariable @NotNull @Positive(message = "ID bài kiểm tra phải là số dương") Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            // Verify ownership
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền xem bài kiểm tra này"));
            }
            
            // Build detailed DTO
            java.util.Map<String, Object> dto = new java.util.HashMap<>();
            dto.put("id", test.getId());
            dto.put("title", test.getTitle());
            dto.put("description", test.getDescription());
            dto.put("duration", test.getDuration());
            dto.put("totalPoints", test.getTotalPoints());
            dto.put("status", test.getStatus());
            dto.put("isAIGenerated", test.getIsAIGenerated());
            dto.put("createdAt", test.getCreatedAt());
            
            // Subject info
            if (test.getSubject() != null) {
                java.util.Map<String, Object> subject = new java.util.HashMap<>();
                subject.put("id", test.getSubject().getId());
                subject.put("name", test.getSubject().getName());
                dto.put("subject", subject);
            }
            
            // Classroom info
            if (test.getClassroom() != null) {
                java.util.Map<String, Object> classroom = new java.util.HashMap<>();
                classroom.put("id", test.getClassroom().getId());
                classroom.put("name", test.getClassroom().getName());
                dto.put("classroom", classroom);
            }
            
            // Questions list
            if (test.getQuestions() != null) {
                java.util.List<java.util.Map<String, Object>> questionsList = test.getQuestions().stream().map(q -> {
                    java.util.Map<String, Object> qDto = new java.util.HashMap<>();
                    qDto.put("id", q.getId());
                    qDto.put("content", q.getContent());
                    qDto.put("type", q.getType());
                    qDto.put("difficulty", q.getDifficulty());
                    qDto.put("cognitiveLevel", q.getCognitiveLevel());
                    qDto.put("points", q.getPoints());
                    return qDto;
                }).toList();
                dto.put("questions", questionsList);
            }
            
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin bài kiểm tra thành công", dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi khi lấy thông tin bài kiểm tra: " + e.getMessage()));
        }
    }
    
    /**
     * Update a test
     * PUT /teacher/tests/{id}
     */
    @PutMapping("/tests/{id}")
    public ResponseEntity<?> updateTest(
            @PathVariable @NotNull @Positive(message = "ID bài kiểm tra phải là số dương") Long id,
            @RequestBody CreateTestRequest request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            // Verify ownership
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền chỉnh sửa bài kiểm tra này"));
            }
            
            // Only allow editing DRAFT tests
            if (test.getStatus() != Test.TestStatus.DRAFT) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Chỉ có thể chỉnh sửa bài kiểm tra ở trạng thái nháp"));
            }
            
            // Update fields
            if (request.getTitle() != null) test.setTitle(request.getTitle());
            if (request.getDescription() != null) test.setDescription(request.getDescription());
            if (request.getDuration() != null) test.setDuration(request.getDuration());
            if (request.getTotalPoints() != null) test.setTotalPoints(request.getTotalPoints());
            
            // Update subject
            if (request.getSubjectId() != null) {
                var subject = new com.smartlearning.entity.Subject();
                subject.setId(request.getSubjectId());
                test.setSubject(subject);
            }
            
            // Update questions
            if (request.getQuestionIds() != null) {
                test.getQuestions().clear();
                for (Long questionId : request.getQuestionIds()) {
                    Question question = questionRepository.findById(questionId)
                            .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));
                    test.getQuestions().add(question);
                }
            }
            
            Test savedTest = testRepository.save(test);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật bài kiểm tra thành công", savedTest));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi khi cập nhật bài kiểm tra: " + e.getMessage()));
        }
    }
    
    /**
     * Delete a test
     * DELETE /teacher/tests/{id}
     */
    @DeleteMapping("/tests/{id}")
    public ResponseEntity<?> deleteTest(
            @PathVariable @NotNull @Positive(message = "ID bài kiểm tra phải là số dương") Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            // Verify ownership
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền xóa bài kiểm tra này"));
            }
            
            // Check if test has submissions
            if (test.getStatus() == Test.TestStatus.PUBLISHED || 
                test.getStatus() == Test.TestStatus.ONGOING ||
                test.getStatus() == Test.TestStatus.COMPLETED) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Không thể xóa bài kiểm tra đã phát hành hoặc đang diễn ra"));
            }
            
            testRepository.delete(test);
            return ResponseEntity.ok(ApiResponse.success("Xóa bài kiểm tra thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi khi xóa bài kiểm tra: " + e.getMessage()));
        }
    }
    
    // ==================== PUBLISH TEST TO MULTIPLE CLASSROOMS ====================
    
    /**
     * Get available classrooms for publishing a test (same grade, not already assigned)
     * GET /teacher/tests/{id}/available-classrooms
     */
    @GetMapping("/tests/{id}/available-classrooms")
    public ResponseEntity<?> getAvailableClassroomsForTest(
            @PathVariable @NotNull @Positive Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!test.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền xem bài kiểm tra này"));
            }
            
            // Get the grade from the test's current classroom or from test.grade
            String grade = null;
            if (test.getClassroom() != null) {
                grade = test.getClassroom().getGrade();
            } else if (test.getGrade() != null) {
                grade = test.getGrade();
            }
            
            if (grade == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Bài kiểm tra chưa được gán cho lớp nào"));
            }
            
            // Get all active classrooms of the same grade
            List<com.smartlearning.entity.Classroom> sameGradeClassrooms = 
                    classroomService.getClassroomsByTeacherAndGrade(teacherId, grade);
            
            // Filter out the current classroom
            Long currentClassroomId = test.getClassroom() != null ? test.getClassroom().getId() : null;
            
            List<java.util.Map<String, Object>> availableClassrooms = sameGradeClassrooms.stream()
                    .filter(c -> !c.getId().equals(currentClassroomId))
                    .map(c -> {
                        java.util.Map<String, Object> dto = new java.util.HashMap<>();
                        dto.put("id", c.getId());
                        dto.put("name", c.getName());
                        dto.put("grade", c.getGrade());
                        dto.put("studentCount", c.getStudents() != null ? c.getStudents().size() : 0);
                        
                        // Check if this classroom already has a copy of this test
                        boolean hasTest = testRepository.findByClassroomId(c.getId()).stream()
                                .anyMatch(t -> t.getTitle().equals(test.getTitle()) && 
                                              t.getSubject().getId().equals(test.getSubject().getId()));
                        dto.put("hasTest", hasTest);
                        
                        return dto;
                    }).toList();
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("testTitle", test.getTitle());
            result.put("currentClassroom", test.getClassroom() != null ? test.getClassroom().getName() : null);
            result.put("grade", grade);
            result.put("availableClassrooms", availableClassrooms);
            
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách lớp có thể phát hành thành công", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Copy and publish test to another classroom (same grade)
     * POST /teacher/tests/{id}/publish-to-classroom
     */
    @PostMapping("/tests/{id}/publish-to-classroom")
    public ResponseEntity<?> publishTestToClassroom(
            @PathVariable @NotNull @Positive Long id,
            @RequestBody java.util.Map<String, Object> request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test originalTest = testRepository.findByIdWithQuestionsAndOptions(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!originalTest.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền sao chép bài kiểm tra này"));
            }
            
            Long targetClassroomId = Long.valueOf(request.get("classroomId").toString());
            com.smartlearning.entity.Classroom targetClassroom = classroomService.getClassroomById(targetClassroomId);
            
            // Verify teacher owns the target classroom
            if (!targetClassroom.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền phát hành bài kiểm tra cho lớp này"));
            }
            
            // Verify same grade
            String originalGrade = originalTest.getClassroom() != null ? 
                    originalTest.getClassroom().getGrade() : originalTest.getGrade();
            if (originalGrade != null && !originalGrade.equals(targetClassroom.getGrade())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Chỉ có thể phát hành bài kiểm tra cho lớp cùng khối"));
            }
            
            // Check if target classroom already has this test
            boolean alreadyHasTest = testRepository.findByClassroomId(targetClassroomId).stream()
                    .anyMatch(t -> t.getTitle().equals(originalTest.getTitle()) && 
                                  t.getSubject().getId().equals(originalTest.getSubject().getId()));
            if (alreadyHasTest) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Lớp này đã có bài kiểm tra với tiêu đề tương tự"));
            }
            
            // Create a copy of the test
            Test newTest = new Test();
            newTest.setTitle(originalTest.getTitle());
            newTest.setDescription(originalTest.getDescription());
            newTest.setSubject(originalTest.getSubject());
            newTest.setTeacher(originalTest.getTeacher());
            newTest.setGrade(targetClassroom.getGrade());
            newTest.setDuration(originalTest.getDuration());
            newTest.setTotalPoints(originalTest.getTotalPoints());
            newTest.setIsAIGenerated(originalTest.getIsAIGenerated());
            newTest.setClassroom(targetClassroom);
            
            // Copy time settings if provided, otherwise use original
            if (request.get("startTime") != null) {
                newTest.setStartTime(java.time.LocalDateTime.parse(request.get("startTime").toString()));
            } else {
                newTest.setStartTime(originalTest.getStartTime());
            }
            
            if (request.get("endTime") != null) {
                newTest.setEndTime(java.time.LocalDateTime.parse(request.get("endTime").toString()));
            } else {
                newTest.setEndTime(originalTest.getEndTime());
            }
            
            // Set status based on request
            boolean publishNow = request.get("publishNow") != null && 
                    Boolean.parseBoolean(request.get("publishNow").toString());
            newTest.setStatus(publishNow ? Test.TestStatus.PUBLISHED : Test.TestStatus.DRAFT);
            
            // Copy questions (same questions, shared reference)
            if (originalTest.getQuestions() != null) {
                newTest.setQuestions(new java.util.HashSet<>(originalTest.getQuestions()));
            }
            
            Test savedTest = testRepository.save(newTest);
            
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("id", savedTest.getId());
            result.put("title", savedTest.getTitle());
            result.put("classroomName", targetClassroom.getName());
            result.put("status", savedTest.getStatus());
            
            String message = publishNow ? 
                    "Đã sao chép và phát hành bài kiểm tra cho lớp " + targetClassroom.getName() :
                    "Đã sao chép bài kiểm tra cho lớp " + targetClassroom.getName();
            
            return ResponseEntity.ok(ApiResponse.success(message, result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Publish test to multiple classrooms at once
     * POST /teacher/tests/{id}/publish-to-multiple
     */
    @PostMapping("/tests/{id}/publish-to-multiple")
    public ResponseEntity<?> publishTestToMultipleClassrooms(
            @PathVariable @NotNull @Positive Long id,
            @RequestBody java.util.Map<String, Object> request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            Test originalTest = testRepository.findByIdWithQuestionsAndOptions(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!originalTest.getTeacher().getId().equals(teacherId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền sao chép bài kiểm tra này"));
            }
            
            @SuppressWarnings("unchecked")
            List<Number> classroomIds = (List<Number>) request.get("classroomIds");
            if (classroomIds == null || classroomIds.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Vui lòng chọn ít nhất một lớp"));
            }
            
            boolean publishNow = request.get("publishNow") != null && 
                    Boolean.parseBoolean(request.get("publishNow").toString());
            
            java.util.List<java.util.Map<String, Object>> results = new java.util.ArrayList<>();
            java.util.List<String> errors = new java.util.ArrayList<>();
            
            for (Number classroomIdNum : classroomIds) {
                Long targetClassroomId = classroomIdNum.longValue();
                try {
                    com.smartlearning.entity.Classroom targetClassroom = classroomService.getClassroomById(targetClassroomId);
                    
                    // Verify teacher owns the target classroom
                    if (!targetClassroom.getTeacher().getId().equals(teacherId)) {
                        errors.add("Không có quyền phát hành cho lớp " + targetClassroom.getName());
                        continue;
                    }
                    
                    // Check if already has test
                    boolean alreadyHasTest = testRepository.findByClassroomId(targetClassroomId).stream()
                            .anyMatch(t -> t.getTitle().equals(originalTest.getTitle()) && 
                                          t.getSubject().getId().equals(originalTest.getSubject().getId()));
                    if (alreadyHasTest) {
                        errors.add("Lớp " + targetClassroom.getName() + " đã có bài kiểm tra này");
                        continue;
                    }
                    
                    // Create copy
                    Test newTest = new Test();
                    newTest.setTitle(originalTest.getTitle());
                    newTest.setDescription(originalTest.getDescription());
                    newTest.setSubject(originalTest.getSubject());
                    newTest.setTeacher(originalTest.getTeacher());
                    newTest.setGrade(targetClassroom.getGrade());
                    newTest.setDuration(originalTest.getDuration());
                    newTest.setTotalPoints(originalTest.getTotalPoints());
                    newTest.setIsAIGenerated(originalTest.getIsAIGenerated());
                    newTest.setClassroom(targetClassroom);
                    newTest.setStartTime(originalTest.getStartTime());
                    newTest.setEndTime(originalTest.getEndTime());
                    newTest.setStatus(publishNow ? Test.TestStatus.PUBLISHED : Test.TestStatus.DRAFT);
                    
                    if (originalTest.getQuestions() != null) {
                        newTest.setQuestions(new java.util.HashSet<>(originalTest.getQuestions()));
                    }
                    
                    Test savedTest = testRepository.save(newTest);
                    
                    java.util.Map<String, Object> result = new java.util.HashMap<>();
                    result.put("id", savedTest.getId());
                    result.put("classroomId", targetClassroomId);
                    result.put("classroomName", targetClassroom.getName());
                    result.put("status", savedTest.getStatus());
                    results.add(result);
                    
                } catch (Exception e) {
                    errors.add("Lỗi khi phát hành cho lớp ID " + targetClassroomId + ": " + e.getMessage());
                }
            }
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("successCount", results.size());
            response.put("results", results);
            response.put("errors", errors);
            
            String message = "Đã phát hành bài kiểm tra cho " + results.size() + " lớp";
            if (!errors.isEmpty()) {
                message += " (" + errors.size() + " lỗi)";
            }
            
            return ResponseEntity.ok(ApiResponse.success(message, response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Get teacher ID from authentication context
     */
    private Long getTeacherIdFromAuth(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
    
    /**
     * Build student performance analysis
     */
    private java.util.Map<String, Object> buildStudentAnalysis(Long studentId, Long classroomId) {
        java.util.Map<String, Object> analysis = new java.util.HashMap<>();
        
        // Get all student answers
        var answers = studentAnswerRepository.findByStudentId(studentId);
        var submissions = testSubmissionRepository.findByStudentId(studentId);
        
        // Filter submissions for this classroom's tests
        var classroomTestIds = testRepository.findByClassroomId(classroomId)
                .stream().map(Test::getId).toList();
        submissions = submissions.stream()
                .filter(s -> classroomTestIds.contains(s.getTest().getId()))
                .toList();
        
        int totalTests = submissions.size();
        int totalCorrect = 0;
        int totalWrong = 0;
        
        // Topic stats
        java.util.Map<String, int[]> topicStats = new java.util.HashMap<>(); // [correct, total]
        // Difficulty stats
        java.util.Map<String, int[]> difficultyStats = new java.util.HashMap<>();
        // Cognitive level stats
        java.util.Map<String, int[]> cognitiveLevelStats = new java.util.HashMap<>();
        
        for (var answer : answers) {
            // Only count answers from classroom tests
            if (!classroomTestIds.contains(answer.getSubmission().getTest().getId())) continue;
            
            boolean isCorrect = Boolean.TRUE.equals(answer.getIsCorrect());
            if (isCorrect) totalCorrect++;
            else totalWrong++;
            
            var question = answer.getQuestion();
            
            // Topic stats
            if (question.getTopic() != null) {
                String topicKey = question.getTopic().getId() + "|" + question.getTopic().getName() + "|" + 
                        (question.getSubject() != null ? question.getSubject().getName() : "");
                topicStats.computeIfAbsent(topicKey, k -> new int[]{0, 0});
                topicStats.get(topicKey)[1]++;
                if (isCorrect) topicStats.get(topicKey)[0]++;
            }
            
            // Difficulty stats
            if (question.getDifficulty() != null) {
                String diffKey = question.getDifficulty().name();
                difficultyStats.computeIfAbsent(diffKey, k -> new int[]{0, 0});
                difficultyStats.get(diffKey)[1]++;
                if (isCorrect) difficultyStats.get(diffKey)[0]++;
            }
            
            // Cognitive level stats
            if (question.getCognitiveLevel() != null) {
                String cogKey = question.getCognitiveLevel().name();
                cognitiveLevelStats.computeIfAbsent(cogKey, k -> new int[]{0, 0});
                cognitiveLevelStats.get(cogKey)[1]++;
                if (isCorrect) cognitiveLevelStats.get(cogKey)[0]++;
            }
        }
        
        int totalAnswers = totalCorrect + totalWrong;
        int overallCorrectRate = totalAnswers > 0 ? (totalCorrect * 100 / totalAnswers) : 0;
        
        analysis.put("totalTests", totalTests);
        analysis.put("totalCorrect", totalCorrect);
        analysis.put("totalWrong", totalWrong);
        analysis.put("overallCorrectRate", overallCorrectRate);
        
        // Weak topics (< 60% correct rate)
        java.util.List<java.util.Map<String, Object>> weakTopics = new java.util.ArrayList<>();
        for (var entry : topicStats.entrySet()) {
            int correct = entry.getValue()[0];
            int total = entry.getValue()[1];
            int rate = total > 0 ? (correct * 100 / total) : 0;
            if (rate < 60 && total >= 2) {
                String[] parts = entry.getKey().split("\\|");
                java.util.Map<String, Object> topic = new java.util.HashMap<>();
                topic.put("topicName", parts.length > 1 ? parts[1] : "");
                topic.put("subjectName", parts.length > 2 ? parts[2] : "");
                topic.put("correctRate", rate);
                topic.put("wrongCount", total - correct);
                topic.put("totalCount", total);
                weakTopics.add(topic);
            }
        }
        weakTopics.sort((a, b) -> (int)a.get("correctRate") - (int)b.get("correctRate"));
        analysis.put("weakTopics", weakTopics);
        
        // Weak difficulties
        java.util.Map<String, String> diffLabels = java.util.Map.of(
                "EASY", "Dễ", "MEDIUM", "Trung bình", "HARD", "Khó");
        java.util.List<java.util.Map<String, Object>> weakDiffs = new java.util.ArrayList<>();
        for (var entry : difficultyStats.entrySet()) {
            int correct = entry.getValue()[0];
            int total = entry.getValue()[1];
            int rate = total > 0 ? (correct * 100 / total) : 0;
            if (rate < 60 && total >= 2) {
                java.util.Map<String, Object> diff = new java.util.HashMap<>();
                diff.put("difficulty", entry.getKey());
                diff.put("difficultyLabel", diffLabels.getOrDefault(entry.getKey(), entry.getKey()));
                diff.put("correctRate", rate);
                diff.put("wrongCount", total - correct);
                weakDiffs.add(diff);
            }
        }
        analysis.put("weakDifficulties", weakDiffs);
        
        // Weak cognitive levels
        java.util.Map<String, String> cogLabels = java.util.Map.of(
                "REMEMBER", "Nhận biết", "UNDERSTAND", "Thông hiểu", 
                "APPLY", "Vận dụng", "ANALYZE", "Vận dụng cao");
        java.util.List<java.util.Map<String, Object>> weakCogs = new java.util.ArrayList<>();
        for (var entry : cognitiveLevelStats.entrySet()) {
            int correct = entry.getValue()[0];
            int total = entry.getValue()[1];
            int rate = total > 0 ? (correct * 100 / total) : 0;
            if (rate < 60 && total >= 2) {
                java.util.Map<String, Object> cog = new java.util.HashMap<>();
                cog.put("cognitiveLevel", entry.getKey());
                cog.put("cognitiveLevelLabel", cogLabels.getOrDefault(entry.getKey(), entry.getKey()));
                cog.put("correctRate", rate);
                cog.put("wrongCount", total - correct);
                weakCogs.add(cog);
            }
        }
        analysis.put("weakCognitiveLevels", weakCogs);
        
        // Recommendations
        java.util.List<String> recommendations = new java.util.ArrayList<>();
        if (!weakTopics.isEmpty()) {
            recommendations.add("Giao thêm bài tập về chủ đề: " + 
                    weakTopics.stream().limit(3).map(t -> (String)t.get("topicName"))
                    .reduce((a, b) -> a + ", " + b).orElse(""));
        }
        if (!weakDiffs.isEmpty()) {
            recommendations.add("Luyện tập thêm các câu hỏi mức độ: " + 
                    weakDiffs.stream().map(d -> (String)d.get("difficultyLabel"))
                    .reduce((a, b) -> a + ", " + b).orElse(""));
        }
        if (!weakCogs.isEmpty()) {
            recommendations.add("Cần cải thiện kỹ năng: " + 
                    weakCogs.stream().map(c -> (String)c.get("cognitiveLevelLabel"))
                    .reduce((a, b) -> a + ", " + b).orElse(""));
        }
        if (overallCorrectRate < 50) {
            recommendations.add("Học sinh cần được hỗ trợ thêm, có thể cần ôn tập lại kiến thức cơ bản");
        }
        analysis.put("recommendations", recommendations);
        
        return analysis;
    }
}
