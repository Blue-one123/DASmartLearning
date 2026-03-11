package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.*;
import com.smartlearning.entity.User;
import com.smartlearning.entity.UserVocabulary;
import com.smartlearning.repository.UserRepository;
import com.smartlearning.service.PracticeEngine;
import com.smartlearning.service.ReviewEngine;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for student vocabulary review.
 * Implements Requirements: 7.8, 14.1, 14.2, 14.3, 19.5, 19.7
 */
@RestController
@RequestMapping("/student/vocabulary/review")
@PreAuthorize("hasAnyRole('STUDENT', 'SUPER_ADMIN')")
@Tag(name = "Student - Vocabulary Review", description = "APIs for vocabulary review and spaced repetition")
public class ReviewController {

    private static final Logger logger = LoggerFactory.getLogger(ReviewController.class);

    private final ReviewEngine reviewEngine;
    private final PracticeEngine practiceEngine;
    private final UserRepository userRepository;

    @Autowired
    public ReviewController(ReviewEngine reviewEngine,
                           PracticeEngine practiceEngine,
                           UserRepository userRepository) {
        this.reviewEngine = reviewEngine;
        this.practiceEngine = practiceEngine;
        this.userRepository = userRepository;
    }

    /**
     * Get words due for review.
     * Requirements: 7.8, 19.5
     */
    @GetMapping("/words")
    @Operation(summary = "Get words due for review", description = "Returns words that are due for review based on spaced repetition algorithm")
    public ResponseEntity<ApiResponse<List<UserVocabularyDTO>>> getWordsForReview(
            @RequestParam(defaultValue = "20") Integer count,
            Authentication authentication) {
        logger.info("GET /api/student/vocabulary/review/words - count: {}", count);

        try {
            Long userId = getUserIdFromAuth(authentication);

            List<UserVocabulary> wordsForReview = reviewEngine.getWordsForReview(userId, count);
            List<UserVocabularyDTO> wordDTOs = wordsForReview.stream()
                    .map(UserVocabularyDTO::fromEntity)
                    .collect(Collectors.toList());

            String message = wordDTOs.isEmpty()
                    ? "Không có từ nào cần ôn tập hôm nay"
                    : "Lấy danh sách từ cần ôn tập thành công";

            return ResponseEntity.ok(ApiResponse.success(message, wordDTOs));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to get words for review: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }


    /**
     * Create a review session with mixed practice types.
     * Requirements: 14.1, 19.5, 19.6
     */
    @PostMapping("/session")
    @Operation(summary = "Create review session", description = "Creates a new review session with mixed practice questions")
    public ResponseEntity<ApiResponse<ReviewSessionDTO>> createReviewSession(
            @Valid @RequestBody CreateReviewSessionRequest request,
            Authentication authentication) {
        logger.info("POST /api/student/vocabulary/review/session - wordCount: {}", request.getWordCount());

        try {
            User user = getUserFromAuth(authentication);

            ReviewSessionDTO session = practiceEngine.createReviewSession(user, request.getWordCount());

            return ResponseEntity.ok(ApiResponse.success("Tạo phiên ôn tập thành công", session));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create review session: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Submit answer for a practice question.
     * Requirements: 14.2
     */
    @PostMapping("/answer")
    @Operation(summary = "Submit answer", description = "Submits an answer for a practice question in the review session")
    public ResponseEntity<ApiResponse<AnswerResultDTO>> submitAnswer(
            @RequestParam Long sessionId,
            @RequestParam Long vocabularyId,
            @RequestParam String practiceType,
            @Valid @RequestBody SubmitAnswerRequest request,
            Authentication authentication) {
        logger.info("POST /api/student/vocabulary/review/answer - sessionId: {}, vocabularyId: {}, type: {}",
                sessionId, vocabularyId, practiceType);

        try {
            boolean isCorrect = practiceEngine.submitAnswer(
                    sessionId, vocabularyId, practiceType, request.getAnswer());

            AnswerResultDTO result = new AnswerResultDTO(isCorrect);

            String message = isCorrect ? "Chính xác!" : "Chưa đúng, hãy thử lại!";
            return ResponseEntity.ok(ApiResponse.success(message, result));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to submit answer: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Complete a review session.
     * Requirements: 14.3
     */
    @PostMapping("/complete")
    @Operation(summary = "Complete review session", description = "Completes the review session and returns results")
    public ResponseEntity<ApiResponse<PracticeResultDTO>> completeSession(
            @RequestParam Long sessionId,
            Authentication authentication) {
        logger.info("POST /api/student/vocabulary/review/complete - sessionId: {}", sessionId);

        try {
            PracticeResultDTO result = practiceEngine.completeSession(sessionId);

            return ResponseEntity.ok(ApiResponse.success("Hoàn thành phiên ôn tập", result));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to complete session: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Self-assess vocabulary knowledge.
     * Requirements: 19.7
     */
    @PostMapping("/self-assess")
    @Operation(summary = "Self-assess vocabulary", description = "Allows student to self-assess their knowledge of a word")
    public ResponseEntity<ApiResponse<Void>> selfAssess(
            @Valid @RequestBody SelfAssessRequest request,
            Authentication authentication) {
        logger.info("POST /api/student/vocabulary/review/self-assess - vocabularyId: {}, assessment: {}",
                request.getVocabularyId(), request.getAssessment());

        try {
            Long userId = getUserIdFromAuth(authentication);

            reviewEngine.processSelfAssessment(userId, request.getVocabularyId(), request.getAssessment());

            return ResponseEntity.ok(ApiResponse.success("Lưu đánh giá thành công", null));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to process self-assessment: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get more words for review after completing a session.
     * Excludes words completed successfully in previous session.
     * Includes failed words and overdue words.
     * Requirements: 19.8, 19.9
     */
    @PostMapping("/more")
    @Operation(summary = "Review more words", description = "Get additional words for review after completing a session")
    public ResponseEntity<ApiResponse<ReviewSessionDTO>> reviewMore(
            @RequestParam Long previousSessionId,
            @RequestParam(defaultValue = "30") Integer count,
            Authentication authentication) {
        logger.info("POST /api/student/vocabulary/review/more - previousSessionId: {}, count: {}",
                previousSessionId, count);

        try {
            User user = getUserFromAuth(authentication);
            Long userId = user.getId();

            // Get words for review more
            List<UserVocabulary> reviewMoreWords = reviewEngine.getReviewMoreWords(
                userId, previousSessionId, count);

            if (reviewMoreWords.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.success(
                    "Không còn từ nào cần ôn thêm", null));
            }

            // Create new review session with these words
            ReviewSessionDTO session = practiceEngine.createReviewSessionWithWords(
                user, reviewMoreWords);

            String message = String.format("Có %d từ cần ôn thêm", reviewMoreWords.size());
            return ResponseEntity.ok(ApiResponse.success(message, session));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to get review more words: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== HELPER METHODS ====================

    private Long getUserIdFromAuth(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        return user.getId();
    }

    private User getUserFromAuth(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
    }

    /**
     * Simple DTO for answer result.
     */
    public static class AnswerResultDTO {
        private boolean correct;

        public AnswerResultDTO() {}

        public AnswerResultDTO(boolean correct) {
            this.correct = correct;
        }

        public boolean isCorrect() { return correct; }
        public void setCorrect(boolean correct) { this.correct = correct; }
    }
}
