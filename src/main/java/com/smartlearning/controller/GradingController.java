package com.smartlearning.controller;

import com.smartlearning.dto.*;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.StudentAnswer;
import com.smartlearning.entity.TestSubmission;
import com.smartlearning.entity.User;
import com.smartlearning.exception.FeedbackAccessDeniedException;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.QuestionRepository;
import com.smartlearning.repository.TestSubmissionRepository;
import com.smartlearning.repository.UserRepository;
import com.smartlearning.service.AutoGradingService;
import com.smartlearning.service.AutoGradingService.AutoGradingResult;
import com.smartlearning.service.AutoGradingService.KeyPointMatch;
import com.smartlearning.service.FeedbackService;
import com.smartlearning.service.GradingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Controller for Grading API
 * Requirements: 6.1, 6.2, 7.1, 7.4
 * 
 * Endpoints:
 * - POST /api/grading/mcq - Grade MCQ answer
 * - POST /api/grading/short-answer/auto - Auto-grade short answer
 * - POST /api/grading/short-answer/manual - Manual grade short answer
 * - GET /api/grading/feedback/{submissionId} - Get detailed feedback for submission
 */
@RestController
@RequestMapping("/api/grading")
@Validated
@Tag(name = "Grading & Feedback", description = "APIs for grading answers and providing detailed feedback")
public class GradingController {
    
    private static final Logger logger = LoggerFactory.getLogger(GradingController.class);
    
    private final GradingService gradingService;
    private final AutoGradingService autoGradingService;
    private final FeedbackService feedbackService;
    private final QuestionRepository questionRepository;
    private final TestSubmissionRepository testSubmissionRepository;
    private final UserRepository userRepository;

    @Autowired
    public GradingController(GradingService gradingService, AutoGradingService autoGradingService,
                            FeedbackService feedbackService, QuestionRepository questionRepository,
                            TestSubmissionRepository testSubmissionRepository, UserRepository userRepository) {
        this.gradingService = gradingService;
        this.autoGradingService = autoGradingService;
        this.feedbackService = feedbackService;
        this.questionRepository = questionRepository;
        this.testSubmissionRepository = testSubmissionRepository;
        this.userRepository = userRepository;
    }

    
    /**
     * Grade MCQ answer
     * POST /api/grading/mcq
     * Requirements: 6.1, 6.2
     * 
     * Compares student's answer with correct answer(s) and returns grading result
     */
    @PostMapping("/mcq")
    @PreAuthorize("hasAnyRole('TEACHER', 'STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<MCQGradingResult>> gradeMCQ(
            @Valid @RequestBody MCQGradingRequest request) {
        
        logger.debug("Grading MCQ for question ID: {}", request.getQuestionId());
        
        MCQGradingResult result = gradingService.gradeMCQ(request);
        
        return ResponseEntity.ok(ApiResponse.success("Chấm điểm trắc nghiệm thành công", result));
    }
    
    /**
     * Get detailed feedback for MCQ answer
     * POST /api/grading/mcq/feedback
     * Requirements: 6.2, 6.3
     * 
     * Returns detailed explanation for MCQ answer including why correct/incorrect
     */
    @PostMapping("/mcq/feedback")
    @PreAuthorize("hasAnyRole('TEACHER', 'STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<MCQFeedbackDTO>> getMCQFeedback(
            @Valid @RequestBody MCQGradingRequest request) {
        
        logger.debug("Getting MCQ feedback for question ID: {}", request.getQuestionId());
        
        MCQFeedbackDTO feedback = gradingService.getDetailedFeedback(request);
        
        return ResponseEntity.ok(ApiResponse.success("Lấy giải thích chi tiết thành công", feedback));
    }
    
