package com.smartlearning.dto.vocabulary;

/**
 * DTO for individual question result in a practice session.
 */
public class QuestionResultDTO {

    private Long questionId;
    private Long vocabularyId;
    private String word;
    private String meaningVi;
    private String questionType;
    private String userAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private Integer timeTaken;  // in seconds

    // Constructors
    public QuestionResultDTO() {}

    public QuestionResultDTO(Long questionId, Long vocabularyId, String word, String meaningVi,
                             String questionType, String userAnswer, String correctAnswer, 
                             Boolean isCorrect) {
        this.questionId = questionId;
        this.vocabularyId = vocabularyId;
        this.word = word;
        this.meaningVi = meaningVi;
        this.questionType = questionType;
        this.userAnswer = userAnswer;
        this.correctAnswer = correctAnswer;
        this.isCorrect = isCorrect;
    }

    // Getters and Setters
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public Long getVocabularyId() { return vocabularyId; }
    public void setVocabularyId(Long vocabularyId) { this.vocabularyId = vocabularyId; }

    public String getWord() { return word; }
    public void setWord(String word) { this.word = word; }

    public String getMeaningVi() { return meaningVi; }
    public void setMeaningVi(String meaningVi) { this.meaningVi = meaningVi; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public String getUserAnswer() { return userAnswer; }
    public void setUserAnswer(String userAnswer) { this.userAnswer = userAnswer; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }

    public Integer getTimeTaken() { return timeTaken; }
    public void setTimeTaken(Integer timeTaken) { this.timeTaken = timeTaken; }
}
