package com.smartlearning.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlearning.config.AIConfig;
import com.smartlearning.dto.AIGenerateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AIService {
    
    private static final Logger logger = LoggerFactory.getLogger(AIService.class);
    
    // Gemini API URL - using v1 stable API
    private static final String GEMINI_API_BASE = "https://generativelanguage.googleapis.com/v1/models/";
    
    // OpenAI API URL
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    // Fallback Gemini models to try (updated for v1 API)
    private static final String[] GEMINI_MODELS = {
        "gemini-2.0-flash",
        "gemini-1.5-flash",
        "gemini-1.5-pro"
    };
    
    @Autowired
    private AIConfig aiConfig;
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public AIService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);
        factory.setReadTimeout(90000);
        this.restTemplate = new RestTemplate(factory);
    }
    
    public boolean isConfigured() {
        return aiConfig.isConfigured();
    }
    
    public Map<String, Object> getAvailableProviders() {
        Map<String, Object> providers = new HashMap<>();
        providers.put("gemini", aiConfig.isGeminiConfigured());
        providers.put("openai", aiConfig.isOpenAIConfigured());
        providers.put("defaultProvider", aiConfig.getDefaultProvider());
        return providers;
    }
    
    public List<Map<String, Object>> generateQuestions(AIGenerateRequest request) throws Exception {
        if (!aiConfig.isConfigured()) {
            throw new RuntimeException("AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.");
        }
        
        String prompt = buildPrompt(request);
        String provider = request.getAiProvider() != null ? request.getAiProvider() : aiConfig.getDefaultProvider();
        
        String response = null;
        Exception lastError = null;
        
        // Try primary provider first
        if ("openai".equalsIgnoreCase(provider) && aiConfig.isOpenAIConfigured()) {
            try {
                response = callOpenAIAPI(prompt);
            } catch (Exception e) {
                logger.warn("OpenAI failed, trying Gemini as fallback: {}", e.getMessage());
                lastError = e;
                // Fallback to Gemini
                if (aiConfig.isGeminiConfigured()) {
                    try {
                        response = callGeminiAPI(prompt);
                    } catch (Exception e2) {
                        lastError = e2;
                    }
                }
            }
        } else if ("gemini".equalsIgnoreCase(provider) && aiConfig.isGeminiConfigured()) {
            try {
                response = callGeminiAPI(prompt);
            } catch (Exception e) {
                logger.warn("Gemini failed, trying OpenAI as fallback: {}", e.getMessage());
                lastError = e;
                // Fallback to OpenAI
                if (aiConfig.isOpenAIConfigured()) {
                    try {
                        response = callOpenAIAPI(prompt);
                    } catch (Exception e2) {
                        lastError = e2;
                    }
                }
            }
        } else if (aiConfig.isGeminiConfigured()) {
            try {
                response = callGeminiAPI(prompt);
            } catch (Exception e) {
                lastError = e;
            }
        } else if (aiConfig.isOpenAIConfigured()) {
            try {
                response = callOpenAIAPI(prompt);
            } catch (Exception e) {
                lastError = e;
            }
        }
        
        if (response == null) {
            if (lastError != null) {
                throw lastError;
            }
            throw new RuntimeException("Không có AI provider nào được cấu hình.");
        }
        
        return parseResponse(response);
    }
    
    public String chat(String message, String provider) throws Exception {
        if (!aiConfig.isConfigured()) {
            throw new RuntimeException("AI chưa được cấu hình. Vui lòng liên hệ quản trị viên.");
        }
        
        String systemPrompt = "Bạn là một trợ lý giáo dục thông minh, giúp giáo viên tạo câu hỏi, " +
                "phân tích học sinh, và hỗ trợ giảng dạy. Trả lời ngắn gọn, hữu ích bằng tiếng Việt.";
        
        String selectedProvider = provider != null ? provider : aiConfig.getDefaultProvider();
        
        if ("openai".equalsIgnoreCase(selectedProvider) && aiConfig.isOpenAIConfigured()) {
            return callOpenAIChat(systemPrompt, message);
        } else {
            return callGeminiAPI(systemPrompt + "\n\nUser: " + message);
        }
    }


    private String buildPrompt(AIGenerateRequest request) {
        Map<String, String> difficultyMap = Map.of(
            "EASY", "dễ, phù hợp với học sinh mới học",
            "MEDIUM", "trung bình, yêu cầu hiểu bài",
            "HARD", "khó, yêu cầu tư duy và vận dụng"
        );
        
        Map<String, String> cognitiveLevelMap = Map.of(
            "REMEMBER", "nhận biết (ghi nhớ kiến thức cơ bản)",
            "UNDERSTAND", "thông hiểu (hiểu và giải thích được)",
            "APPLY", "vận dụng (áp dụng vào bài tập)",
            "ANALYZE", "vận dụng cao (phân tích, tổng hợp)"
        );
        
        String typeInstruction;
        if ("MULTIPLE_CHOICE".equals(request.getQuestionType())) {
            typeInstruction = """
                Mỗi câu hỏi có 4 đáp án A, B, C, D với 1 đáp án đúng.
                JSON format:
                [
                  {
                    "content": "Nội dung câu hỏi",
                    "options": ["Đáp án A", "Đáp án B", "Đáp án C", "Đáp án D"],
                    "correctAnswerIndex": 0,
                    "explanation": "Giải thích tại sao đáp án đúng"
                  }
                ]""";
        } else {
            typeInstruction = """
                Câu hỏi tự luận ngắn với đáp số cụ thể.
                JSON format:
                [
                  {
                    "content": "Nội dung câu hỏi",
                    "expectedAnswer": "Đáp số ngắn gọn",
                    "correctAnswer": "Lời giải chi tiết",
                    "explanation": "Giải thích cách làm"
                  }
                ]""";
        }
        
        String contextInfo = "";
        if (request.getDocumentContent() != null && !request.getDocumentContent().isEmpty()) {
            String docContent = request.getDocumentContent();
            if (docContent.length() > 4000) {
                docContent = docContent.substring(0, 4000);
            }
            contextInfo = "\nDỰA TRÊN TÀI LIỆU SAU:\n---\n" + docContent + "\n---\nHãy tạo câu hỏi dựa trên nội dung tài liệu trên.";
        }
        
        String questionTypeVi = "MULTIPLE_CHOICE".equals(request.getQuestionType()) ? "trắc nghiệm" : "tự luận";
        String difficultyVi = difficultyMap.getOrDefault(request.getDifficulty(), "trung bình");
        String cognitiveVi = cognitiveLevelMap.getOrDefault(request.getCognitiveLevel(), "nhận biết");
        String topicText = (request.getTopic() != null && !request.getTopic().isEmpty()) 
            ? request.getTopic() : "Tự xác định từ tài liệu";
        
        return String.format("""
            Bạn là một giáo viên chuyên nghiệp. Hãy tạo %d câu hỏi %s với các yêu cầu:
            
            - Môn học: %s
            - Chủ đề: %s
            - Độ khó: %s
            - Mức nhận thức: %s
            %s
            
            %s
            
            CHỈ TRẢ VỀ JSON, KHÔNG CÓ TEXT KHÁC.""",
            request.getCount(),
            questionTypeVi,
            request.getSubject() != null ? request.getSubject() : "Toán",
            topicText,
            difficultyVi,
            cognitiveVi,
            contextInfo,
            typeInstruction
        );
    }
    
    // ==================== OpenAI API ====================
    
    private String callOpenAIAPI(String prompt) throws Exception {
        logger.info("Calling OpenAI API...");
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getOpenAIModel());
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 4096);
        
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", "Bạn là một giáo viên chuyên nghiệp, tạo câu hỏi chất lượng cao."));
        messages.add(Map.of("role", "user", "content", prompt));
        requestBody.put("messages", messages);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiConfig.getOpenAIApiKey());
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(OPENAI_API_URL, HttpMethod.POST, entity, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            
            String text = root.path("choices").get(0).path("message").path("content").asText();
            logger.info("OpenAI API response received, length: {}", text.length());
            return text;
            
        } catch (HttpClientErrorException e) {
            int statusCode = e.getStatusCode().value();
            String responseBody = e.getResponseBodyAsString();
            logger.error("OpenAI API error: {} - {}", statusCode, responseBody);
            
            String errorMessage = extractOpenAIError(responseBody);
            
            if (statusCode == 401) {
                throw new RuntimeException("OpenAI API key không hợp lệ.");
            } else if (statusCode == 429) {
                // Check if it's quota exceeded
                if (errorMessage.contains("insufficient_quota") || errorMessage.contains("exceeded your current quota")) {
                    throw new RuntimeException("OpenAI API hết quota. Vui lòng nạp tiền vào tài khoản OpenAI hoặc chuyển sang dùng Gemini.");
                }
                throw new RuntimeException("OpenAI API đang bị giới hạn tốc độ. Vui lòng đợi vài giây và thử lại.");
            } else if (statusCode == 400) {
                throw new RuntimeException("Yêu cầu không hợp lệ: " + errorMessage);
            }
            
            throw new RuntimeException("Lỗi OpenAI API: " + errorMessage);
        }
    }
    
    private String callOpenAIChat(String systemPrompt, String userMessage) throws Exception {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getOpenAIModel());
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 2048);
        
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", userMessage));
        requestBody.put("messages", messages);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiConfig.getOpenAIApiKey());
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<String> response = restTemplate.exchange(OPENAI_API_URL, HttpMethod.POST, entity, String.class);
        JsonNode root = objectMapper.readTree(response.getBody());
        
        return root.path("choices").get(0).path("message").path("content").asText();
    }
    
    private String extractOpenAIError(String responseBody) {
        try {
            JsonNode errorNode = objectMapper.readTree(responseBody);
            if (errorNode.has("error") && errorNode.get("error").has("message")) {
                return errorNode.get("error").get("message").asText();
            }
        } catch (Exception e) {
            // ignore
        }
        return responseBody;
    }

    
    // ==================== Gemini API ====================
    
    private String callGeminiAPI(String prompt) throws Exception {
        Exception lastError = null;
        
        // Try multiple models
        for (String model : GEMINI_MODELS) {
            try {
                String result = callGeminiWithModel(prompt, model);
                if (result != null) {
                    return result;
                }
            } catch (Exception e) {
                logger.warn("Gemini model {} failed: {}", model, e.getMessage());
                lastError = e;
                // If it's a quota error, don't try other models
                if (e.getMessage() != null && e.getMessage().contains("quota")) {
                    throw e;
                }
            }
        }
        
        if (lastError != null) {
            throw lastError;
        }
        throw new RuntimeException("Không thể kết nối đến Gemini API.");
    }
    
    private String callGeminiWithModel(String prompt, String model) throws Exception {
        String url = GEMINI_API_BASE + model + ":generateContent?key=" + aiConfig.getGeminiApiKey();
        
        logger.info("Calling Gemini API with model: {}", model);
        
        Map<String, Object> requestBody = new HashMap<>();
        List<Map<String, Object>> contents = new ArrayList<>();
        Map<String, Object> content = new HashMap<>();
        List<Map<String, String>> parts = new ArrayList<>();
        parts.add(Map.of("text", prompt));
        content.put("parts", parts);
        contents.add(content);
        requestBody.put("contents", contents);
        
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.7);
        generationConfig.put("maxOutputTokens", 4096);
        requestBody.put("generationConfig", generationConfig);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        
        int maxRetries = 2;
        int retryDelay = 3000;
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
                JsonNode root = objectMapper.readTree(response.getBody());
                
                if (root.has("error")) {
                    String errorMsg = root.path("error").path("message").asText();
                    throw new RuntimeException("Gemini API lỗi: " + errorMsg);
                }
                
                JsonNode candidates = root.path("candidates");
                if (candidates.isEmpty() || candidates.get(0) == null) {
                    throw new RuntimeException("Không nhận được phản hồi từ Gemini");
                }
                
                String text = candidates.get(0).path("content").path("parts").get(0).path("text").asText();
                logger.info("Gemini API ({}) response received, length: {}", model, text.length());
                return text;
                
            } catch (HttpClientErrorException e) {
                int statusCode = e.getStatusCode().value();
                String responseBody = e.getResponseBodyAsString();
                logger.error("Gemini API error (model: {}, attempt {}): {} - {}", model, attempt, statusCode, responseBody);
                
                String errorMessage = extractGeminiError(responseBody);
                
                // Rate limit - wait and retry
                if (statusCode == 429) {
                    if (errorMessage.contains("quota") || errorMessage.contains("exceeded")) {
                        throw new RuntimeException("Gemini API đã hết quota miễn phí. Vui lòng đợi 1 phút hoặc tạo API key mới tại https://aistudio.google.com/app/apikey");
                    }
                    if (attempt < maxRetries) {
                        Thread.sleep(retryDelay * attempt);
                        continue;
                    }
                    throw new RuntimeException("Gemini API đang bị giới hạn. Vui lòng đợi 30 giây và thử lại.");
                } else if (statusCode == 403) {
                    throw new RuntimeException("Gemini API key không hợp lệ hoặc đã bị vô hiệu hóa.");
                } else if (statusCode == 404) {
                    // Model not found - try next model
                    throw new RuntimeException("Model " + model + " không khả dụng");
                }
                
                throw new RuntimeException("Lỗi Gemini API: " + errorMessage);
            } catch (ResourceAccessException e) {
                if (attempt < maxRetries) {
                    Thread.sleep(retryDelay * attempt);
                    continue;
                }
                throw new RuntimeException("Không thể kết nối đến Gemini API.");
            }
        }
        
        return null;
    }
    
    private String extractGeminiError(String responseBody) {
        try {
            JsonNode errorNode = objectMapper.readTree(responseBody);
            if (errorNode.has("error") && errorNode.get("error").has("message")) {
                return errorNode.get("error").get("message").asText();
            }
        } catch (Exception e) {
            // ignore
        }
        return responseBody;
    }
    
    // ==================== Response Parsing ====================
    
    private List<Map<String, Object>> parseResponse(String content) throws Exception {
        String jsonStr = content.trim();
        
        if (jsonStr.startsWith("```json")) {
            jsonStr = jsonStr.replaceFirst("```json\\n?", "").replaceFirst("\\n?```$", "");
        } else if (jsonStr.startsWith("```")) {
            jsonStr = jsonStr.replaceFirst("```\\n?", "").replaceFirst("\\n?```$", "");
        }
        
        int startIdx = jsonStr.indexOf('[');
        int endIdx = jsonStr.lastIndexOf(']');
        if (startIdx != -1 && endIdx != -1) {
            jsonStr = jsonStr.substring(startIdx, endIdx + 1);
        }
        
        try {
            return objectMapper.readValue(jsonStr, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
        } catch (Exception e) {
            logger.error("Failed to parse AI response: {}", jsonStr);
            throw new RuntimeException("Không thể phân tích kết quả từ AI. Vui lòng thử lại.");
        }
    }
}