    /**
     * Auto-grade short answer question
     * POST /api/grading/short-answer/auto
     * Requirements: 7.4, 7.5
     * 
     * Uses keyword matching and similarity scoring to auto-grade short answer
     */
    @PostMapping("/short-answer/auto")
    @PreAuthorize("hasAnyRole('TEACHER', 'STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ShortAnswerGradingResult>> autoGradeShortAnswer(
            @Valid @RequestBody ShortAnswerGradingRequest request) {
        
        logger.debug("Auto-grading short answer for question ID: {}", request.getQuestionId());
        
        // Call auto-grading service
        AutoGradingResult serviceResult = autoGradingService.autoGradeShortAnswer(
                request.getQuestionId(), request.getStudentAnswer());
        
        // Convert to DTO
        ShortAnswerGradingResult result = convertToGradingResult(serviceResult);
        
        return ResponseEntity.ok(ApiResponse.success("Chấm điểm tự động thành công", result));
    }
    
    /**
     * Manual grade short answer question
     * POST /api/grading/short-answer/manual
     * Requirements: 7.1
     * 
     * Allows teacher to manually grade short answer with custom points and feedback
     */
    @PostMapping("/short-answer/manual")
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<ManualGradingResult>> manualGradeShortAnswer(
            @Valid @RequestBody ManualGradingRequest request,
            Authentication authentication) {
        
        logger.debug("Manual grading for question ID: {} in submission ID: {}", 
                request.getQuestionId(), request.getSubmissionId());
        
        Long teacherId = getTeacherIdFromAuth(authentication);
        
        // Validate question exists
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new QuestionNotFoundException(request.getQuestionId()));
        
        // Validate submission exists
        TestSubmission submission = testSubmissionRepository.findById(request.getSubmissionId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Không tìm thấy bài nộp với ID: " + request.getSubmissionId()));
        
        // Validate points don't exceed max points
        if (request.getPointsEarned() > question.getPoints()) {
            throw new IllegalArgumentException(
                    String.format("Điểm chấm (%d) không được vượt quá điểm tối đa (%d)", 
                            request.getPointsEarned(), question.getPoints()));
        }
        
        // Find the student answer for this question in the submission
        Optional<StudentAnswer> studentAnswerOpt = submission.getAnswers().stream()
                .filter(a -> a.getQuestion().getId().equals(request.getQuestionId()))
                .findFirst();
        
        if (studentAnswerOpt.isEmpty()) {
            throw new IllegalArgumentException(
                    "Không tìm thấy câu trả lời cho câu hỏi này trong bài nộp");
        }
        
        StudentAnswer studentAnswer = studentAnswerOpt.get();
        
        // Update the student answer with manual grading
        studentAnswer.setPointsEarned(request.getPointsEarned());
        studentAnswer.setFeedback(request.getTeacherFeedback());
        
        // Save the updated submission
        testSubmissionRepository.save(submission);
        
        ManualGradingResult result = ManualGradingResult.success(
                request.getQuestionId(),
                request.getSubmissionId(),
                request.getPointsEarned(),
                question.getPoints(),
                request.getTeacherFeedback()
        );
        
        logger.info("Manual grading completed for question {} in submission {} by teacher {}", 
                request.getQuestionId(), request.getSubmissionId(), teacherId);
        
        return ResponseEntity.ok(ApiResponse.success("Chấm điểm thủ công thành công", result));
    }

    
    /**
     * Get detailed feedback for a submission
     * GET /api/grading/feedback/{submissionId}
     * Requirements: 6.4, 6.5, 7.2, 7.3
     * 
     * Returns detailed feedback for all questions in a submitted test
     * Only accessible after test submission
     */
    @GetMapping("/feedback/{submissionId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<Object>>> getDetailedFeedback(
            @PathVariable @NotNull @Positive(message = "Submission ID phải là số dương") Long submissionId,
            Authentication authentication) {
        
        logger.debug("Getting detailed feedback for submission ID: {}", submissionId);
        
        Long userId = getUserIdFromAuth(authentication);
        String role = getRoleFromAuth(authentication);
        
        // For students, verify they own the submission
        if ("ROLE_STUDENT".equals(role)) {
            List<Object> feedback = feedbackService.getAllFeedbackForSubmission(submissionId, userId);
            return ResponseEntity.ok(ApiResponse.success("Lấy giải thích chi tiết thành công", feedback));
        }
        
        // For teachers and admins, get the submission and verify access
        TestSubmission submission = testSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new FeedbackAccessDeniedException(userId, 0L, 
                        "Không tìm thấy bài nộp với ID: " + submissionId));
        
