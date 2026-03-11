package com.smartlearning.dto;

public class AIGenerateRequest {
    private String subject;
    private String topic;
    private String difficulty;
    private String cognitiveLevel;
    private String questionType;
    private Integer count;
    private String documentContent;
    private String aiProvider; // "gemini" or "openai"
    
    public AIGenerateRequest() {}
    
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    
    public String getCognitiveLevel() { return cognitiveLevel; }
    public void setCognitiveLevel(String cognitiveLevel) { this.cognitiveLevel = cognitiveLevel; }
    
    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }
    
    public Integer getCount() { return count != null ? count : 5; }
    public void setCount(Integer count) { this.count = count; }
    
    public String getDocumentContent() { return documentContent; }
    public void setDocumentContent(String documentContent) { this.documentContent = documentContent; }
    
    public String getAiProvider() { return aiProvider; }
    public void setAiProvider(String aiProvider) { this.aiProvider = aiProvider; }
}
