package com.smartlearning.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "student_answers")
public class StudentAnswer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "submission_id", nullable = false)
    private TestSubmission submission;
    
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption;
    
    @Column(columnDefinition = "TEXT")
    private String answerText;
    
    @Column(columnDefinition = "TEXT")
    private String finalAnswer;
    
    @Column(nullable = false)
    private Boolean isCorrect = false;
    
    private Integer pointsEarned;
    
    // Solution similarity score (0-100%) for short answer questions
    private Integer solutionScore;
    
    @Column(columnDefinition = "TEXT")
    private String feedback;
    
    public StudentAnswer() {
    }
    
    public StudentAnswer(Long id, TestSubmission submission, Question question, 
                        QuestionOption selectedOption, String answerText, Boolean isCorrect, 
                        Integer pointsEarned, String feedback) {
        this.id = id;
        this.submission = submission;
        this.question = question;
        this.selectedOption = selectedOption;
        this.answerText = answerText;
        this.isCorrect = isCorrect;
        this.pointsEarned = pointsEarned;
        this.feedback = feedback;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public TestSubmission getSubmission() {
        return submission;
    }
    
    public void setSubmission(TestSubmission submission) {
        this.submission = submission;
    }
    
    public Question getQuestion() {
        return question;
    }
    
    public void setQuestion(Question question) {
        this.question = question;
    }
    
    public Long getSelectedOptionId() {
        return selectedOption != null ? selectedOption.getId() : null;
    }
    
    public void setSelectedOptionId(Long selectedOptionId) {
        // This method is kept for backward compatibility
        // The actual option should be set via setSelectedOption
        // If only ID is available, the caller should load the option first
    }
    
    public QuestionOption getSelectedOption() {
        return selectedOption;
    }
    
    public void setSelectedOption(QuestionOption selectedOption) {
        this.selectedOption = selectedOption;
    }
    
    public String getAnswerText() {
        return answerText;
    }
    
    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
    
    public String getFinalAnswer() {
        return finalAnswer;
    }
    
    public void setFinalAnswer(String finalAnswer) {
        this.finalAnswer = finalAnswer;
    }
    
    public Boolean getIsCorrect() {
        return isCorrect;
    }
    
    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
    
    public Integer getPointsEarned() {
        return pointsEarned;
    }
    
    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
    
    public Integer getSolutionScore() {
        return solutionScore;
    }
    
    public void setSolutionScore(Integer solutionScore) {
        this.solutionScore = solutionScore;
    }
    
    public String getFeedback() {
        return feedback;
    }
    
    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }
    
    @Override
    public String toString() {
        return "StudentAnswer{" +
                "id=" + id +
                ", isCorrect=" + isCorrect +
                ", pointsEarned=" + pointsEarned +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StudentAnswer that = (StudentAnswer) o;
        // If both have id, compare by id
        if (id != null && that.id != null) {
            return Objects.equals(id, that.id);
        }
        // For new entities, compare by question id only
        // This ensures uniqueness per question within a submission's Set
        if (question != null && that.question != null) {
            return Objects.equals(question.getId(), that.question.getId());
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        // Use question id for hash to ensure uniqueness per question in a submission
        if (question != null && question.getId() != null) {
            return Objects.hash(question.getId());
        }
        // Fallback to id if available
        if (id != null) {
            return Objects.hash(id);
        }
        // Last resort - use system identity hash
        return System.identityHashCode(this);
    }
}
