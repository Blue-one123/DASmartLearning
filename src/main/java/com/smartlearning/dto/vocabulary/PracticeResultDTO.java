package com.smartlearning.dto.vocabulary;

import java.util.List;

/**
 * Response DTO for practice session result.
 */
public class PracticeResultDTO {

    private Long sessionId;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer wrongAnswers;
    private Double score;
    private Integer totalTimeTaken;  // in seconds
    private List<QuestionResultDTO> questionResults;

    // Constructors
    public PracticeResultDTO() {}

    public PracticeResultDTO(Long sessionId, Integer totalQuestions, Integer correctAnswers,
                             Integer wrongAnswers, Double score) {
        this.sessionId = sessionId;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.score = score;
    }

    // Getters and Setters
    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }

    public Integer getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(Integer correctAnswers) { this.correctAnswers = correctAnswers; }

    public Integer getWrongAnswers() { return wrongAnswers; }
    public void setWrongAnswers(Integer wrongAnswers) { this.wrongAnswers = wrongAnswers; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Integer getTotalTimeTaken() { return totalTimeTaken; }
    public void setTotalTimeTaken(Integer totalTimeTaken) { this.totalTimeTaken = totalTimeTaken; }

    public List<QuestionResultDTO> getQuestionResults() { return questionResults; }
    public void setQuestionResults(List<QuestionResultDTO> questionResults) { this.questionResults = questionResults; }
}
