package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.CreateVocabularyTopicRequest;
import com.smartlearning.dto.vocabulary.UpdateVocabularyTopicRequest;
import com.smartlearning.dto.vocabulary.VocabularyTopicDTO;
import com.smartlearning.entity.VocabularyTopic;
import com.smartlearning.service.VocabularyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for managing vocabulary topics (Admin).
 * Implements Requirements: 2.1, 2.2, 2.3, 2.4
 */
@RestController
@RequestMapping("/admin/vocabulary/topics")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
@Tag(name = "Admin - Vocabulary Topics", description = "APIs for managing vocabulary topics")
public class VocabularyTopicController {

    private static final Logger logger = LoggerFactory.getLogger(VocabularyTopicController.class);

    private final VocabularyService vocabularyService;

    @Autowired
    public VocabularyTopicController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /**
     * Get all vocabulary topics, optionally filtered by level.
     * Requirements: 2.3
     */
    @GetMapping
    @Operation(summary = "Get vocabulary topics", description = "Returns vocabulary topics, optionally filtered by level")
    public ResponseEntity<ApiResponse<List<VocabularyTopicDTO>>> getTopics(
            @RequestParam(required = false) Long levelId) {
        logger.info("GET /api/admin/vocabulary/topics - Fetching topics, levelId: {}", levelId);
        
        List<VocabularyTopic> topics;
        if (levelId != null) {
            topics = vocabularyService.getTopicsByLevel(levelId);
        } else {
            // Get all topics by fetching from all levels
            topics = vocabularyService.getAllLevels().stream()
                    .flatMap(level -> vocabularyService.getTopicsByLevel(level.getId()).stream())
                    .collect(Collectors.toList());
        }
        
        List<VocabularyTopicDTO> topicDTOs = topics.stream()
                .map(vocabularyService::convertTopicToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chủ đề thành công", topicDTOs));
    }

    /**
     * Get a specific vocabulary topic by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get vocabulary topic by ID", description = "Returns a specific vocabulary topic")
    public ResponseEntity<ApiResponse<VocabularyTopicDTO>> getTopicById(@PathVariable Long id) {
        logger.info("GET /api/admin/vocabulary/topics/{} - Fetching topic", id);
        
        try {
            VocabularyTopic topic = vocabularyService.getTopicById(id);
            VocabularyTopicDTO dto = vocabularyService.convertTopicToDTO(topic);
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin chủ đề thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Topic not found: {}", id);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Create a new vocabulary topic.
     * Requirements: 2.1, 2.2
     */
    @PostMapping
    @Operation(summary = "Create a new vocabulary topic", description = "Creates a new vocabulary topic with level association")
    public ResponseEntity<ApiResponse<VocabularyTopicDTO>> createTopic(
            @Valid @RequestBody CreateVocabularyTopicRequest request) {
        logger.info("POST /api/admin/vocabulary/topics - Creating topic: {} for level: {}", 
                request.getName(), request.getLevelId());
        
        try {
            VocabularyTopic topic = vocabularyService.createTopic(request);
            VocabularyTopicDTO dto = vocabularyService.convertTopicToDTO(topic);
            return ResponseEntity.ok(ApiResponse.success("Tạo chủ đề thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create topic: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update an existing vocabulary topic.
     * Requirements: 2.1
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a vocabulary topic", description = "Updates an existing vocabulary topic")
    public ResponseEntity<ApiResponse<VocabularyTopicDTO>> updateTopic(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVocabularyTopicRequest request) {
        logger.info("PUT /api/admin/vocabulary/topics/{} - Updating topic", id);
        
        try {
            VocabularyTopic topic = vocabularyService.updateTopic(id, request);
            VocabularyTopicDTO dto = vocabularyService.convertTopicToDTO(topic);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật chủ đề thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to update topic {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Toggle vocabulary topic active status.
     * Requirements: 2.4
     */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle vocabulary topic status", description = "Toggles the isActive status of a vocabulary topic")
    public ResponseEntity<ApiResponse<VocabularyTopicDTO>> toggleTopicStatus(@PathVariable Long id) {
        logger.info("PATCH /api/admin/vocabulary/topics/{}/toggle - Toggling status", id);
        
        try {
            VocabularyTopic topic = vocabularyService.toggleTopicStatus(id);
            VocabularyTopicDTO dto = vocabularyService.convertTopicToDTO(topic);
            String message = topic.getIsActive() ? "Kích hoạt chủ đề thành công" : "Vô hiệu hóa chủ đề thành công";
            return ResponseEntity.ok(ApiResponse.success(message, dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to toggle topic {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
