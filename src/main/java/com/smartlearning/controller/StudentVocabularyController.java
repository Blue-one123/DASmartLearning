package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.*;
import com.smartlearning.entity.*;
import com.smartlearning.repository.UserRepository;
import com.smartlearning.service.LearningService;
import com.smartlearning.service.VocabularyService;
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
 * REST Controller for student vocabulary learning.
 * Implements Requirements: 5.1, 5.6, 6.1, 19.1, 19.2, 19.3
 */
@RestController
@RequestMapping("/student/vocabulary")
@PreAuthorize("hasAnyRole('STUDENT', 'SUPER_ADMIN')")
@Tag(name = "Student - Vocabulary Learning", description = "APIs for student vocabulary learning")
public class StudentVocabularyController {

    private static final Logger logger = LoggerFactory.getLogger(StudentVocabularyController.class);

    private final VocabularyService vocabularyService;
    private final LearningService learningService;
    private final UserRepository userRepository;

    @Autowired
    public StudentVocabularyController(VocabularyService vocabularyService, 
                                       LearningService learningService,
                                       UserRepository userRepository) {
        this.vocabularyService = vocabularyService;
        this.learningService = learningService;
        this.userRepository = userRepository;
    }

    /**
     * Get active vocabulary levels for student.
     * Requirements: 19.1
     */
    @GetMapping("/levels")
    @Operation(summary = "Get active vocabulary levels", description = "Returns active vocabulary levels for student selection")
    public ResponseEntity<ApiResponse<List<VocabularyLevelDTO>>> getActiveLevels() {
        logger.info("GET /api/student/vocabulary/levels - Fetching active levels");
        
        List<VocabularyLevel> levels = vocabularyService.getActiveLevels();
        List<VocabularyLevelDTO> levelDTOs = levels.stream()
                .map(vocabularyService::convertLevelToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cấp độ thành công", levelDTOs));
    }

    /**
     * Get active vocabulary topics for a level.
     * Requirements: 19.2
     */
    @GetMapping("/topics")
    @Operation(summary = "Get active vocabulary topics", description = "Returns active vocabulary topics for a specific level")
    public ResponseEntity<ApiResponse<List<VocabularyTopicDTO>>> getActiveTopics(
            @RequestParam Long levelId) {
        logger.info("GET /api/student/vocabulary/topics - Fetching active topics for level: {}", levelId);
        
        List<VocabularyTopic> topics = vocabularyService.getActiveTopicsByLevel(levelId);
        List<VocabularyTopicDTO> topicDTOs = topics.stream()
                .map(vocabularyService::convertTopicToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chủ đề thành công", topicDTOs));
    }

    /**
     * Get daily learning words for student.
     * Requirements: 5.1
     */
    @GetMapping("/daily-learning")
    @Operation(summary = "Get daily learning words", description = "Returns up to 25 new words for daily learning")
    public ResponseEntity<ApiResponse<List<VocabularyDTO>>> getDailyLearningWords(
            @RequestParam Long levelId,
            @RequestParam Long topicId,
            @RequestParam(defaultValue = "25") Integer count,
            Authentication authentication) {
        logger.info("GET /api/student/vocabulary/daily-learning - levelId: {}, topicId: {}, count: {}", 
                levelId, topicId, count);
        
        try {
            Long userId = getUserIdFromAuth(authentication);
            
            List<Vocabulary> words = learningService.getDailyLearningWords(userId, levelId, topicId, count);
            List<VocabularyDTO> wordDTOs = words.stream()
                    .map(vocabularyService::convertVocabularyToDTO)
                    .collect(Collectors.toList());
            
            String message = words.isEmpty() 
                    ? "Bạn đã học hết từ vựng trong chủ đề này" 
                    : "Lấy danh sách từ vựng thành công";
            
            return ResponseEntity.ok(ApiResponse.success(message, wordDTOs));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to get daily learning words: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Record learning progress when student completes learning a word.
     * Requirements: 5.6, 6.1
     */
    @PostMapping("/learn")
    @Operation(summary = "Record learning progress", description = "Records learning progress with difficulty rating")
    public ResponseEntity<ApiResponse<UserVocabularyDTO>> recordLearning(
            @Valid @RequestBody RecordLearningRequest request,
            Authentication authentication) {
        logger.info("POST /api/student/vocabulary/learn - vocabularyId: {}, difficulty: {}", 
                request.getVocabularyId(), request.getUserDifficulty());
        
        try {
            Long userId = getUserIdFromAuth(authentication);
            
            UserVocabulary userVocabulary = learningService.recordLearning(
                    userId, request.getVocabularyId(), request.getUserDifficulty());
            UserVocabularyDTO dto = UserVocabularyDTO.fromEntity(userVocabulary);
            
            return ResponseEntity.ok(ApiResponse.success("Lưu tiến độ học thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to record learning: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get learning progress for student.
     * Requirements: 6.1, 19.3
     */
    @GetMapping("/progress")
    @Operation(summary = "Get learning progress", description = "Returns learning progress statistics")
    public ResponseEntity<ApiResponse<LearningProgressDTO>> getLearningProgress(
            @RequestParam(required = false) Long levelId,
            @RequestParam(required = false) Long topicId,
            Authentication authentication) {
        logger.info("GET /api/student/vocabulary/progress - levelId: {}, topicId: {}", levelId, topicId);
        
        try {
            Long userId = getUserIdFromAuth(authentication);
            
            LearningProgressDTO progress = learningService.getLearningProgress(userId, levelId, topicId);
            
            return ResponseEntity.ok(ApiResponse.success("Lấy tiến độ học thành công", progress));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to get learning progress: {}", e.getMessage());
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
}