        // Teachers can view feedback for submissions in their tests
        List<Object> feedback = feedbackService.getAllFeedbackForSubmission(
                submissionId, submission.getStudent().getId());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy giải thích chi tiết thành công", feedback));
    }
    
    /**
     * Get detailed feedback for a specific question in a submission
     * GET /api/grading/feedback/{submissionId}/question/{questionId}
     * Requirements: 6.4, 7.2
     */
    @GetMapping("/feedback/{submissionId}/question/{questionId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'STUDENT', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Object>> getFeedbackForQuestion(
            @PathVariable @NotNull @Positive(message = "Submission ID phải là số dương") Long submissionId,
            @PathVariable @NotNull @Positive(message = "Question ID phải là số dương") Long questionId,
            Authentication authentication) {
        
        logger.debug("Getting feedback for submission {} question {}", submissionId, questionId);
        
        Long userId = getUserIdFromAuth(authentication);
        String role = getRoleFromAuth(authentication);
        
        // For students, verify they own the submission
        if ("ROLE_STUDENT".equals(role)) {
            Object feedback = feedbackService.getFeedbackForAnswer(submissionId, questionId, userId);
            return ResponseEntity.ok(ApiResponse.success("Lấy giải thích chi tiết thành công", feedback));
        }
        
        // For teachers and admins, get the submission and verify access
        TestSubmission submission = testSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new FeedbackAccessDeniedException(userId, questionId, 
                        "Không tìm thấy bài nộp với ID: " + submissionId));
        
        Object feedback = feedbackService.getFeedbackForAnswer(
                submissionId, questionId, submission.getStudent().getId());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy giải thích chi tiết thành công", feedback));
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Convert AutoGradingResult to ShortAnswerGradingResult DTO
     */
    private ShortAnswerGradingResult convertToGradingResult(AutoGradingResult serviceResult) {
        ShortAnswerGradingResult result = new ShortAnswerGradingResult();
        result.setQuestionId(serviceResult.getQuestionId());
        result.setStudentAnswer(serviceResult.getStudentAnswer());
        result.setModelAnswer(serviceResult.getModelAnswer());
        result.setPointsEarned(serviceResult.getPointsEarned());
        result.setMaxPoints(serviceResult.getMaxPoints());
        result.setMatchPercentage(serviceResult.getMatchPercentage());
        result.setTotalKeyPoints(serviceResult.getTotalKeyPoints());
        result.setMatchedKeyPointsCount(serviceResult.getMatchedKeyPointsCount());
        
        // Convert key point matches
        List<ShortAnswerGradingResult.KeyPointMatchResult> keyPointMatches = new ArrayList<>();
        if (serviceResult.getKeyPointMatches() != null) {
            for (KeyPointMatch match : serviceResult.getKeyPointMatches()) {
                keyPointMatches.add(new ShortAnswerGradingResult.KeyPointMatchResult(
                        match.getKeyPointContent(),
                        match.isMatched(),
                        match.getMatchScore(),
                        match.getMatchedKeywords(),
                        match.getUnmatchedKeywords()
                ));
            }
        }
        result.setKeyPointMatches(keyPointMatches);
        
        return result;
    }
    
    /**
     * Get user ID from authentication context
     */
    private Long getUserIdFromAuth(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
    
    /**
     * Get teacher ID from authentication context
     */
    private Long getTeacherIdFromAuth(Authentication authentication) {
        return getUserIdFromAuth(authentication);
    }
    
    /**
     * Get role from authentication context
     */
    private String getRoleFromAuth(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .findFirst()
                .map(Object::toString)
                .orElse("");
    }
}
