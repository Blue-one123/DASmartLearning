package com.smartlearning.dto.vocabulary;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * Request DTO for submitting an answer to a practice question.
 */
public class SubmitAnswerRequest {

    @NotNull(message = "ID câu hỏi không được để trống")
    private Long questionId;

    @NotBlank(message = "Câu trả lời không được để trống")
    private String answer;

    // For matching questions: map of leftId -> rightId
    private Map<String, String> matchingAnswers;

    // Time taken to answer (in seconds)
    private Integer timeTaken;

    // Constructors
    public SubmitAnswerRequest() {}

    public SubmitAnswerRequest(Long questionId, String answer) {
        this.questionId = questionId;
        this.answer = answer;
    }

    // Getters and Setters
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public Map<String, String> getMatchingAnswers() { return matchingAnswers; }
    public void setMatchingAnswers(Map<String, String> matchingAnswers) { this.matchingAnswers = matchingAnswers; }

    public Integer getTimeTaken() { return timeTaken; }
    public void setTimeTaken(Integer timeTaken) { this.timeTaken = timeTaken; }
}
