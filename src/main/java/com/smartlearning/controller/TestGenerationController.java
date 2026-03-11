package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.TestGenerationCriteriaDTO;
import com.smartlearning.dto.TestGenerationResultDTO;
import com.smartlearning.service.TestGenerationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
/**
 * Controller for Test Generation API
 * Requirements: 9.1, 9.2, 9.3
 */
@RestController
@RequestMapping("/test-generation")
@PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
@Validated
@Tag(name = "Test Generation", description = "APIs for automatic test generation based on criteria")
public class TestGenerationController {
    
    private final TestGenerationService testGenerationService;

    @Autowired
    public TestGenerationController(TestGenerationService testGenerationService) {
        this.testGenerationService = testGenerationService;
    }
    
    /**
     * Generate test automatically based on criteria
     * POST /api/test-generation/auto
     * Requirements: 9.1, 9.2, 9.3, 9.4, 9.5
     * 
     * This endpoint accepts test generation criteria and returns selected questions
     * that match the specified distribution requirements.
     * 
     * @param criteria Test generation criteria including subject, topics, 
     *                 difficulty distribution, and cognitive level distribution
     * @return TestGenerationResultDTO with selected questions and actual distributions
     */
    @Operation(
            summary = "Generate test automatically",
            description = "Automatically select questions based on specified criteria including subject, topics, " +
                    "difficulty distribution, and cognitive level distribution. Returns selected questions " +
                    "with actual distributions achieved."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Test generated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Insufficient questions matching criteria",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "error": {
                                        "code": "INSUFFICIENT_QUESTIONS",
                                        "message": "Không đủ câu hỏi phù hợp với tiêu chí. Cần 20 câu nhưng chỉ tìm thấy 15 câu.",
                                        "details": {
                                          "required": 20,
                                          "available": 15,
                                          "suggestions": ["Giảm số lượng câu hỏi", "Mở rộng tiêu chí lọc"]
                                        }
                                      }
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - Invalid or missing JWT token"
            )
    })
    @PostMapping("/auto")
    public ResponseEntity<ApiResponse<TestGenerationResultDTO>> generateTest(
            @Valid @RequestBody TestGenerationCriteriaDTO criteria) {
        
        TestGenerationResultDTO result = testGenerationService.generateTest(criteria);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(
                ApiResponse.success("Tạo đề tự động thành công", result));
        } else {
            // Return result with suggestions even if not fully successful
            return ResponseEntity.ok(
                ApiResponse.success(result.getMessage(), result));
        }
    }
    
    /**
     * Preview questions that match the criteria without creating a test
     * POST /api/test-generation/preview
     * Requirements: 9.1, 9.2, 9.3
     * 
     * This endpoint allows teachers to preview available questions and check
     * if there are sufficient questions before actually generating a test.
     * 
     * @param criteria Test generation criteria
     * @return TestGenerationResultDTO with availability information and suggestions
     */
    @PostMapping("/preview")
    public ResponseEntity<ApiResponse<TestGenerationResultDTO>> previewQuestions(
            @Valid @RequestBody TestGenerationCriteriaDTO criteria) {
        
        // Validate criteria first
        testGenerationService.validateCriteria(criteria);
        
        // Check if sufficient questions are available
        TestGenerationResultDTO result = testGenerationService.checkSufficientQuestions(criteria);
        
        String message = result.isSuccess() 
            ? "Đủ câu hỏi để tạo đề theo tiêu chí" 
            : "Không đủ câu hỏi để tạo đề";
        
        return ResponseEntity.ok(ApiResponse.success(message, result));
    }
}
