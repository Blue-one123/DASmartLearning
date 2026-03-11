package com.smartlearning.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "question_options")
public class QuestionOption {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content; // Nội dung đáp án
    
    @Column(nullable = false)
    private Boolean isCorrect = false; // Đáp án đúng hay sai
    
    private String imageUrl; // Hình ảnh cho đáp án (nếu có)
    
    @Column(name = "option_order")
    private Integer order; // Thứ tự hiển thị (A, B, C, D)
    
    @Column(columnDefinition = "TEXT")
    private String explanation; // Giải thích tại sao đáp án này đúng/sai

    // Constructors
    public QuestionOption() {
    }

    public QuestionOption(Long id, Question question, String content, Boolean isCorrect, 
                          String imageUrl, Integer order, String explanation) {
        this.id = id;
        this.question = question;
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

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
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
