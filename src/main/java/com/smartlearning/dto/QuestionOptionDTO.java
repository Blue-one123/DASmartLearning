package com.smartlearning.dto;

public class QuestionOptionDTO {
    
    private Long id;
    private String content;
    private Boolean isCorrect;
    private String imageUrl;
    private Integer order;
    private String explanation;

    // Constructors
    public QuestionOptionDTO() {
    }

    public QuestionOptionDTO(Long id, String content, Boolean isCorrect, String imageUrl, 
                            Integer order, String explanation) {
        this.id = id;
        this.content = content;
        this.isCorrect = isCorrect;
        this.imageUrl = imageUrl;
        this.order = order;
        this.explanation = explanation;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
