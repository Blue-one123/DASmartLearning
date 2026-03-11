package com.smartlearning.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {
    
    // Gemini Configuration
    @Value("${ai.gemini.api-key:}")
    private String geminiApiKey;
    
    @Value("${ai.gemini.model:gemini-2.0-flash-exp}")
    private String geminiModel;
    
    @Value("${ai.gemini.enabled:true}")
    private boolean geminiEnabled;
    
    // OpenAI Configuration
    @Value("${ai.openai.api-key:}")
    private String openAIApiKey;
    
    @Value("${ai.openai.model:gpt-3.5-turbo}")
    private String openAIModel;
    
    @Value("${ai.openai.enabled:true}")
    private boolean openAIEnabled;
    
    // Default provider: "gemini" or "openai"
    @Value("${ai.default-provider:gemini}")
    private String defaultProvider;
    
    // Gemini getters
    public String getGeminiApiKey() {
        return geminiApiKey;
    }
    
    public String getGeminiModel() {
        return geminiModel;
    }
    
    public boolean isGeminiEnabled() {
        return geminiEnabled;
    }
    
    public boolean isGeminiConfigured() {
        return geminiEnabled && geminiApiKey != null && !geminiApiKey.isEmpty() 
            && !geminiApiKey.equals("YOUR_GEMINI_API_KEY_HERE");
    }
    
    // OpenAI getters
    public String getOpenAIApiKey() {
        return openAIApiKey;
    }
    
    public String getOpenAIModel() {
        return openAIModel;
    }
    
    public boolean isOpenAIEnabled() {
        return openAIEnabled;
    }
    
    public boolean isOpenAIConfigured() {
        return openAIEnabled && openAIApiKey != null && !openAIApiKey.isEmpty() 
            && !openAIApiKey.equals("YOUR_OPENAI_API_KEY_HERE");
    }
    
    // General
    public String getDefaultProvider() {
        return defaultProvider;
    }
    
    public boolean isConfigured() {
        return isGeminiConfigured() || isOpenAIConfigured();
    }
}
