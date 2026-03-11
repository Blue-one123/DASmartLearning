package com.smartlearning.service;

import com.smartlearning.config.CacheConfig;
import com.smartlearning.dto.QuestionStatisticsDTO;
import com.smartlearning.dto.StudentStatisticsDTO;
import com.smartlearning.dto.StudentStatisticsDTO.IncorrectQuestionDTO;
import com.smartlearning.dto.TopicStatisticsDTO;
import com.smartlearning.entity.*;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing question statistics
 * Requirements: 8.1, 8.2, 8.3, 8.4, 8.5
 */
@Service
@Transactional
public class QuestionStatisticsService {

    @Autowired
    private QuestionStatisticsRepository questionStatisticsRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private StudentAnswerRepository studentAnswerRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TopicRepository topicRepository;

    /**
     * Record a student's answer and update statistics
     * Requirements: 8.1
     * 
     * Evicts related caches when statistics are updated to ensure
     * fresh data is returned on subsequent requests.
     * 
     * @param questionId The ID of the question answered
     * @param isCorrect Whether the answer was correct
     */
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.QUESTION_STATISTICS_CACHE, key = "#questionId"),
        @CacheEvict(value = CacheConfig.ALL_QUESTION_STATISTICS_CACHE, allEntries = true)
    })
    public void recordAnswer(Long questionId, boolean isCorrect) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException(questionId));

        // Get or create statistics for this question
        QuestionStatistics statistics = questionStatisticsRepository.findByQuestionId(questionId)
            .orElseGet(() -> {
                QuestionStatistics newStats = new QuestionStatistics();
                newStats.setQuestion(question);
                newStats.setTotalAttempts(0);
                newStats.setCorrectAttempts(0);
                newStats.setIncorrectAttempts(0);
                return newStats;
            });

        // Update statistics
        statistics.setTotalAttempts(statistics.getTotalAttempts() + 1);
        if (isCorrect) {
            statistics.setCorrectAttempts(statistics.getCorrectAttempts() + 1);
        } else {
            statistics.setIncorrectAttempts(statistics.getIncorrectAttempts() + 1);
        }

        // Calculate incorrect percentage
        statistics.setIncorrectPercentage(calculateIncorrectPercentage(
            statistics.getIncorrectAttempts(), 
            statistics.getTotalAttempts()
        ));

        // Update last attempt time
        statistics.setLastAttemptAt(LocalDateTime.now());

        // Save statistics
        questionStatisticsRepository.save(statistics);
    }


    /**
     * Update statistics for a question (real-time update)
     * Requirements: 8.5
     * 
     * Evicts related caches when statistics are updated to ensure
     * fresh data is returned on subsequent requests.
     * 
     * @param questionId The ID of the question to update
     */
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.QUESTION_STATISTICS_CACHE, key = "#questionId"),
        @CacheEvict(value = CacheConfig.ALL_QUESTION_STATISTICS_CACHE, allEntries = true)
    })
    public void updateStatistics(Long questionId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException(questionId));

        // Get or create statistics
        QuestionStatistics statistics = questionStatisticsRepository.findByQuestionId(questionId)
            .orElseGet(() -> {
                QuestionStatistics newStats = new QuestionStatistics();
                newStats.setQuestion(question);
                return newStats;
            });

        // Recalculate from student answers
        Long totalAttempts = studentAnswerRepository.countByQuestionId(questionId);
        Long correctAttempts = studentAnswerRepository.countCorrectByQuestionId(questionId);
        Long incorrectAttempts = studentAnswerRepository.countIncorrectByQuestionId(questionId);

        statistics.setTotalAttempts(totalAttempts != null ? totalAttempts.intValue() : 0);
        statistics.setCorrectAttempts(correctAttempts != null ? correctAttempts.intValue() : 0);
        statistics.setIncorrectAttempts(incorrectAttempts != null ? incorrectAttempts.intValue() : 0);

        // Calculate incorrect percentage
        statistics.setIncorrectPercentage(calculateIncorrectPercentage(
            statistics.getIncorrectAttempts(),
            statistics.getTotalAttempts()
        ));

        // Update timestamp
        statistics.setLastAttemptAt(LocalDateTime.now());

        questionStatisticsRepository.save(statistics);
    }

    /**
     * Calculate incorrect percentage
     * Requirements: 8.2
     * 
     * @param incorrectAttempts Number of incorrect attempts
     * @param totalAttempts Total number of attempts
     * @return Percentage of incorrect answers (0-100)
     */
    public Double calculateIncorrectPercentage(Integer incorrectAttempts, Integer totalAttempts) {
        if (totalAttempts == null || totalAttempts == 0) {
            return 0.0;
        }
        if (incorrectAttempts == null) {
            return 0.0;
        }
        return (incorrectAttempts.doubleValue() / totalAttempts.doubleValue()) * 100.0;
    }

    /**
     * Get statistics for a specific question
     * Requirements: 8.2
     * 
     * @param questionId The ID of the question
     * @return QuestionStatisticsDTO with statistics data
     */
    @Transactional(readOnly = true)
    public QuestionStatisticsDTO getQuestionStatistics(Long questionId) {
        // Verify question exists
        if (!questionRepository.existsById(questionId)) {
            throw new QuestionNotFoundException(questionId);
        }

        QuestionStatistics statistics = questionStatisticsRepository.findByQuestionId(questionId)
            .orElse(null);

        if (statistics == null) {
            // Return empty statistics if none exist
            QuestionStatisticsDTO dto = new QuestionStatisticsDTO();
            dto.setQuestionId(questionId);
            dto.setTotalAttempts(0);
            dto.setCorrectAttempts(0);
            dto.setIncorrectAttempts(0);
            dto.setIncorrectPercentage(0.0);
            return dto;
        }

        return convertToDTO(statistics);
    }

    /**
     * Get all question statistics
     * Requirements: 8.2
     * 
     * @return List of all question statistics
     */
    @Transactional(readOnly = true)
    public List<QuestionStatisticsDTO> getAllQuestionStatistics() {
        return questionStatisticsRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get most missed questions (highest incorrect percentage)
     * Requirements: 8.2
     * 
     * @param limit Maximum number of questions to return
     * @return List of question statistics sorted by incorrect percentage
     */
    @Transactional(readOnly = true)
    public List<QuestionStatisticsDTO> getMostMissedQuestions(int limit) {
        return questionStatisticsRepository.findTopMostMissedQuestions(limit).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }


    /**
     * Get aggregated statistics for a topic
     * Requirements: 8.3
     * 
     * @param topicId The ID of the topic
     * @return TopicStatisticsDTO with aggregated statistics
     */
    @Transactional(readOnly = true)
    public TopicStatisticsDTO getTopicStatistics(Long topicId) {
        Topic topic = topicRepository.findById(topicId)
            .orElseThrow(() -> new IllegalArgumentException("Chủ đề không tồn tại: " + topicId));

        TopicStatisticsDTO dto = new TopicStatisticsDTO();
        dto.setTopicId(topicId);
        dto.setTopicName(topic.getName());
        dto.setSubjectId(topic.getSubject().getId());
        dto.setSubjectName(topic.getSubject().getName());

        // Get all statistics for questions in this topic
        List<QuestionStatistics> topicStats = questionStatisticsRepository.findByTopicId(topicId);
        dto.setTotalQuestions(topicStats.size());

        // Calculate aggregated values
        Long totalAttempts = questionStatisticsRepository.sumTotalAttemptsByTopicId(topicId);
        Long incorrectAttempts = questionStatisticsRepository.sumIncorrectAttemptsByTopicId(topicId);
        Double avgIncorrectPercentage = questionStatisticsRepository.averageIncorrectPercentageByTopicId(topicId);

        dto.setTotalAttempts(totalAttempts != null ? totalAttempts : 0L);
        dto.setIncorrectAttempts(incorrectAttempts != null ? incorrectAttempts : 0L);
        dto.setCorrectAttempts(dto.getTotalAttempts() - dto.getIncorrectAttempts());
        dto.setAverageIncorrectPercentage(avgIncorrectPercentage != null ? avgIncorrectPercentage : 0.0);

        // Include individual question statistics
        List<QuestionStatisticsDTO> questionStatsDTOs = topicStats.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        dto.setQuestionStatistics(questionStatsDTOs);

        return dto;
    }

    /**
     * Get statistics for a specific student
     * Requirements: 8.4
     * 
     * @param studentId The ID of the student
     * @return StudentStatisticsDTO with student's performance data
     */
    @Transactional(readOnly = true)
    public StudentStatisticsDTO getStudentStatistics(Long studentId) {
        Student student = studentRepository.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException("Học sinh không tồn tại: " + studentId));

        StudentStatisticsDTO dto = new StudentStatisticsDTO();
        dto.setStudentId(studentId);
        dto.setStudentName(student.getFullName());
        dto.setStudentCode(student.getStudentCode());

        // Get all answers by this student
        List<StudentAnswer> allAnswers = studentAnswerRepository.findByStudentId(studentId);
        
        int totalAnswered = allAnswers.size();
        int correctCount = (int) allAnswers.stream().filter(StudentAnswer::getIsCorrect).count();
        int incorrectCount = totalAnswered - correctCount;

        dto.setTotalQuestionsAnswered(totalAnswered);
        dto.setCorrectAnswers(correctCount);
        dto.setIncorrectAnswers(incorrectCount);
        dto.setCorrectPercentage(totalAnswered > 0 
            ? (correctCount * 100.0 / totalAnswered) 
            : 0.0);

        // Get incorrect questions with details
        List<StudentAnswer> incorrectAnswers = studentAnswerRepository.findIncorrectAnswersByStudentId(studentId);
        List<IncorrectQuestionDTO> incorrectQuestions = incorrectAnswers.stream()
            .map(this::convertToIncorrectQuestionDTO)
            .collect(Collectors.toList());
        dto.setIncorrectQuestions(incorrectQuestions);

        return dto;
    }

    /**
     * Get statistics for questions by difficulty level
     * 
     * @param difficulty The difficulty level
     * @return List of question statistics for that difficulty
     */
    @Transactional(readOnly = true)
    public List<QuestionStatisticsDTO> getStatisticsByDifficulty(Question.Difficulty difficulty) {
        return questionStatisticsRepository.findByDifficulty(difficulty).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get statistics for questions by cognitive level
     * 
     * @param cognitiveLevel The cognitive level
     * @return List of question statistics for that cognitive level
     */
    @Transactional(readOnly = true)
    public List<QuestionStatisticsDTO> getStatisticsByCognitiveLevel(Question.CognitiveLevel cognitiveLevel) {
        return questionStatisticsRepository.findByCognitiveLevel(cognitiveLevel).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Count questions with incorrect percentage above a threshold
     * 
     * @param threshold The threshold percentage (0-100)
     * @return Number of questions above the threshold
     */
    @Transactional(readOnly = true)
    public Long countQuestionsAboveIncorrectThreshold(Double threshold) {
        return questionStatisticsRepository.countQuestionsAboveIncorrectThreshold(threshold);
    }


    // ==================== Conversion Methods ====================

    /**
     * Convert QuestionStatistics entity to DTO
     */
    private QuestionStatisticsDTO convertToDTO(QuestionStatistics statistics) {
        QuestionStatisticsDTO dto = new QuestionStatisticsDTO();
        dto.setId(statistics.getId());
        dto.setQuestionId(statistics.getQuestion().getId());
        
        // Add question details
        Question question = statistics.getQuestion();
        String content = question.getContent();
        if (content != null && content.length() > 100) {
            dto.setQuestionContent(content.substring(0, 100) + "...");
        } else {
            dto.setQuestionContent(content);
        }
        dto.setSubjectName(question.getSubject() != null ? question.getSubject().getName() : null);
        dto.setTopicName(question.getTopic() != null ? question.getTopic().getName() : null);
        dto.setDifficulty(question.getDifficulty() != null ? question.getDifficulty().name() : null);
        
        dto.setTotalAttempts(statistics.getTotalAttempts());
        dto.setCorrectAttempts(statistics.getCorrectAttempts());
        dto.setIncorrectAttempts(statistics.getIncorrectAttempts());
        dto.setIncorrectPercentage(statistics.getIncorrectPercentage());
        dto.setLastAttemptAt(statistics.getLastAttemptAt());
        dto.setUpdatedAt(statistics.getUpdatedAt());
        return dto;
    }

    /**
     * Convert StudentAnswer to IncorrectQuestionDTO
     */
    private IncorrectQuestionDTO convertToIncorrectQuestionDTO(StudentAnswer answer) {
        Question question = answer.getQuestion();
        
        IncorrectQuestionDTO dto = new IncorrectQuestionDTO();
        dto.setQuestionId(question.getId());
        
        // Truncate content for preview
        String content = question.getContent();
        if (content != null && content.length() > 100) {
            dto.setQuestionContent(content.substring(0, 100) + "...");
        } else {
            dto.setQuestionContent(content);
        }
        
        dto.setSubjectName(question.getSubject() != null ? question.getSubject().getName() : null);
        dto.setTopicName(question.getTopic() != null ? question.getTopic().getName() : null);
        dto.setDifficulty(question.getDifficulty() != null ? question.getDifficulty().name() : null);
        
        // Get student's answer
        if (answer.getSelectedOption() != null) {
            dto.setStudentAnswer(answer.getSelectedOption().getContent());
        } else if (answer.getAnswerText() != null) {
            dto.setStudentAnswer(answer.getAnswerText());
        }
        
        // Get correct answer
        if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
            // Find correct option(s)
            String correctOptions = question.getOptions().stream()
                .filter(QuestionOption::getIsCorrect)
                .map(QuestionOption::getContent)
                .collect(Collectors.joining(", "));
            dto.setCorrectAnswer(correctOptions);
        } else {
            dto.setCorrectAnswer(question.getCorrectAnswer());
        }
        
        return dto;
    }
}
