package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.CreateVocabularyLevelRequest;
import com.smartlearning.dto.vocabulary.UpdateVocabularyLevelRequest;
import com.smartlearning.dto.vocabulary.VocabularyLevelDTO;
import com.smartlearning.entity.VocabularyLevel;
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
 * REST Controller for managing vocabulary levels (Admin).
 * Implements Requirements: 1.2, 1.3, 1.4
 */
@RestController
@RequestMapping("/admin/vocabulary/levels")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
@Tag(name = "Admin - Vocabulary Levels", description = "APIs for managing vocabulary levels")
public class VocabularyLevelController {

    private static final Logger logger = LoggerFactory.getLogger(VocabularyLevelController.class);

    private final VocabularyService vocabularyService;

    @Autowired
    public VocabularyLevelController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /**
     * Get all vocabulary levels ordered by orderIndex.
     * Requirements: 1.4
     */
    @GetMapping
    @Operation(summary = "Get all vocabulary levels", description = "Returns all vocabulary levels ordered by orderIndex")
    public ResponseEntity<ApiResponse<List<VocabularyLevelDTO>>> getAllLevels() {
        logger.info("GET /api/admin/vocabulary/levels - Fetching all levels");
        
        List<VocabularyLevel> levels = vocabularyService.getAllLevels();
        List<VocabularyLevelDTO> levelDTOs = levels.stream()
                .map(vocabularyService::convertLevelToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách cấp độ thành công", levelDTOs));
    }

    /**
     * Get a specific vocabulary level by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get vocabulary level by ID", description = "Returns a specific vocabulary level")
    public ResponseEntity<ApiResponse<VocabularyLevelDTO>> getLevelById(@PathVariable Long id) {
        logger.info("GET /api/admin/vocabulary/levels/{} - Fetching level", id);
        
        try {
            VocabularyLevel level = vocabularyService.getLevelById(id);
            VocabularyLevelDTO dto = vocabularyService.convertLevelToDTO(level);
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin cấp độ thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Level not found: {}", id);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Create a new vocabulary level.
     * Requirements: 1.2
     */
    @PostMapping
    @Operation(summary = "Create a new vocabulary level", description = "Creates a new vocabulary level with code, name, description, and orderIndex")
    public ResponseEntity<ApiResponse<VocabularyLevelDTO>> createLevel(
            @Valid @RequestBody CreateVocabularyLevelRequest request) {
        logger.info("POST /api/admin/vocabulary/levels - Creating level: {}", request.getCode());
        
        try {
            VocabularyLevel level = vocabularyService.createLevel(request);
            VocabularyLevelDTO dto = vocabularyService.convertLevelToDTO(level);
            return ResponseEntity.ok(ApiResponse.success("Tạo cấp độ thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create level: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update an existing vocabulary level.
     * Requirements: 1.2
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a vocabulary level", description = "Updates an existing vocabulary level")
    public ResponseEntity<ApiResponse<VocabularyLevelDTO>> updateLevel(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVocabularyLevelRequest request) {
        logger.info("PUT /api/admin/vocabulary/levels/{} - Updating level", id);
        
        try {
            VocabularyLevel level = vocabularyService.updateLevel(id, request);
            VocabularyLevelDTO dto = vocabularyService.convertLevelToDTO(level);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật cấp độ thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to update level {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Toggle vocabulary level active status.
     * Requirements: 1.3
     */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle vocabulary level status", description = "Toggles the isActive status of a vocabulary level")
    public ResponseEntity<ApiResponse<VocabularyLevelDTO>> toggleLevelStatus(@PathVariable Long id) {
        logger.info("PATCH /api/admin/vocabulary/levels/{}/toggle - Toggling status", id);
        
        try {
            VocabularyLevel level = vocabularyService.toggleLevelStatus(id);
            VocabularyLevelDTO dto = vocabularyService.convertLevelToDTO(level);
            String message = level.getIsActive() ? "Kích hoạt cấp độ thành công" : "Vô hiệu hóa cấp độ thành công";
            return ResponseEntity.ok(ApiResponse.success(message, dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to toggle level {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
