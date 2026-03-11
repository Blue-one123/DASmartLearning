package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.EnrollmentRequestDTO;
import com.smartlearning.entity.Classroom;
import com.smartlearning.entity.Student;
import com.smartlearning.entity.Test;
import com.smartlearning.entity.TestSubmission;
import com.smartlearning.entity.User;
import com.smartlearning.repository.*;
import com.smartlearning.service.EnrollmentService;
import com.smartlearning.util.InputSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/student")
@PreAuthorize("hasAnyRole('STUDENT', 'SUPER_ADMIN')")
public class StudentController {
    
    private final StudentRepository studentRepository;
    private final ClassroomRepository classroomRepository;
    private final TestRepository testRepository;
    private final TestSubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final InputSanitizer inputSanitizer;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final EnrollmentService enrollmentService;

    @Autowired
    public StudentController(StudentRepository studentRepository, ClassroomRepository classroomRepository, 
            TestRepository testRepository, TestSubmissionRepository submissionRepository, 
            UserRepository userRepository, InputSanitizer inputSanitizer,
            QuestionRepository questionRepository, QuestionOptionRepository questionOptionRepository,
            StudentAnswerRepository studentAnswerRepository, EnrollmentService enrollmentService) {
        this.studentRepository = studentRepository;
        this.classroomRepository = classroomRepository;
        this.testRepository = testRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.inputSanitizer = inputSanitizer;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.studentAnswerRepository = studentAnswerRepository;
        this.enrollmentService = enrollmentService;
    }
    
