package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.CreatePracticeTemplateRequest;
import com.smartlearning.dto.vocabulary.PracticeTemplateDTO;
import com.smartlearning.dto.vocabulary.UpdatePracticeTemplateRequest;
import com.smartlearning.entity.PracticeTemplate;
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
 * REST Controller for managing practice templates (Admin).
 * Implements Requirements: 16.1, 16.2
 */
@RestController
@RequestMapping("/admin/vocabulary/practice-templates")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
@Tag(name = "Admin - Practice Templates", description = "APIs for managing practice templates")
public class PracticeTemplateController {

    private static final Logger logger = LoggerFactory.getLogger(PracticeTemplateController.class);

    private final VocabularyService vocabularyService;

    @Autowired
    public PracticeTemplateController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /**
     * Get all practice templates.
     * Requirements: 16.1
     */
    @GetMapping
    @Operation(summary = "Get all practice templates", description = "Returns all practice templates")
    public ResponseEntity<ApiResponse<List<PracticeTemplateDTO>>> getAllPracticeTemplates() {
        logger.info("GET /api/admin/vocabulary/practice-templates - Fetching all practice templates");
        
        List<PracticeTemplate> templates = vocabularyService.getAllPracticeTemplates();
        List<PracticeTemplateDTO> dtos = templates.stream()
                .map(vocabularyService::convertPracticeTemplateToDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách mẫu bài tập thành công", dtos));
    }

    /**
     * Get a specific practice template by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get practice template by ID", description = "Returns a specific practice template")
    public ResponseEntity<ApiResponse<PracticeTemplateDTO>> getPracticeTemplateById(@PathVariable Long id) {
        logger.info("GET /api/admin/vocabulary/practice-templates/{} - Fetching practice template", id);
        
        try {
            PracticeTemplate template = vocabularyService.getPracticeTemplateById(id);
            PracticeTemplateDTO dto = vocabularyService.convertPracticeTemplateToDTO(template);
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin mẫu bài tập thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Practice template not found: {}", id);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Create a new practice template.
     * Requirements: 16.1, 16.2
     */
    @PostMapping
    @Operation(summary = "Create a new practice template", description = "Creates a new practice template with configuration")
    public ResponseEntity<ApiResponse<PracticeTemplateDTO>> createPracticeTemplate(
            @Valid @RequestBody CreatePracticeTemplateRequest request) {
        logger.info("POST /api/admin/vocabulary/practice-templates - Creating practice template for type: {} and level: {}", 
                request.getPracticeTypeId(), request.getLevelId());
        
        try {
            PracticeTemplate template = vocabularyService.createPracticeTemplate(request);
            PracticeTemplateDTO dto = vocabularyService.convertPracticeTemplateToDTO(template);
            return ResponseEntity.ok(ApiResponse.success("Tạo mẫu bài tập thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create practice template: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update an existing practice template.
     * Requirements: 16.2
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a practice template", description = "Updates an existing practice template")
    public ResponseEntity<ApiResponse<PracticeTemplateDTO>> updatePracticeTemplate(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePracticeTemplateRequest request) {
        logger.info("PUT /api/admin/vocabulary/practice-templates/{} - Updating practice template", id);
        
        try {
            PracticeTemplate template = vocabularyService.updatePracticeTemplate(id, request);
            PracticeTemplateDTO dto = vocabularyService.convertPracticeTemplateToDTO(template);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật mẫu bài tập thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to update practice template {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
