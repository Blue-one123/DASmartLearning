package com.smartlearning.controller;

import com.smartlearning.dto.AIGenerateRequest;
import com.smartlearning.dto.ApiResponse;
import com.smartlearning.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@PreAuthorize("hasAnyRole('TEACHER', 'STUDENT', 'SUPER_ADMIN')")
public class AIController {
    
    @Autowired
    private AIService aiService;
    
    /**
     * Check if AI is configured and available
     * GET /ai/status
     */
    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        boolean configured = aiService.isConfigured();
        Map<String, Object> providers = aiService.getAvailableProviders();
        providers.put("configured", configured);
        return ResponseEntity.ok(ApiResponse.success(
            configured ? "AI đã sẵn sàng" : "AI chưa được cấu hình",
            providers
        ));
    }
    
    /**
     * Get available AI providers
     * GET /ai/providers
     */
    @GetMapping("/providers")
    public ResponseEntity<?> getProviders() {
        return ResponseEntity.ok(ApiResponse.success("Danh sách AI providers", aiService.getAvailableProviders()));
    }
    
    /**
     * Generate questions using AI
     * POST /ai/generate-questions
     */
    @PostMapping("/generate-questions")
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<?> generateQuestions(@RequestBody AIGenerateRequest request) {
        try {
            List<Map<String, Object>> questions = aiService.generateQuestions(request);
            return ResponseEntity.ok(ApiResponse.success(
                "Đã tạo " + questions.size() + " câu hỏi thành công",
                questions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Lỗi khi tạo câu hỏi: " + e.getMessage()));
        }
    }
    
    /**
     * Chat with AI assistant
     * POST /ai/chat
     */
    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            String provider = request.get("provider"); // optional: "gemini" or "openai"
            
            if (message == null || message.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Tin nhắn không được để trống"));
            }
            
            String response = aiService.chat(message, provider);
            return ResponseEntity.ok(ApiResponse.success("Thành công", Map.of("response", response)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }
}
