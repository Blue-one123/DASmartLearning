package com.smartlearning.exception;

import java.util.List;
import java.util.Map;

/**
 * Exception thrown when there are not enough questions to generate a test
 * Requirements: 9.3
 */
public class InsufficientQuestionsException extends RuntimeException {
    
    private final int requested;
    private final int available;
    private final Map<String, Integer> availableByDifficulty;
    private final Map<String, Integer> availableByCognitiveLevel;
    private final List<String> suggestions;
    
    public InsufficientQuestionsException(String message) {
        super(message);
        this.requested = 0;
        this.available = 0;
        this.availableByDifficulty = null;
        this.availableByCognitiveLevel = null;
        this.suggestions = null;
    }
    
    public InsufficientQuestionsException(int requested, int available, 
            Map<String, Integer> availableByDifficulty,
            Map<String, Integer> availableByCognitiveLevel,
            List<String> suggestions) {
        super(String.format("Không đủ câu hỏi để tạo đề. Yêu cầu: %d, Có sẵn: %d", requested, available));
        this.requested = requested;
        this.available = available;
        this.availableByDifficulty = availableByDifficulty;
        this.availableByCognitiveLevel = availableByCognitiveLevel;
        this.suggestions = suggestions;
    }
    
    public int getRequested() {
        return requested;
    }
    
    public int getAvailable() {
        return available;
    }
    
    public Map<String, Integer> getAvailableByDifficulty() {
        return availableByDifficulty;
    }
    
    public Map<String, Integer> getAvailableByCognitiveLevel() {
        return availableByCognitiveLevel;
    }
    
    public List<String> getSuggestions() {
        return suggestions;
    }
}
