package com.smartlearning.dto.vocabulary;

/**
 * DTO for matching question pairs.
 */
public class MatchingPairDTO {

    private String leftId;
    private String leftValue;
    private String rightId;
    private String rightValue;

    // Constructors
    public MatchingPairDTO() {}

    public MatchingPairDTO(String leftId, String leftValue, String rightId, String rightValue) {
        this.leftId = leftId;
        this.leftValue = leftValue;
        this.rightId = rightId;
        this.rightValue = rightValue;
    }

    // Getters and Setters
    public String getLeftId() { return leftId; }
    public void setLeftId(String leftId) { this.leftId = leftId; }

    public String getLeftValue() { return leftValue; }
    public void setLeftValue(String leftValue) { this.leftValue = leftValue; }

    public String getRightId() { return rightId; }
    public void setRightId(String rightId) { this.rightId = rightId; }

    public String getRightValue() { return rightValue; }
    public void setRightValue(String rightValue) { this.rightValue = rightValue; }
}
