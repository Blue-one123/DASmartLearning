package com.smartlearning.controller;

import com.smartlearning.dto.*;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.Teacher;
import com.smartlearning.entity.User;
import com.smartlearning.repository.TeacherRepository;
import com.smartlearning.repository.UserRepository;
import com.smartlearning.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
/**
 * Controller for Question Management API
 * Requirements: 1.1, 2.1, 4.1, 4.3, 4.5, 5.1, 5.2, 5.3, 5.4, 5.5
 */
@RestController
@RequestMapping("/questions")
@PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
@Validated
@Tag(name = "Question Management", description = "APIs for managing questions in the question bank")
public class QuestionController {
    
    private final QuestionService questionService;
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;

    @Autowired
    public QuestionController(QuestionService questionService, UserRepository userRepository, TeacherRepository teacherRepository) {
        this.questionService = questionService;
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
    }
    
    /**
     * Create a new question (MCQ or Short Answer)
     * POST /api/questions
     * Requirements: 1.1, 2.1
     */
    @Operation(
            summary = "Create a new question",
            description = "Create a new multiple choice or short answer question with detailed answers. " +
                    "Supports images, cognitive levels, and difficulty settings."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Question created successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = QuestionResponseDTO.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "success": true,
                                      "message": "Tạo câu hỏi thành công",
                                      "data": {
                                        "id": 1,
                                        "content": "What is 2 + 2?",
                                        "type": "MULTIPLE_CHOICE",
                                        "difficulty": "EASY",
                                        "cognitiveLevel": "REMEMBER"
                                      }
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid input data",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "error": {
                                        "code": "VALIDATION_ERROR",
                                        "message": "Dữ liệu không hợp lệ",
                                        "details": [
                                          {
                                            "field": "correctAnswer",
                                            "message": "Phải có ít nhất một đáp án đúng"
                                          }
                                        ]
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
    @PostMapping
    public ResponseEntity<ApiResponse<QuestionResponseDTO>> createQuestion(
            @Parameter(description = "Question creation request with all required fields")
            @Valid @RequestBody CreateQuestionRequest request,
            Authentication authentication) {
        
        Long teacherId = getTeacherIdFromAuth(authentication);
        QuestionResponseDTO question;
        
        if (request.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
            question = questionService.createMCQQuestion(request, teacherId);
        } else if (request.getType() == Question.QuestionType.SHORT_ANSWER) {
            question = questionService.createShortAnswerQuestion(request, teacherId);
        } else {
            // For other types, use MCQ creation as default
            question = questionService.createMCQQuestion(request, teacherId);
        }
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo câu hỏi thành công", question));
    }

    
    /**
     * Get questions with pagination and filters
     * GET /api/questions
     * Requirements: 5.1, 5.2, 5.3, 5.4
     */
    @Operation(
            summary = "Get questions with filters",
            description = "Retrieve a paginated list of questions with optional filters for subject, topic, " +
                    "difficulty, cognitive level, and search text. Maximum page size is 100."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Questions retrieved successfully",
                    content = @Content(mediaType = "application/json")
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - Invalid or missing JWT token"
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<Page<QuestionListItemDTO>>> getQuestions(
            @Parameter(description = "Search text to filter questions by content")
            @RequestParam(required = false) String search,
            @Parameter(description = "Filter by subject ID")
            @RequestParam(required = false) Long subjectId,
            @Parameter(description = "Filter by topic ID")
            @RequestParam(required = false) Long topicId,
            @Parameter(description = "Filter by difficulty level (EASY, MEDIUM, HARD)")
            @RequestParam(required = false) Question.Difficulty difficulty,
            @Parameter(description = "Filter by cognitive level (REMEMBER, UNDERSTAND, APPLY, ANALYZE)")
            @RequestParam(required = false) Question.CognitiveLevel cognitiveLevel,
            @Parameter(description = "Filter by question type (MULTIPLE_CHOICE, SHORT_ANSWER)")
            @RequestParam(required = false) Question.QuestionType type,
            @Parameter(description = "Filter by creator ID (null = show all questions)")
            @RequestParam(required = false) Long creatorId,
            @Parameter(description = "Page number (0-indexed)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field (e.g., createdAt, difficulty)")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction (asc or desc)")
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {
        
        // Limit page size to max 100
        if (size > 100) {
            size = 100;
        }
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Pass creatorId (can be null to show all questions)
        // Teachers and admins can see all questions in the system
        Page<QuestionListItemDTO> questions = questionService.getQuestions(
                search, subjectId, topicId, difficulty, cognitiveLevel, type, creatorId, pageable);
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách câu hỏi thành công", questions));
    }
    
    /**
     * Get question by ID with full details
     * GET /api/questions/{id}
     * Requirements: 5.5
     */
    @Operation(
            summary = "Get question by ID",
            description = "Retrieve complete question details including all options, detailed answers, " +
                    "images, and metadata."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Question retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Question not found",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "error": {
                                        "code": "QUESTION_NOT_FOUND",
                                        "message": "Không tìm thấy câu hỏi với ID: 999"
                                      }
                                    }
                                    """)
                    )
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionResponseDTO>> getQuestionById(
            @Parameter(description = "Question ID", required = true, example = "1")
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long id) {
        
        QuestionResponseDTO question = questionService.getQuestionById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin câu hỏi thành công", question));
    }
    
    /**
     * Update an existing question
     * PUT /api/questions/{id}
     * Requirements: 4.1
     */
    @Operation(
            summary = "Update a question",
            description = "Update an existing question. Cannot update questions that have been used in completed tests."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Question updated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Cannot update - question is used in a test",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "error": {
                                        "code": "QUESTION_IN_USE",
                                        "message": "Không thể sửa câu hỏi đã được sử dụng trong bài kiểm tra"
                                      }
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Question not found"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionResponseDTO>> updateQuestion(
            @Parameter(description = "Question ID", required = true, example = "1")
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long id,
            @Parameter(description = "Updated question data")
            @Valid @RequestBody UpdateQuestionRequest request,
            Authentication authentication) {
        
        Long teacherId = getTeacherIdFromAuth(authentication);
        QuestionResponseDTO question = questionService.updateQuestion(id, request, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật câu hỏi thành công", question));
    }
    
    /**
     * Delete a question
     * DELETE /api/questions/{id}
     * Requirements: 4.3
     */
    @Operation(
            summary = "Delete a question",
            description = "Delete a question from the question bank. Cannot delete questions that have been used in tests."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Question deleted successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Cannot delete - question is used in a test",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(value = """
                                    {
                                      "success": false,
                                      "error": {
                                        "code": "QUESTION_IN_USE",
                                        "message": "Không thể xóa câu hỏi đã được sử dụng trong bài kiểm tra"
                                      }
                                    }
                                    """)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Question not found"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @Parameter(description = "Question ID", required = true, example = "1")
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long id,
            Authentication authentication) {
        
        Long teacherId = getTeacherIdFromAuth(authentication);
        questionService.deleteQuestion(id, teacherId);
        return ResponseEntity.ok(ApiResponse.success("Xóa câu hỏi thành công", null));
    }
    
    /**
     * Duplicate a question
     * POST /api/questions/{id}/duplicate
     * Requirements: 4.5
     */
    @Operation(
            summary = "Duplicate a question",
            description = "Create a copy of an existing question with identical content and metadata."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Question duplicated successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "Question not found"
            )
    })
    @PostMapping("/{id}/duplicate")
    public ResponseEntity<ApiResponse<QuestionResponseDTO>> duplicateQuestion(
            @Parameter(description = "Question ID to duplicate", required = true, example = "1")
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long id,
            Authentication authentication) {
        
        Long teacherId = getTeacherIdFromAuth(authentication);
        QuestionResponseDTO question = questionService.duplicateQuestion(id, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Nhân bản câu hỏi thành công", question));
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Get teacher ID from authentication context
     * For SUPER_ADMIN users, returns null (they can create questions without being a teacher)
     */
    private Long getTeacherIdFromAuth(Authentication authentication) {
        String username = authentication.getName();
        
        // Find user by username first
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        
        // If user is SUPER_ADMIN, return null (admin can create questions without being a teacher)
        if (user.getRole() == User.Role.SUPER_ADMIN) {
            return null;
        }
        
        // Check if user is a teacher
        Teacher teacher = teacherRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Teacher not found for user: " + username));
        
        return teacher.getId();
    }
}
