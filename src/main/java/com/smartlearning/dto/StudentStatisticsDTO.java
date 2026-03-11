package com.smartlearning.dto;

import java.util.List;

/**
 * DTO for student-specific statistics
 * Requirements: 8.4
 */
public class StudentStatisticsDTO {
    
    private Long studentId;
    private String studentName;
    private String studentCode;
    private Integer totalQuestionsAnswered;
    private Integer correctAnswers;
    private Integer incorrectAnswers;
    private Double correctPercentage;
    private List<IncorrectQuestionDTO> incorrectQuestions;

    // Constructors
    public StudentStatisticsDTO() {
    }

    public StudentStatisticsDTO(Long studentId, String studentName, String studentCode,
                                Integer totalQuestionsAnswered, Integer correctAnswers,
                                Integer incorrectAnswers, Double correctPercentage) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentCode = studentCode;
        this.totalQuestionsAnswered = totalQuestionsAnswered;
        this.correctAnswers = correctAnswers;
        this.incorrectAnswers = incorrectAnswers;
        this.correctPercentage = correctPercentage;
    }

    // Getters and Setters
    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public Integer getTotalQuestionsAnswered() {
        return totalQuestionsAnswered;
    }

    public void setTotalQuestionsAnswered(Integer totalQuestionsAnswered) {
        this.totalQuestionsAnswered = totalQuestionsAnswered;
    }

    public Integer getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(Integer correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public Integer getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public void setIncorrectAnswers(Integer incorrectAnswers) {
        this.incorrectAnswers = incorrectAnswers;
    }

    public Double getCorrectPercentage() {
        return correctPercentage;
    }

    public void setCorrectPercentage(Double correctPercentage) {
        this.correctPercentage = correctPercentage;
    }

    public List<IncorrectQuestionDTO> getIncorrectQuestions() {
        return incorrectQuestions;
    }

    public void setIncorrectQuestions(List<IncorrectQuestionDTO> incorrectQuestions) {
        this.incorrectQuestions = incorrectQuestions;
    }

    /**
     * Inner DTO for incorrect question details
     */
    public static class IncorrectQuestionDTO {
        private Long questionId;
        private String questionContent;
        private String subjectName;
        private String topicName;
        private String difficulty;
        private String studentAnswer;
        private String correctAnswer;

        public IncorrectQuestionDTO() {
        }

        public IncorrectQuestionDTO(Long questionId, String questionContent, String subjectName,
                                    String topicName, String difficulty, String studentAnswer,
                                    String correctAnswer) {
            this.questionId = questionId;
            this.questionContent = questionContent;
            this.subjectName = subjectName;
            this.topicName = topicName;
            this.difficulty = difficulty;
            this.studentAnswer = studentAnswer;
            this.correctAnswer = correctAnswer;
        }

        // Getters and Setters
        public Long getQuestionId() {
            return questionId;
        }

        public void setQuestionId(Long questionId) {
            this.questionId = questionId;
        }

        public String getQuestionContent() {
            return questionContent;
        }

        public void setQuestionContent(String questionContent) {
            this.questionContent = questionContent;
        }

        public String getSubjectName() {
            return subjectName;
        }

        public void setSubjectName(String subjectName) {
            this.subjectName = subjectName;
        }

        public String getTopicName() {
            return topicName;
        }

        public void setTopicName(String topicName) {
            this.topicName = topicName;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }

        public String getStudentAnswer() {
            return studentAnswer;
        }

        public void setStudentAnswer(String studentAnswer) {
            this.studentAnswer = studentAnswer;
        }

        public String getCorrectAnswer() {
            return correctAnswer;
        }

        public void setCorrectAnswer(String correctAnswer) {
            this.correctAnswer = correctAnswer;
        }
    }
}
