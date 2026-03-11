package com.smartlearning.dto.vocabulary;

/**
 * DTO for multiple choice option.
 */
public class OptionDTO {

    private String id;
    private String value;
    private Boolean isCorrect;  // Only included in response after answer submission

    // Constructors
    public OptionDTO() {}

    public OptionDTO(String id, String value) {
        this.id = id;
        this.value = value;
    }

    public OptionDTO(String id, String value, Boolean isCorrect) {
        this.id = id;
        this.value = value;
        this.isCorrect = isCorrect;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
}
