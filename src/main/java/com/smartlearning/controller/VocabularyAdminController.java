package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.vocabulary.*;
import com.smartlearning.entity.Vocabulary;
import com.smartlearning.entity.VocabularyStatus;
import com.smartlearning.service.VocabularyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST Controller for managing vocabulary entries (Admin).
 * Implements Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 4.1
 */
@RestController
@RequestMapping("/admin/vocabulary")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TEACHER')")
@Tag(name = "Admin - Vocabulary", description = "APIs for managing vocabulary entries")
public class VocabularyAdminController {

    private static final Logger logger = LoggerFactory.getLogger(VocabularyAdminController.class);

    private final VocabularyService vocabularyService;

    @Autowired
    public VocabularyAdminController(VocabularyService vocabularyService) {
        this.vocabularyService = vocabularyService;
    }

    /**
     * Get vocabularies with pagination and filtering.
     * Requirements: 3.5
     */
    @GetMapping
    @Operation(summary = "Get vocabularies", description = "Returns vocabularies with pagination and filtering")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getVocabularies(
            @RequestParam(required = false) Long levelId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) VocabularyStatus status,
            @RequestParam(required = false) Integer baseDifficulty,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        logger.info("GET /api/admin/vocabulary - Fetching vocabularies with filters");
        
        VocabularyFilterRequest filter = new VocabularyFilterRequest();
        filter.setLevelId(levelId);
        filter.setTopicId(topicId);
        filter.setStatus(status);
        filter.setBaseDifficulty(baseDifficulty);
        filter.setKeyword(keyword);
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Vocabulary> vocabularyPage = vocabularyService.getVocabularies(filter, pageable);
        List<VocabularyDTO> vocabularyDTOs = vocabularyPage.getContent().stream()
                .map(vocabularyService::convertVocabularyToDTO)
                .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("content", vocabularyDTOs);
        response.put("currentPage", vocabularyPage.getNumber());
        response.put("totalItems", vocabularyPage.getTotalElements());
        response.put("totalPages", vocabularyPage.getTotalPages());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách từ vựng thành công", response));
    }

    /**
     * Get a specific vocabulary by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get vocabulary by ID", description = "Returns a specific vocabulary entry")
    public ResponseEntity<ApiResponse<VocabularyDTO>> getVocabularyById(@PathVariable Long id) {
        logger.info("GET /api/admin/vocabulary/{} - Fetching vocabulary", id);
        
        try {
            Vocabulary vocabulary = vocabularyService.getVocabularyById(id);
            VocabularyDTO dto = vocabularyService.convertVocabularyToDTO(vocabulary);
            return ResponseEntity.ok(ApiResponse.success("Lấy thông tin từ vựng thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Vocabulary not found: {}", id);
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Create a new vocabulary entry.
     * Requirements: 3.1, 3.2, 3.3
     */
    @PostMapping
    @Operation(summary = "Create a new vocabulary", description = "Creates a new vocabulary entry with validation")
    public ResponseEntity<ApiResponse<VocabularyDTO>> createVocabulary(
            @Valid @RequestBody CreateVocabularyRequest request) {
        logger.info("POST /api/admin/vocabulary - Creating vocabulary: {}", request.getWord());
        
        try {
            Vocabulary vocabulary = vocabularyService.createVocabulary(request);
            VocabularyDTO dto = vocabularyService.convertVocabularyToDTO(vocabulary);
            return ResponseEntity.ok(ApiResponse.success("Tạo từ vựng thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to create vocabulary: {}", e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update an existing vocabulary entry.
     * Requirements: 3.1
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a vocabulary", description = "Updates an existing vocabulary entry")
    public ResponseEntity<ApiResponse<VocabularyDTO>> updateVocabulary(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVocabularyRequest request) {
        logger.info("PUT /api/admin/vocabulary/{} - Updating vocabulary", id);
        
        try {
            Vocabulary vocabulary = vocabularyService.updateVocabulary(id, request);
            VocabularyDTO dto = vocabularyService.convertVocabularyToDTO(vocabulary);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật từ vựng thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to update vocabulary {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Update vocabulary status following workflow.
     * Requirements: 3.4, 4.1
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update vocabulary status", description = "Updates vocabulary status following workflow: DRAFT→REVIEW→ACTIVE→ARCHIVED")
    public ResponseEntity<ApiResponse<VocabularyDTO>> updateVocabularyStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVocabularyStatusRequest request) {
        logger.info("PATCH /api/admin/vocabulary/{}/status - Updating status to: {}", id, request.getStatus());
        
        try {
            Vocabulary vocabulary = vocabularyService.updateVocabularyStatus(id, request.getStatus());
            VocabularyDTO dto = vocabularyService.convertVocabularyToDTO(vocabulary);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái từ vựng thành công", dto));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to update vocabulary {} status: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete a vocabulary entry.
     * Requirements: 3.1
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vocabulary", description = "Deletes a vocabulary entry permanently")
    public ResponseEntity<ApiResponse<Void>> deleteVocabulary(@PathVariable Long id) {
        logger.info("DELETE /api/admin/vocabulary/{} - Deleting vocabulary", id);
        
        try {
            vocabularyService.deleteVocabulary(id);
            return ResponseEntity.ok(ApiResponse.success("Xóa từ vựng thành công", null));
        } catch (IllegalArgumentException e) {
            logger.warn("Failed to delete vocabulary {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
