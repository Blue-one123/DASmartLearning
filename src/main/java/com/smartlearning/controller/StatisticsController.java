package com.smartlearning.controller;

import com.smartlearning.config.CacheConfig;
import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.QuestionStatisticsDTO;
import com.smartlearning.dto.StudentStatisticsDTO;
import com.smartlearning.dto.TopicStatisticsDTO;
import com.smartlearning.service.QuestionStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for Question Statistics API
 * Requirements: 8.2, 8.3, 8.4
 * 
 * Provides endpoints for viewing question statistics, topic statistics,
 * and student-specific statistics. All endpoints are cached with 5-minute TTL.
 */
@RestController
@RequestMapping("/statistics")
@PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
@Validated
@Tag(name = "Statistics", description = "APIs for viewing question and student statistics")
public class StatisticsController {

    private final QuestionStatisticsService questionStatisticsService;

    @Autowired
    public StatisticsController(QuestionStatisticsService questionStatisticsService) {
        this.questionStatisticsService = questionStatisticsService;
    }

    /**
     * Get all question statistics
     * GET /api/statistics/questions
     * Requirements: 8.2
     * 
     * Returns statistics for all questions including total attempts,
     * correct/incorrect counts, and incorrect percentage.
     * Results are cached for 5 minutes.
     */
    @Operation(
            summary = "Get all question statistics",
            description = "Retrieve statistics for all questions including total attempts, " +
                    "correct/incorrect counts, and incorrect percentage. Results are cached for 5 minutes."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Statistics retrieved successfully"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized - Invalid or missing JWT token"
            )
    })
    @GetMapping("/questions")
    @Cacheable(value = CacheConfig.ALL_QUESTION_STATISTICS_CACHE, key = "'all'")
    public ResponseEntity<ApiResponse<List<QuestionStatisticsDTO>>> getAllQuestionStatistics() {
        List<QuestionStatisticsDTO> statistics = questionStatisticsService.getAllQuestionStatistics();
        return ResponseEntity.ok(ApiResponse.success(
            "Lấy thống kê tất cả câu hỏi thành công", 
            statistics
        ));
    }

    /**
     * Get statistics for a specific question
     * GET /api/statistics/questions/{id}
     * Requirements: 8.2
     * 
     * Returns detailed statistics for a single question including
     * total attempts, correct/incorrect counts, and incorrect percentage.
     * Results are cached for 5 minutes.
     * 
     * @param id The question ID
     */
    @GetMapping("/questions/{id}")
    @Cacheable(value = CacheConfig.QUESTION_STATISTICS_CACHE, key = "#id")
    public ResponseEntity<ApiResponse<QuestionStatisticsDTO>> getQuestionStatistics(
            @PathVariable @NotNull @Positive(message = "ID câu hỏi phải là số dương") Long id) {
        
        QuestionStatisticsDTO statistics = questionStatisticsService.getQuestionStatistics(id);
        return ResponseEntity.ok(ApiResponse.success(
            "Lấy thống kê câu hỏi thành công", 
            statistics
        ));
    }

    /**
     * Get aggregated statistics for a topic
     * GET /api/statistics/topics/{topicId}
     * Requirements: 8.3
     * 
     * Returns aggregated statistics for all questions in a topic including
     * total questions, total attempts, average incorrect percentage,
     * and individual question statistics.
     * Results are cached for 5 minutes.
     * 
     * @param topicId The topic ID
     */
    @GetMapping("/topics/{topicId}")
    @Cacheable(value = CacheConfig.TOPIC_STATISTICS_CACHE, key = "#topicId")
    public ResponseEntity<ApiResponse<TopicStatisticsDTO>> getTopicStatistics(
            @PathVariable @NotNull @Positive(message = "ID chủ đề phải là số dương") Long topicId) {
        
        TopicStatisticsDTO statistics = questionStatisticsService.getTopicStatistics(topicId);
        return ResponseEntity.ok(ApiResponse.success(
            "Lấy thống kê chủ đề thành công", 
            statistics
        ));
    }

    /**
     * Get statistics for a specific student
     * GET /api/statistics/students/{studentId}
     * Requirements: 8.4
     * 
     * Returns statistics for a specific student including total questions answered,
     * correct/incorrect counts, correct percentage, and list of incorrectly
     * answered questions with details.
     * Results are cached for 5 minutes.
     * 
     * @param studentId The student ID
     */
    @GetMapping("/students/{studentId}")
    @Cacheable(value = CacheConfig.STUDENT_STATISTICS_CACHE, key = "#studentId")
    public ResponseEntity<ApiResponse<StudentStatisticsDTO>> getStudentStatistics(
            @PathVariable @NotNull @Positive(message = "ID học sinh phải là số dương") Long studentId) {
        
        StudentStatisticsDTO statistics = questionStatisticsService.getStudentStatistics(studentId);
        return ResponseEntity.ok(ApiResponse.success(
            "Lấy thống kê học sinh thành công", 
            statistics
        ));
    }

    /**
     * Get most missed questions (highest incorrect percentage)
     * GET /api/statistics/questions/most-missed
     * Requirements: 8.2
     * 
     * Returns questions with the highest incorrect percentage,
     * useful for identifying knowledge gaps.
     * 
     * @param limit Maximum number of questions to return (default: 10)
     */
    @GetMapping("/questions/most-missed")
    public ResponseEntity<ApiResponse<List<QuestionStatisticsDTO>>> getMostMissedQuestions(
            @RequestParam(defaultValue = "10") int limit) {
        
        // Limit to max 100 results
        if (limit > 100) {
            limit = 100;
        }
        
        List<QuestionStatisticsDTO> statistics = questionStatisticsService.getMostMissedQuestions(limit);
        return ResponseEntity.ok(ApiResponse.success(
            "Lấy danh sách câu hỏi sai nhiều nhất thành công", 
            statistics
        ));
    }
}
