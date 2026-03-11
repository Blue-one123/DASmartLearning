package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.CreatePracticeTypeRequest;
import com.smartlearning.dto.vocabulary.PracticeTypeDTO;
import com.smartlearning.entity.PracticeType;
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
 * REST Controller for managing practice types (Admin).
 * Implements Requirements: 15.1, 15.2, 15.3
 */
@RestController
@RequestMapping("/admin/vocabulary/practice-types")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
@Tag(name = "Admin - Practice Types", description = "APIs for managing practice types")
public class PracticeTypeController {

    private static final Logger logger = LoggerFactory.getLogger(PracticeTypeController.class);

    private final VocabularyService vocabularyService;

    @Autowired
    public PracticeTypeController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /**
     * Get all practice types.
     * Requirements: 15.1
     */
    @GetMapping
    @Operation(summary = "Get all practice types", description = "Returns all practice types with their status")
    public ResponseEntity<ApiResponse<List<PracticeTypeDTO>>> getAllPracticeTypes() {
        logger.info("GET /api/admin/vocabulary/practice-types - Fetching all practice types");
        
        List<PracticeType> practiceTypes = vocabularyService.getAllPracticeTypes();
        List<PracticeTypeDTO> dtos = practiceTypes.stream()
                .map(vocabularyService::convertPracticeTypeToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách loại bài tập thành công", dtos));
    }

    /**
     * Get a specific practice type by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get practice type by ID", description = "Returns a specific practice type")
    public ResponseEntity<ApiResponse<PracticeTypeDTO>> getPracticeTypeById(@PathVariable Long id) {
        logger.info("GET /api/admin/vocabulary/practice-types/{} - Fetching practice type", id);
        
        try {
            PracticeType practiceType = vocabularyService.getPracticeTypeById(id);
            PracticeTypeDTO dto = vocabularyService.convertPracticeTypeToDTO(practiceType);
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin loại bài tập thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Practice type not found: {}", id);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Create a new practice type.
     * Requirements: 15.2
     */
    @PostMapping
    @Operation(summary = "Create a new practice type", description = "Creates a new practice type with code, name, and description")
    public ResponseEntity<ApiResponse<PracticeTypeDTO>> createPracticeType(
            @Valid @RequestBody CreatePracticeTypeRequest request) {
        logger.info("POST /api/admin/vocabulary/practice-types - Creating practice type: {}", request.getCode());
        
        try {
            PracticeType practiceType = vocabularyService.createPracticeType(request);
            PracticeTypeDTO dto = vocabularyService.convertPracticeTypeToDTO(practiceType);
            return ResponseEntity.ok(ApiResponse.success("Tạo loại bài tập thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create practice type: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update an existing practice type.
     * Requirements: 15.2
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a practice type", description = "Updates name and description of an existing practice type")
    public ResponseEntity<ApiResponse<PracticeTypeDTO>> updatePracticeType(
            @PathVariable Long id,
            @Valid @RequestBody CreatePracticeTypeRequest request) {
        logger.info("PUT /api/admin/vocabulary/practice-types/{} - Updating practice type", id);
        
        try {
            PracticeType practiceType = vocabularyService.updatePracticeType(id, request);
            PracticeTypeDTO dto = vocabularyService.convertPracticeTypeToDTO(practiceType);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật loại bài tập thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to update practice type {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Toggle practice type active status.
     * Requirements: 15.3
     */
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "Toggle practice type status", description = "Toggles the isActive status of a practice type")
    public ResponseEntity<ApiResponse<PracticeTypeDTO>> togglePracticeTypeStatus(@PathVariable Long id) {
        logger.info("PATCH /api/admin/vocabulary/practice-types/{}/toggle - Toggling status", id);
        
        try {
            PracticeType practiceType = vocabularyService.togglePracticeTypeStatus(id);
            PracticeTypeDTO dto = vocabularyService.convertPracticeTypeToDTO(practiceType);
            String message = practiceType.getIsActive() ? "Kích hoạt loại bài tập thành công" : "Vô hiệu hóa loại bài tập thành công";
            return ResponseEntity.ok(ApiResponse.success(message, dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to toggle practice type {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
