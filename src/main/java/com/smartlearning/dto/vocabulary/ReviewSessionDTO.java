package com.smartlearning.dto.vocabulary;

import com.smartlearning.entity.PracticeSession;
import com.smartlearning.entity.SessionStatus;
import com.smartlearning.entity.SessionType;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for review session data.
 */
public class ReviewSessionDTO {

    private Long id;
    private Long userId;
    private SessionType sessionType;
    private SessionStatus status;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer wrongAnswers;
    private Double score;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private List<PracticeQuestionDTO> questions;

    // Constructors
    public ReviewSessionDTO() {}

    public ReviewSessionDTO(Long id, Long userId, SessionType sessionType, SessionStatus status,
                            Integer totalQuestions, Integer correctAnswers, Integer wrongAnswers,
                            Double score, LocalDateTime startedAt, LocalDateTime completedAt) {
        this.id = id;
        this.userId = userId;
        this.sessionType = sessionType;
        this.status = status;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.score = score;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    /**
     * Create DTO from entity.
     */
    public static ReviewSessionDTO fromEntity(PracticeSession session) {
        ReviewSessionDTO dto = new ReviewSessionDTO();
        dto.setId(session.getId());
        dto.setUserId(session.getUser() != null ? session.getUser().getId() : null);
        dto.setSessionType(session.getSessionType());
        dto.setStatus(session.getStatus());
        dto.setTotalQuestions(session.getTotalQuestions());
        dto.setCorrectAnswers(session.getCorrectAnswers());
        dto.setWrongAnswers(session.getWrongAnswers());
        dto.setScore(session.getScore());
        dto.setStartedAt(session.getStartedAt());
        dto.setCompletedAt(session.getCompletedAt());
        return dto;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public SessionType getSessionType() { return sessionType; }
    public void setSessionType(SessionType sessionType) { this.sessionType = sessionType; }

    public SessionStatus getStatus() { return status; }
    public void setStatus(SessionStatus status) { this.status = status; }

    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }

    public Integer getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(Integer correctAnswers) { this.correctAnswers = correctAnswers; }

    public Integer getWrongAnswers() { return wrongAnswers; }
    public void setWrongAnswers(Integer wrongAnswers) { this.wrongAnswers = wrongAnswers; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public List<PracticeQuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<PracticeQuestionDTO> questions) { this.questions = questions; }
}