    @PostMapping("/join-class")
    public ResponseEntity<?> joinClass(@RequestParam Long studentId, @RequestParam String classCode) {
        // Validate student ID
        if (!inputSanitizer.isValidId(studentId)) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("ID học sinh không hợp lệ"));
        }
        
        // Sanitize and validate class code format
        String sanitizedClassCode = inputSanitizer.sanitizeTextInput(classCode);
        if (!inputSanitizer.isValidClassCode(sanitizedClassCode)) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Mã lớp không hợp lệ. Mã lớp phải gồm 8 ký tự chữ và số viết hoa."));
        }
        
        Classroom classroom = classroomRepository.findByClassCode(sanitizedClassCode)
                .orElseThrow(() -> new RuntimeException("Mã lớp không tồn tại"));
        
        // Check if classroom is active
        if (!classroom.getIsActive()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lớp học này đã bị vô hiệu hóa"));
        }
        
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
        
        student.setClassroom(classroom);
        studentRepository.save(student);
        
        return ResponseEntity.ok(ApiResponse.success("Tham gia lớp học thành công", classroom));
    }
    
    @GetMapping("/tests")
    public ResponseEntity<?> getAvailableTests(@RequestParam Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
        
        if (student.getClassroom() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Bạn chưa tham gia lớp học nào"));
        }
        
        List<Test> tests = testRepository.findByClassroomId(student.getClassroom().getId());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bài kiểm tra thành công", tests));
    }
    
    @PostMapping("/submissions")
    public ResponseEntity<?> submitTest(@RequestBody TestSubmission submission) {
        submission.setStatus(TestSubmission.SubmissionStatus.SUBMITTED);
        TestSubmission savedSubmission = submissionRepository.save(submission);
        return ResponseEntity.ok(ApiResponse.success("Nộp bài thành công", savedSubmission));
    }
    
    @GetMapping("/submissions")
    public ResponseEntity<?> getMySubmissions(@RequestParam Long studentId) {
        List<TestSubmission> submissions = submissionRepository.findByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Lấy lịch sử làm bài thành công", submissions));
    }
    
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@RequestParam Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
        
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin cá nhân thành công", student));
    }
    
    // ==================== NEW CLASSROOM ENDPOINTS ====================
    
    /**
     * Get current student's classroom
     * GET /student/my-classroom
     */
    @GetMapping("/my-classroom")
    public ResponseEntity<?> getMyClassroom(Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
            
            if (student.getClassroom() == null) {
                return ResponseEntity.ok(ApiResponse.success("Chưa tham gia lớp học", null));
            }
            
            Classroom classroom = student.getClassroom();
            Map<String, Object> classroomDTO = new HashMap<>();
            classroomDTO.put("id", classroom.getId());
            classroomDTO.put("name", classroom.getName());
            classroomDTO.put("classCode", classroom.getClassCode());
            classroomDTO.put("grade", classroom.getGrade());
            classroomDTO.put("schoolYear", classroom.getSchoolYear());
            classroomDTO.put("isActive", classroom.getIsActive());
            if (classroom.getTeacher() != null) {
                classroomDTO.put("teacherName", classroom.getTeacher().getFullName());
            }
            
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin lớp học thành công", classroomDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Request to join a classroom using class code (requires teacher approval)
     * POST /student/join-classroom
     */
    @PostMapping("/join-classroom")
    public ResponseEntity<?> requestJoinClassroom(
            @RequestBody Map<String, String> request,
            Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            String classCode = request.get("classCode");
            String message = request.get("message"); // Optional message from student
            
            // Sanitize and validate class code
            String sanitizedClassCode = inputSanitizer.sanitizeTextInput(classCode);
            if (!inputSanitizer.isValidClassCode(sanitizedClassCode)) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Mã lớp không hợp lệ. Mã lớp phải gồm 8 ký tự chữ và số viết hoa."));
            }
            
            // Use enrollment service to create request
            EnrollmentRequestDTO result = enrollmentService.requestEnrollment(studentId, sanitizedClassCode, message);
            
            return ResponseEntity.ok(ApiResponse.success(
                    "Đã gửi yêu cầu tham gia lớp. Vui lòng đợi giáo viên duyệt.", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * Get student's enrollment requests
     * GET /student/enrollment-requests
     */
    @GetMapping("/enrollment-requests")
    public ResponseEntity<?> getMyEnrollmentRequests(Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            List<EnrollmentRequestDTO> requests = enrollmentService.getStudentRequests(studentId);
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách yêu cầu thành công", requests));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Get student's pending enrollment request
     * GET /student/enrollment-requests/pending
     */
    @GetMapping("/enrollment-requests/pending")
    public ResponseEntity<?> getPendingEnrollmentRequest(Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            EnrollmentRequestDTO request = enrollmentService.getPendingRequest(studentId);
            return ResponseEntity.ok(ApiResponse.success("Lấy yêu cầu đang chờ thành công", request));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Cancel pending enrollment request
     * DELETE /student/enrollment-requests/{id}
     */
    @DeleteMapping("/enrollment-requests/{id}")
    public ResponseEntity<?> cancelEnrollmentRequest(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            enrollmentService.cancelRequest(id, studentId);
            return ResponseEntity.ok(ApiResponse.success("Đã hủy yêu cầu tham gia lớp", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    /**
     * Leave current classroom
     * POST /student/leave-classroom
     */
    @PostMapping("/leave-classroom")
    public ResponseEntity<?> leaveClassroom(Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
            
            if (student.getClassroom() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Bạn chưa tham gia lớp học nào"));
            }
            
            student.setClassroom(null);
            studentRepository.save(student);
            
            return ResponseEntity.ok(ApiResponse.success("Đã rời khỏi lớp học", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Get student's completed submissions
     * GET /student/my-submissions
     */
    @GetMapping("/my-submissions")
    public ResponseEntity<?> getMySubmissionsAuth(Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            List<TestSubmission> submissions = submissionRepository.findByStudentId(studentId);
            
            // Convert to DTOs
            List<Map<String, Object>> submissionDTOs = submissions.stream().map(sub -> {
                Map<String, Object> dto = new HashMap<>();
                dto.put("id", sub.getId());
                dto.put("score", sub.getScore());
                dto.put("totalPoints", sub.getTest() != null ? sub.getTest().getTotalPoints() : 0);
                dto.put("correctAnswers", sub.getCorrectAnswers());
                dto.put("wrongAnswers", sub.getWrongAnswers());
                dto.put("totalQuestions", sub.getTotalQuestions());
                dto.put("submittedAt", sub.getSubmittedAt());
                dto.put("status", sub.getStatus());
                
                if (sub.getTest() != null) {
                    dto.put("testId", sub.getTest().getId());
                    dto.put("testTitle", sub.getTest().getTitle());
                    if (sub.getTest().getSubject() != null) {
                        dto.put("subjectName", sub.getTest().getSubject().getName());
                    }
                }
                return dto;
            }).toList();
            
            return ResponseEntity.ok(ApiResponse.success("Lấy lịch sử làm bài thành công", submissionDTOs));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Get tests from student's classroom
     * GET /student/classroom-tests
     */
    @GetMapping("/classroom-tests")
    public ResponseEntity<?> getClassroomTests(Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
            
            if (student.getClassroom() == null) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Bạn chưa tham gia lớp học nào"));
            }
            
            List<Test> tests = testRepository.findByClassroomId(student.getClassroom().getId());
            
            // Filter only published/ongoing tests and convert to DTOs
            List<Map<String, Object>> testDTOs = tests.stream()
                    .filter(t -> t.getStatus() == Test.TestStatus.PUBLISHED || t.getStatus() == Test.TestStatus.ONGOING)
                    .map(test -> {
                        Map<String, Object> dto = new HashMap<>();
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
                            Map<String, Object> subject = new HashMap<>();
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
     * Get test detail for taking
     * GET /student/tests/{id}/take
     */
    @GetMapping("/tests/{id}/take")
    public ResponseEntity<?> getTestForTaking(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
            
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            // Verify student is in the classroom
            if (student.getClassroom() == null || 
                !student.getClassroom().getId().equals(test.getClassroom().getId())) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền làm bài kiểm tra này"));
            }
            
            // Check test status
            if (test.getStatus() != Test.TestStatus.PUBLISHED && test.getStatus() != Test.TestStatus.ONGOING) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Bài kiểm tra chưa được mở"));
            }
            
            // Check time constraints
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            if (test.getStartTime() != null && now.isBefore(test.getStartTime())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Chưa đến thời gian làm bài"));
            }
            if (test.getEndTime() != null && now.isAfter(test.getEndTime())) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Đã hết thời gian làm bài"));
            }
            
            // Build test DTO with questions
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", test.getId());
            dto.put("title", test.getTitle());
            dto.put("description", test.getDescription());
            dto.put("duration", test.getDuration());
            dto.put("totalPoints", test.getTotalPoints());
            dto.put("startTime", test.getStartTime());
            dto.put("endTime", test.getEndTime());
            
            if (test.getSubject() != null) {
                Map<String, Object> subject = new HashMap<>();
                subject.put("id", test.getSubject().getId());
                subject.put("name", test.getSubject().getName());
                dto.put("subject", subject);
            }
            
            // Include questions with options (but not correct answers)
            if (test.getQuestions() != null) {
                List<Map<String, Object>> questionsList = test.getQuestions().stream().map(q -> {
                    Map<String, Object> qDto = new HashMap<>();
                    qDto.put("id", q.getId());
                    qDto.put("content", q.getContent());
                    qDto.put("type", q.getType());
                    qDto.put("points", q.getPoints());
                    qDto.put("imageUrl", q.getImageUrl());
                    
                    // Include options without marking correct answer
                    if (q.getOptions() != null) {
                        // Sort options by order first
                        var sortedOptions = q.getOptions().stream()
                                .sorted((a, b) -> {
                                    Integer orderA = a.getOrder() != null ? a.getOrder() : 0;
                                    Integer orderB = b.getOrder() != null ? b.getOrder() : 0;
                                    return orderA.compareTo(orderB);
                                })
                                .toList();
                        
                        List<Map<String, Object>> optionsList = new ArrayList<>();
                        for (int i = 0; i < sortedOptions.size(); i++) {
                            var opt = sortedOptions.get(i);
                            Map<String, Object> optDto = new HashMap<>();
                            optDto.put("id", opt.getId());
                            optDto.put("content", opt.getContent());
                            // Use index for label (0=A, 1=B, 2=C, 3=D)
                            optDto.put("optionLabel", String.valueOf((char)('A' + i)));
                            optionsList.add(optDto);
                        }
                        qDto.put("options", optionsList);
                    }
                    return qDto;
                }).toList();
                dto.put("questions", questionsList);
            }
            
            return ResponseEntity.ok(ApiResponse.success("Lấy bài kiểm tra thành công", dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Submit test answers
     * POST /student/submit-test
     */
    @PostMapping("/submit-test")
    public ResponseEntity<?> submitTest(
            @RequestBody Map<String, Object> submissionData,
            Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new RuntimeException("Học sinh không tồn tại"));
            
            Long testId = Long.valueOf(submissionData.get("testId").toString());
            // Use findByIdWithQuestionsAndOptions to eagerly load questions and options
            Test test = testRepository.findByIdWithQuestionsAndOptions(testId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            // Verify student is in the classroom
            if (student.getClassroom() == null || 
                !student.getClassroom().getId().equals(test.getClassroom().getId())) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền nộp bài kiểm tra này"));
            }
            
            // Check time constraints
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            if (test.getEndTime() != null && now.isAfter(test.getEndTime().plusMinutes(5))) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Đã quá hạn nộp bài"));
            }
            
            // Create submission
            TestSubmission submission = new TestSubmission();
            submission.setStudent(student);
            submission.setTest(test);
            submission.setSubmittedAt(now);
            submission.setStatus(TestSubmission.SubmissionStatus.SUBMITTED);
            
            // Process answers and calculate score
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> answersData = (List<Map<String, Object>>) submissionData.get("answers");
            
            int totalScore = 0;
            int correctCount = 0;
            int totalQuestions = test.getQuestions() != null ? test.getQuestions().size() : 0;
            
            // Debug logging
            System.out.println("=== SUBMIT TEST DEBUG ===");
            System.out.println("Test ID: " + testId);
            System.out.println("Total questions in test: " + totalQuestions);
            System.out.println("Answers received: " + (answersData != null ? answersData.size() : 0));
            
            // Create a map of questionId -> selectedOptionId for quick lookup
            Map<Long, Long> selectedOptionsMap = new HashMap<>();
            
            if (answersData != null) {
                // First, build the selectedOptionsMap
                for (Map<String, Object> answerData : answersData) {
                    Long questionId = Long.valueOf(answerData.get("questionId").toString());
                    if (answerData.get("selectedOptionId") != null) {
                        Long selectedOptionId = Long.valueOf(answerData.get("selectedOptionId").toString());
                        selectedOptionsMap.put(questionId, selectedOptionId);
                    }
                }
                
                // Now process each answer
                for (Map<String, Object> answerData : answersData) {
                    Long questionId = Long.valueOf(answerData.get("questionId").toString());
                    Object selectedOptionIdObj = answerData.get("selectedOptionId");
                    
                    System.out.println("Processing answer - questionId: " + questionId + ", selectedOptionId: " + selectedOptionIdObj);
                    
                    // Find the question - load directly from database to ensure options are loaded
                    var questionOpt = questionRepository.findById(questionId);
                    
                    if (questionOpt.isPresent()) {
                        var question = questionOpt.get();
                        // Options should be EAGER loaded
                        var options = question.getOptions();
                        System.out.println("  Found question: " + question.getId() + ", options count: " + 
                            (options != null ? options.size() : 0));
                        if (options != null) {
                            options.forEach(o -> System.out.println("    Option: " + o.getId() + " - " + o.getContent()));
                        }
                        
                        com.smartlearning.entity.StudentAnswer studentAnswer = new com.smartlearning.entity.StudentAnswer();
                        studentAnswer.setSubmission(submission);
                        studentAnswer.setQuestion(question);
                        
                        // Check if answer is correct
                        boolean isCorrect = false;
                        
                        if (selectedOptionIdObj != null) {
                            Long selectedOptionId = Long.valueOf(selectedOptionIdObj.toString());
                            
                            // Load option from database to check if correct AND set the relationship
                            var selectedOptFromDb = questionOptionRepository.findById(selectedOptionId);
                            if (selectedOptFromDb.isPresent()) {
                                var selectedOpt = selectedOptFromDb.get();
                                // Verify option belongs to this question
                                if (selectedOpt.getQuestion().getId().equals(question.getId())) {
                                    // Set selectedOption - this will persist the relationship
                                    studentAnswer.setSelectedOption(selectedOpt);
                                    System.out.println("  Set selectedOption: " + selectedOpt.getId() + 
                                        " - " + selectedOpt.getContent());
                                    
                                    if (Boolean.TRUE.equals(selectedOpt.getIsCorrect())) {
                                        isCorrect = true;
                                        totalScore += question.getPoints() != null ? question.getPoints() : 0;
                                        correctCount++;
                                    }
                                } else {
                                    System.out.println("  WARNING: Option " + selectedOptionId + " does not belong to question " + question.getId());
                                }
                            } else {
                                System.out.println("  WARNING: Selected option NOT found in DB for ID: " + selectedOptionId);
                            }
                        } else if (question.getType() == com.smartlearning.entity.Question.QuestionType.SHORT_ANSWER) {
                            // Handle short answer question
                            String studentSolution = null;
                            if (answerData.get("textAnswer") != null) {
                                studentSolution = answerData.get("textAnswer").toString();
                                studentAnswer.setAnswerText(studentSolution);
                            }
                            
                            // Grade final answer (main score)
                            if (answerData.get("finalAnswer") != null) {
                                String studentFinalAnswer = answerData.get("finalAnswer").toString().trim();
                                studentAnswer.setFinalAnswer(studentFinalAnswer);
                                
                                // Auto-grade based on expectedAnswer
                                String expectedAnswer = question.getExpectedAnswer();
                                if (expectedAnswer != null && !expectedAnswer.trim().isEmpty()) {
                                    String normalizedExpected = normalizeAnswer(expectedAnswer);
                                    String normalizedStudent = normalizeAnswer(studentFinalAnswer);
                                    
                                    System.out.println("  Short answer grading - expected: '" + normalizedExpected + 
                                        "', student: '" + normalizedStudent + "'");
                                    
                                    if (normalizedExpected.equals(normalizedStudent)) {
                                        isCorrect = true;
                                        totalScore += question.getPoints() != null ? question.getPoints() : 0;
                                        correctCount++;
                                        System.out.println("  Short answer CORRECT!");
                                    } else {
                                        System.out.println("  Short answer INCORRECT");
                                    }
                                }
                            }
                            
                            // Grade solution (similarity score 0-100%)
                            String sampleSolution = question.getCorrectAnswer();
                            if (studentSolution != null && !studentSolution.trim().isEmpty() 
                                && sampleSolution != null && !sampleSolution.trim().isEmpty()) {
                                int solutionScore = calculateSolutionSimilarity(studentSolution, sampleSolution);
                                studentAnswer.setSolutionScore(solutionScore);
                                System.out.println("  Solution similarity score: " + solutionScore + "%");
                            }
                        }
                        
                        studentAnswer.setIsCorrect(isCorrect);
                        studentAnswer.setPointsEarned(isCorrect && question.getPoints() != null ? question.getPoints() : 0);
                        submission.getAnswers().add(studentAnswer);
                    } else {
                        System.out.println("  WARNING: Question NOT found in test for ID: " + questionId);
                    }
                }
            }
            
            System.out.println("Final - totalScore: " + totalScore + ", correctCount: " + correctCount);
            System.out.println("Answers in submission before save: " + submission.getAnswers().size());
            for (var ans : submission.getAnswers()) {
                System.out.println("  Before save - Q" + ans.getQuestion().getId() + 
                    ", selectedOption: " + (ans.getSelectedOption() != null ? ans.getSelectedOption().getId() : "null") +
                    ", isCorrect: " + ans.getIsCorrect());
            }
            System.out.println("=== END DEBUG ===");
            
            submission.setScore(totalScore);
            submission.setTotalQuestions(totalQuestions);
            submission.setCorrectAnswers(correctCount);
            submission.setWrongAnswers(totalQuestions - correctCount);
            submission.setStatus(TestSubmission.SubmissionStatus.GRADED);
            TestSubmission savedSubmission = submissionRepository.save(submission);
            
            // Reload submission with all answers and selected options from database
            // to ensure all relationships are properly loaded
            TestSubmission reloadedSubmission = submissionRepository.findByIdWithAnswers(savedSubmission.getId())
                    .orElse(savedSubmission);
            
            System.out.println("After save - reloaded submission answers count: " + reloadedSubmission.getAnswers().size());
            for (var ans : reloadedSubmission.getAnswers()) {
                System.out.println("  Reloaded answer for Q" + ans.getQuestion().getId() + 
                    ", selectedOption: " + (ans.getSelectedOption() != null ? ans.getSelectedOption().getId() : "NULL") +
                    ", isCorrect: " + ans.getIsCorrect());
            }
            
            // Build detailed result with analysis using reloaded submission
            Map<String, Object> result = buildSubmissionResult(reloadedSubmission, test);
            
            return ResponseEntity.ok(ApiResponse.success("Nộp bài thành công", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    /**
     * Get submission detail with analysis
     * GET /student/submissions/{id}/result
     */
    @GetMapping("/submissions/{id}/result")
    public ResponseEntity<?> getSubmissionResult(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long studentId = getStudentIdFromAuth(authentication);
            
            // Use findByIdWithAnswers to eagerly load answers
            TestSubmission submission = submissionRepository.findByIdWithAnswers(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài làm"));
            
            // Verify ownership
            if (!submission.getStudent().getId().equals(studentId)) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.error("Bạn không có quyền xem bài làm này"));
            }
            
            // Load test with questions and options for full result display
            Test test = testRepository.findByIdWithQuestionsAndOptions(submission.getTest().getId())
                    .orElse(submission.getTest());
            Map<String, Object> result = buildSubmissionResult(submission, test);
            
            return ResponseEntity.ok(ApiResponse.success("Lấy kết quả thành công", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
    
    // ==================== HELPER METHODS ====================
    
    private Long getStudentIdFromAuth(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
    
    /**
     * Normalize answer for comparison (trim, lowercase, remove extra spaces)
     */
    private String normalizeAnswer(String answer) {
        if (answer == null) return "";
        return answer.trim()
                .toLowerCase()
                .replaceAll("\\s+", " ")  // Replace multiple spaces with single space
                .replaceAll("[,.]", "");   // Remove common punctuation
    }
    
    /**
     * Calculate similarity score between student solution and sample solution
     * Based on keyword matching and text similarity
     * Returns a score from 0 to 100
     */
    private int calculateSolutionSimilarity(String studentSolution, String sampleSolution) {
        if (studentSolution == null || studentSolution.trim().isEmpty()) return 0;
        if (sampleSolution == null || sampleSolution.trim().isEmpty()) return 0;
        
        // Normalize both texts
        String normalizedStudent = studentSolution.toLowerCase().trim();
        String normalizedSample = sampleSolution.toLowerCase().trim();
        
        // Extract keywords from sample solution (words with length >= 2)
        java.util.Set<String> sampleKeywords = new java.util.HashSet<>();
        String[] sampleWords = normalizedSample.split("\\s+");
        for (String word : sampleWords) {
            // Clean word from punctuation
            String cleanWord = word.replaceAll("[^a-zA-Z0-9àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]", "");
            if (cleanWord.length() >= 2) {
                sampleKeywords.add(cleanWord);
            }
        }
        
        // Also extract numbers and mathematical expressions
        java.util.regex.Pattern numberPattern = java.util.regex.Pattern.compile("\\d+([.,]\\d+)?");
        java.util.regex.Matcher sampleMatcher = numberPattern.matcher(normalizedSample);
        while (sampleMatcher.find()) {
            sampleKeywords.add(sampleMatcher.group().replace(",", "."));
        }
        
        if (sampleKeywords.isEmpty()) return 50; // Default if no keywords found
        
        // Count how many keywords appear in student solution
        int matchedKeywords = 0;
        for (String keyword : sampleKeywords) {
            if (normalizedStudent.contains(keyword)) {
                matchedKeywords++;
            }
        }
        
        // Calculate keyword match percentage
        int keywordScore = (matchedKeywords * 100) / sampleKeywords.size();
        
        // Also calculate simple text similarity (Jaccard-like)
        java.util.Set<String> studentWords = new java.util.HashSet<>();
        for (String word : normalizedStudent.split("\\s+")) {
            String cleanWord = word.replaceAll("[^a-zA-Z0-9àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđ]", "");
            if (cleanWord.length() >= 2) {
                studentWords.add(cleanWord);
            }
        }
        
        // Calculate intersection
        java.util.Set<String> intersection = new java.util.HashSet<>(sampleKeywords);
        intersection.retainAll(studentWords);
        
        // Calculate union
        java.util.Set<String> union = new java.util.HashSet<>(sampleKeywords);
        union.addAll(studentWords);
        
        int jaccardScore = union.isEmpty() ? 0 : (intersection.size() * 100) / union.size();
        
        // Combine scores (weighted average: 70% keyword, 30% jaccard)
        int finalScore = (keywordScore * 70 + jaccardScore * 30) / 100;
        
        // Ensure score is between 0 and 100
        return Math.max(0, Math.min(100, finalScore));
    }
    
    /**
     * Get option label (A, B, C, D) based on sorted order
     */
    private String getOptionLabel(java.util.Collection<com.smartlearning.entity.QuestionOption> options, Long optionId) {
        if (options == null || optionId == null) return "";
        
        // Sort options by order
        var sortedOptions = options.stream()
                .sorted((a, b) -> {
                    Integer orderA = a.getOrder() != null ? a.getOrder() : 0;
                    Integer orderB = b.getOrder() != null ? b.getOrder() : 0;
                    return orderA.compareTo(orderB);
                })
                .toList();
        
        // Find the index of the option with the given ID
        for (int i = 0; i < sortedOptions.size(); i++) {
            if (sortedOptions.get(i).getId().equals(optionId)) {
                return String.valueOf((char)('A' + i));
            }
        }
        return "";
    }
    
    /**
     * Build detailed submission result with analysis
     */
    private Map<String, Object> buildSubmissionResult(TestSubmission submission, Test test) {
        Map<String, Object> result = new HashMap<>();
        
        // Basic info
        result.put("submissionId", submission.getId());
        result.put("score", submission.getScore());
        result.put("totalPoints", test.getTotalPoints());
        result.put("correctCount", submission.getCorrectAnswers());
        result.put("wrongCount", submission.getWrongAnswers());
        result.put("totalQuestions", submission.getTotalQuestions());
        result.put("submittedAt", submission.getSubmittedAt());
        
        // Calculate percentage
        int totalPoints = test.getTotalPoints() != null ? test.getTotalPoints() : 0;
        double percentage = totalPoints > 0 ? (submission.getScore() * 100.0 / totalPoints) : 0;
        result.put("percentage", Math.round(percentage * 10) / 10.0);
        
        // Grade
        String grade;
        if (percentage >= 90) grade = "Xuất sắc";
        else if (percentage >= 80) grade = "Giỏi";
        else if (percentage >= 70) grade = "Khá";
        else if (percentage >= 50) grade = "Trung bình";
        else grade = "Cần cố gắng";
        result.put("grade", grade);
        
        // Test info
        Map<String, Object> testInfo = new HashMap<>();
        testInfo.put("id", test.getId());
        testInfo.put("title", test.getTitle());
        testInfo.put("duration", test.getDuration());
        if (test.getSubject() != null) {
            testInfo.put("subjectName", test.getSubject().getName());
        }
        result.put("test", testInfo);
        
        // Create a map of student answers by question ID for quick lookup
        Map<Long, com.smartlearning.entity.StudentAnswer> answersByQuestionId = new HashMap<>();
        System.out.println("=== BUILD RESULT DEBUG ===");
        System.out.println("Submission answers count: " + submission.getAnswers().size());
        for (var answer : submission.getAnswers()) {
            Long qId = answer.getQuestion().getId();
            answersByQuestionId.put(qId, answer);
            System.out.println("Answer for question " + qId + 
                ", selectedOption: " + (answer.getSelectedOption() != null ? answer.getSelectedOption().getId() : "null") +
                ", isCorrect: " + answer.getIsCorrect());
        }
        
        // Detailed answers with analysis - iterate through ALL questions in test
        List<Map<String, Object>> answersDetail = new ArrayList<>();
        Map<String, int[]> topicStats = new HashMap<>(); // [correct, total]
        Map<String, int[]> difficultyStats = new HashMap<>();
        
        // Process ALL questions from the test
        System.out.println("Test questions count: " + (test.getQuestions() != null ? test.getQuestions().size() : 0));
        if (test.getQuestions() != null) {
            for (var question : test.getQuestions()) {
                Map<String, Object> answerDto = new HashMap<>();
                var studentAnswer = answersByQuestionId.get(question.getId());
                
                System.out.println("Processing question " + question.getId() + 
                    ", found studentAnswer: " + (studentAnswer != null));
                
                answerDto.put("questionId", question.getId());
                answerDto.put("questionContent", question.getContent());
                answerDto.put("questionType", question.getType());
                answerDto.put("maxPoints", question.getPoints());
                
                // Check if student answered this question
                boolean isCorrect = false;
                int pointsEarned = 0;
                
                if (studentAnswer != null) {
                    isCorrect = Boolean.TRUE.equals(studentAnswer.getIsCorrect());
                    pointsEarned = studentAnswer.getPointsEarned() != null ? studentAnswer.getPointsEarned() : 0;
                    
                    // Get selected option from the relationship
                    com.smartlearning.entity.QuestionOption selectedOpt = studentAnswer.getSelectedOption();
                    
                    System.out.println("  studentAnswer.getSelectedOption(): " + 
                        (selectedOpt != null ? selectedOpt.getId() + " - " + selectedOpt.getContent() : "NULL"));
                    
                    // Student's answer
                    if (selectedOpt != null) {
                        // MCQ answer
                        answerDto.put("selectedAnswer", selectedOpt.getContent());
                        answerDto.put("selectedOptionId", selectedOpt.getId());
                        // Find the index of selected option in sorted list
                        String selectedLabel = getOptionLabel(question.getOptions(), selectedOpt.getId());
                        answerDto.put("selectedLabel", selectedLabel);
                        System.out.println("  Set selectedAnswer: " + selectedOpt.getContent() + 
                            ", selectedLabel: " + selectedLabel);
                    } else if (question.getType() == com.smartlearning.entity.Question.QuestionType.SHORT_ANSWER) {
                        // Short answer - include both solution and final answer
                        answerDto.put("selectedAnswer", studentAnswer.getAnswerText());
                        answerDto.put("finalAnswer", studentAnswer.getFinalAnswer());
                        answerDto.put("solutionScore", studentAnswer.getSolutionScore());
                        System.out.println("  Short answer - textAnswer: " + studentAnswer.getAnswerText() + 
                            ", finalAnswer: " + studentAnswer.getFinalAnswer() +
                            ", solutionScore: " + studentAnswer.getSolutionScore());
                    } else {
                        System.out.println("  WARNING: studentAnswer exists but no selectedOption or selectedOptionId!");
                        // Set empty values to indicate no answer
                        answerDto.put("selectedAnswer", null);
                        answerDto.put("selectedOptionId", null);
                        answerDto.put("selectedLabel", null);
                    }
                } else {
                    System.out.println("  WARNING: No studentAnswer found for question " + question.getId());
                    // Set empty values for unanswered questions
                    answerDto.put("selectedAnswer", null);
                    answerDto.put("selectedOptionId", null);
                    answerDto.put("selectedLabel", null);
                }
                
                answerDto.put("isCorrect", isCorrect);
                answerDto.put("pointsEarned", pointsEarned);
                
                // Correct answer for MCQ
                if (question.getOptions() != null && !question.getOptions().isEmpty()) {
                    // Sort options by order
                    var sortedOptions = question.getOptions().stream()
                            .sorted((a, b) -> {
                                Integer orderA = a.getOrder() != null ? a.getOrder() : 0;
                                Integer orderB = b.getOrder() != null ? b.getOrder() : 0;
                                return orderA.compareTo(orderB);
                            })
                            .toList();
                    
                    // Find correct option
                    for (int i = 0; i < sortedOptions.size(); i++) {
                        var opt = sortedOptions.get(i);
                        if (Boolean.TRUE.equals(opt.getIsCorrect())) {
                            answerDto.put("correctAnswer", opt.getContent());
                            answerDto.put("correctLabel", String.valueOf((char)('A' + i)));
                            answerDto.put("explanation", opt.getExplanation());
                            break;
                        }
                    }
                    
                    // All options for display with correct labels
                    List<Map<String, Object>> options = new ArrayList<>();
                    for (int i = 0; i < sortedOptions.size(); i++) {
                        var opt = sortedOptions.get(i);
                        Map<String, Object> optDto = new HashMap<>();
                        optDto.put("id", opt.getId());
                        optDto.put("content", opt.getContent());
                        optDto.put("isCorrect", opt.getIsCorrect());
                        optDto.put("label", String.valueOf((char)('A' + i)));
                        options.add(optDto);
                    }
                    answerDto.put("options", options);
                }
                
                // For short answer questions, include expected answer and sample solution
                if (question.getType() == com.smartlearning.entity.Question.QuestionType.SHORT_ANSWER) {
                    answerDto.put("expectedAnswer", question.getExpectedAnswer());
                    answerDto.put("correctAnswer", question.getCorrectAnswer());
                    answerDto.put("explanation", question.getExplanation());
                }
                
                // Topic and difficulty for analysis
                if (question.getTopic() != null) {
                    String topicName = question.getTopic().getName();
                    answerDto.put("topicName", topicName);
                    topicStats.computeIfAbsent(topicName, k -> new int[]{0, 0});
                    topicStats.get(topicName)[1]++;
                    if (isCorrect) {
                        topicStats.get(topicName)[0]++;
                    }
                }
                
                if (question.getDifficulty() != null) {
                    String diff = question.getDifficulty().name();
                    answerDto.put("difficulty", diff);
                    difficultyStats.computeIfAbsent(diff, k -> new int[]{0, 0});
                    difficultyStats.get(diff)[1]++;
                    if (isCorrect) {
                        difficultyStats.get(diff)[0]++;
                    }
                }
                
                answersDetail.add(answerDto);
            }
        }
        result.put("answers", answersDetail);
        
        // Topic analysis
        Map<String, String> diffLabels = Map.of("EASY", "Dễ", "MEDIUM", "Trung bình", "HARD", "Khó");
        
        List<Map<String, Object>> topicAnalysis = new ArrayList<>();
        for (var entry : topicStats.entrySet()) {
            Map<String, Object> topic = new HashMap<>();
            topic.put("name", entry.getKey());
            topic.put("correct", entry.getValue()[0]);
            topic.put("total", entry.getValue()[1]);
            int rate = entry.getValue()[1] > 0 ? (entry.getValue()[0] * 100 / entry.getValue()[1]) : 0;
            topic.put("rate", rate);
            topic.put("status", rate >= 60 ? "good" : "weak");
            topicAnalysis.add(topic);
        }
        result.put("topicAnalysis", topicAnalysis);
        
        // Difficulty analysis
        List<Map<String, Object>> difficultyAnalysis = new ArrayList<>();
        for (var entry : difficultyStats.entrySet()) {
            Map<String, Object> diff = new HashMap<>();
            diff.put("level", entry.getKey());
            diff.put("label", diffLabels.getOrDefault(entry.getKey(), entry.getKey()));
            diff.put("correct", entry.getValue()[0]);
            diff.put("total", entry.getValue()[1]);
            int rate = entry.getValue()[1] > 0 ? (entry.getValue()[0] * 100 / entry.getValue()[1]) : 0;
            diff.put("rate", rate);
            difficultyAnalysis.add(diff);
        }
        result.put("difficultyAnalysis", difficultyAnalysis);
        
        // Recommendations
        List<String> recommendations = new ArrayList<>();
        for (var entry : topicStats.entrySet()) {
            int rate = entry.getValue()[1] > 0 ? (entry.getValue()[0] * 100 / entry.getValue()[1]) : 0;
            if (rate < 60) {
                recommendations.add("Cần ôn tập thêm chủ đề: " + entry.getKey());
            }
        }
        if (percentage < 50) {
            recommendations.add("Hãy xem lại các câu trả lời sai và đọc kỹ giải thích");
        }
        if (percentage >= 80) {
            recommendations.add("Tuyệt vời! Hãy tiếp tục phát huy");
        }
        result.put("recommendations", recommendations);
        
        return result;
    }
}
