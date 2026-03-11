package com.smartlearning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class QuestionOptionRequest {
    
    @NotBlank(message = "Nội dung đáp án không được để trống")
    private String content;
    
    @NotNull(message = "Trạng thái đúng/sai không được để trống")
    private Boolean isCorrect;
    
    private String imageUrl;
    
    private Integer order;
    
    private String explanation;

    // Constructors
    public QuestionOptionRequest() {
    }

    public QuestionOptionRequest(String content, Boolean isCorrect, String imageUrl, 
                                Integer order, String explanation) {
        this.content = content;
        this.isCorrect = isCorrect;
        this.imageUrl = imageUrl;
        this.order = order;
        this.explanation = explanation;
    }

    // Getters and Setters
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
