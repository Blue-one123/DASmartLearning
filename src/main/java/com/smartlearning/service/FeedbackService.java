package com.smartlearning.service;

import com.smartlearning.dto.MCQFeedbackDTO;
import com.smartlearning.dto.MCQGradingRequest;
import com.smartlearning.dto.ShortAnswerFeedbackDTO;
import com.smartlearning.dto.ShortAnswerFeedbackDTO.KeyPointFeedback;
import com.smartlearning.entity.DetailedAnswer;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.StudentAnswer;
import com.smartlearning.entity.TestSubmission;
import com.smartlearning.entity.TestSubmission.SubmissionStatus;
import com.smartlearning.exception.FeedbackAccessDeniedException;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.QuestionRepository;
import com.smartlearning.repository.TestSubmissionRepository;
import com.smartlearning.service.AutoGradingService.AutoGradingResult;
import com.smartlearning.service.AutoGradingService.KeyPointMatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for providing detailed feedback to students after test submission
 * Requirements: 6.4, 6.5, 7.2, 7.3
 * 
 * This service:
 * - Provides detailed feedback for MCQ questions
 * - Provides detailed feedback for Short Answer questions
 * - Checks access permission - only allows access after test submission
 */
@Service
@Transactional(readOnly = true)
public class FeedbackService {
    
    private static final Logger logger = LoggerFactory.getLogger(FeedbackService.class);
    
    private final GradingService gradingService;
    private final AutoGradingService autoGradingService;
    private final QuestionRepository questionRepository;
    private final TestSubmissionRepository testSubmissionRepository;
    
    public FeedbackService(GradingService gradingService,
                          AutoGradingService autoGradingService,
                          QuestionRepository questionRepository,
                          TestSubmissionRepository testSubmissionRepository) {
        this.gradingService = gradingService;
        this.autoGradingService = autoGradingService;
        this.questionRepository = questionRepository;
        this.testSubmissionRepository = testSubmissionRepository;
    }

    
    /**
     * Get detailed feedback for MCQ question for a student
     * Requirements: 6.4, 6.5
     * 
     * This method provides detailed explanation including:
     * - Why the correct answer is correct
     * - Why each incorrect answer is wrong
     * - Images and formulas in the explanation
     * 
     * @param studentId The student ID
     * @param questionId The question ID
     * @param selectedOptionId The option selected by the student
     * @return MCQFeedbackDTO with detailed explanations
     * @throws FeedbackAccessDeniedException if student hasn't submitted the test
     */
    public MCQFeedbackDTO getDetailedFeedbackForStudentMCQ(Long studentId, Long questionId, Long selectedOptionId) {
        logger.debug("Getting MCQ feedback for student {} on question {}", studentId, questionId);
        
        // Check access permission
        checkAccessPermission(studentId, questionId);
        
        // Create grading request
        MCQGradingRequest request = new MCQGradingRequest();
        request.setQuestionId(questionId);
        request.setSelectedOptionId(selectedOptionId);
        
        // Get detailed feedback from GradingService
        MCQFeedbackDTO feedback = gradingService.getDetailedFeedback(request);
        
        logger.debug("Generated MCQ feedback for student {} on question {}: correct={}", 
                studentId, questionId, feedback.isCorrect());
        
        return feedback;
    }
    
    /**
     * Get detailed feedback for MCQ question with multiple selections
     * Requirements: 6.4, 6.5
     * 
     * @param studentId The student ID
     * @param questionId The question ID
     * @param selectedOptionIds List of option IDs selected by the student
     * @return MCQFeedbackDTO with detailed explanations
     * @throws FeedbackAccessDeniedException if student hasn't submitted the test
     */
    public MCQFeedbackDTO getDetailedFeedbackForStudentMCQ(Long studentId, Long questionId, 
                                                           List<Long> selectedOptionIds) {
        logger.debug("Getting MCQ feedback for student {} on question {} with {} selections", 
                studentId, questionId, selectedOptionIds != null ? selectedOptionIds.size() : 0);
        
        // Check access permission
        checkAccessPermission(studentId, questionId);
        
        // Create grading request
        MCQGradingRequest request = new MCQGradingRequest();
        request.setQuestionId(questionId);
        request.setSelectedOptionIds(selectedOptionIds);
        
        // Get detailed feedback from GradingService
        MCQFeedbackDTO feedback = gradingService.getDetailedFeedback(request);
        
        logger.debug("Generated MCQ feedback for student {} on question {}: correct={}", 
                studentId, questionId, feedback.isCorrect());
        
        return feedback;
    }
    
    /**
     * Get detailed feedback for Short Answer question for a student
     * Requirements: 7.2, 7.3
     * 
     * This method provides detailed explanation including:
     * - Key points analysis
     * - Reasoning steps
     * - Examples and formulas
     * - Scoring rubric
     * 
     * @param studentId The student ID
     * @param questionId The question ID
     * @param studentAnswer The student's answer text
     * @return ShortAnswerFeedbackDTO with detailed explanations
     * @throws FeedbackAccessDeniedException if student hasn't submitted the test
     */
    public ShortAnswerFeedbackDTO getDetailedFeedbackForStudentShortAnswer(Long studentId, Long questionId, 
                                                                           String studentAnswer) {
        logger.debug("Getting Short Answer feedback for student {} on question {}", studentId, questionId);
        
        // Check access permission
        checkAccessPermission(studentId, questionId);
        
        // Fetch question
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        // Validate question type
        if (question.getType() != Question.QuestionType.SHORT_ANSWER) {
            throw new IllegalArgumentException("Câu hỏi không phải dạng tự luận ngắn");
        }
        
        // Get auto-grading result for key points analysis
        AutoGradingResult gradingResult = autoGradingService.autoGradeShortAnswer(questionId, studentAnswer);
        
        // Build feedback DTO
        ShortAnswerFeedbackDTO feedback = new ShortAnswerFeedbackDTO();
        feedback.setQuestionId(questionId);
        feedback.setQuestionContent(question.getContent());
        feedback.setStudentAnswer(studentAnswer);
        feedback.setModelAnswer(question.getCorrectAnswer());
        feedback.setPointsEarned(gradingResult.getPointsEarned());
        feedback.setMaxPoints(gradingResult.getMaxPoints());
        feedback.setMatchPercentage(gradingResult.getMatchPercentage());
        feedback.setTotalKeyPoints(gradingResult.getTotalKeyPoints());
        feedback.setMatchedKeyPointsCount(gradingResult.getMatchedKeyPointsCount());
        
        // Convert key point matches to feedback format
        List<KeyPointFeedback> keyPointsFeedback = new ArrayList<>();
        if (gradingResult.getKeyPointMatches() != null) {
            for (KeyPointMatch match : gradingResult.getKeyPointMatches()) {
                keyPointsFeedback.add(new KeyPointFeedback(
                        match.getKeyPointContent(),
                        match.isMatched(),
                        match.getMatchScore(),
                        match.getMatchedKeywords(),
                        match.getUnmatchedKeywords()
                ));
            }
        }
        feedback.setKeyPointsFeedback(keyPointsFeedback);
        
        // Add detailed explanation from DetailedAnswer entity
        DetailedAnswer detailedAnswer = question.getDetailedAnswer();
        if (detailedAnswer != null) {
            feedback.setCorrectExplanation(detailedAnswer.getCorrectExplanation());
            feedback.setReasoningSteps(detailedAnswer.getReasoningSteps());
            feedback.setExamples(detailedAnswer.getExamples());
            feedback.setFormulas(detailedAnswer.getFormulas());
            feedback.setImageUrl(detailedAnswer.getImageUrl());
            feedback.setScoringRubric(detailedAnswer.getScoringRubric());
        } else {
            // Fallback to question's explanation field
            feedback.setCorrectExplanation(question.getExplanation());
        }
        
        logger.debug("Generated Short Answer feedback for student {} on question {}: points={}/{}", 
                studentId, questionId, feedback.getPointsEarned(), feedback.getMaxPoints());
        
        return feedback;
    }

    
    /**
     * Check if student has permission to access feedback for a question
     * Requirements: 6.5, 7.2
     * 
     * A student can only access feedback after they have submitted their test.
     * This prevents students from seeing answers before completing the test.
     * 
     * @param studentId The student ID
     * @param questionId The question ID
     * @throws FeedbackAccessDeniedException if student doesn't have permission
     */
    public void checkAccessPermission(Long studentId, Long questionId) {
        logger.debug("Checking feedback access permission for student {} on question {}", studentId, questionId);
        
        if (studentId == null) {
            throw new FeedbackAccessDeniedException(0L, questionId, "ID học sinh không được null");
        }
        
        if (questionId == null) {
            throw new FeedbackAccessDeniedException(studentId, 0L, "ID câu hỏi không được null");
        }
        
        // Check if the student has answered this question in any submitted test
        boolean hasAnswered = testSubmissionRepository.hasStudentAnsweredQuestion(studentId, questionId);
        
        if (!hasAnswered) {
            throw new FeedbackAccessDeniedException(studentId, questionId, 
                    "Học sinh chưa nộp bài kiểm tra chứa câu hỏi này");
        }
        
        logger.debug("Access permission granted for student {} on question {}", studentId, questionId);
    }
    
    /**
     * Check if student has permission to access feedback for a specific test
     * Requirements: 6.5
     * 
     * @param studentId The student ID
     * @param testId The test ID
     * @return true if student has submitted the test
     */
    public boolean checkAccessPermissionForTest(Long studentId, Long testId) {
        logger.debug("Checking feedback access permission for student {} on test {}", studentId, testId);
        
        if (studentId == null || testId == null) {
            return false;
        }
        
        return testSubmissionRepository.hasStudentSubmittedTest(studentId, testId);
    }
    
    /**
     * Get all feedback for a completed test submission
     * Requirements: 6.5
     * 
     * This method provides feedback for all questions in a submitted test.
     * 
     * @param submissionId The test submission ID
     * @param studentId The student ID (for verification)
     * @return List of feedback objects (MCQ or Short Answer)
     * @throws FeedbackAccessDeniedException if student doesn't have permission
     */
    public List<Object> getAllFeedbackForSubmission(Long submissionId, Long studentId) {
        logger.debug("Getting all feedback for submission {} by student {}", submissionId, studentId);
        
        // Find the submission
        TestSubmission submission = testSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new FeedbackAccessDeniedException(studentId, 0L, 
                        "Không tìm thấy bài nộp với ID: " + submissionId));
        
        // Verify the submission belongs to the student
        if (!submission.getStudent().getId().equals(studentId)) {
            throw new FeedbackAccessDeniedException(studentId, 0L, 
                    "Bài nộp không thuộc về học sinh này");
        }
        
        // Check if submission is completed (SUBMITTED or GRADED)
        if (submission.getStatus() == SubmissionStatus.IN_PROGRESS) {
            throw new FeedbackAccessDeniedException(studentId, submission.getTest().getId());
        }
        
        // Get feedback for each answer
        List<Object> feedbackList = new ArrayList<>();
        
        for (StudentAnswer answer : submission.getAnswers()) {
            Question question = answer.getQuestion();
            
            try {
                if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE ||
                    question.getType() == Question.QuestionType.TRUE_FALSE) {
                    // MCQ feedback
                    Long selectedOptionId = answer.getSelectedOption() != null ? 
                            answer.getSelectedOption().getId() : null;
                    
                    if (selectedOptionId != null) {
                        MCQGradingRequest request = new MCQGradingRequest();
                        request.setQuestionId(question.getId());
                        request.setSelectedOptionId(selectedOptionId);
                        
                        MCQFeedbackDTO mcqFeedback = gradingService.getDetailedFeedback(request);
                        feedbackList.add(mcqFeedback);
                    }
                } else if (question.getType() == Question.QuestionType.SHORT_ANSWER) {
                    // Short Answer feedback
                    String studentAnswerText = answer.getAnswerText();
                    
                    ShortAnswerFeedbackDTO saFeedback = buildShortAnswerFeedback(
                            question, studentAnswerText);
                    feedbackList.add(saFeedback);
                }
            } catch (Exception e) {
                logger.warn("Failed to generate feedback for question {}: {}", 
                        question.getId(), e.getMessage());
            }
        }
        
        logger.debug("Generated {} feedback items for submission {}", feedbackList.size(), submissionId);
        
        return feedbackList;
    }
    
    /**
     * Build Short Answer feedback without access check (internal use)
     */
    private ShortAnswerFeedbackDTO buildShortAnswerFeedback(Question question, String studentAnswer) {
        // Get auto-grading result
        AutoGradingResult gradingResult = autoGradingService.autoGradeShortAnswer(
                question.getId(), studentAnswer);
        
        ShortAnswerFeedbackDTO feedback = new ShortAnswerFeedbackDTO();
        feedback.setQuestionId(question.getId());
        feedback.setQuestionContent(question.getContent());
        feedback.setStudentAnswer(studentAnswer);
        feedback.setModelAnswer(question.getCorrectAnswer());
        feedback.setPointsEarned(gradingResult.getPointsEarned());
        feedback.setMaxPoints(gradingResult.getMaxPoints());
        feedback.setMatchPercentage(gradingResult.getMatchPercentage());
        feedback.setTotalKeyPoints(gradingResult.getTotalKeyPoints());
        feedback.setMatchedKeyPointsCount(gradingResult.getMatchedKeyPointsCount());
        
        // Convert key point matches
        List<KeyPointFeedback> keyPointsFeedback = new ArrayList<>();
        if (gradingResult.getKeyPointMatches() != null) {
            for (KeyPointMatch match : gradingResult.getKeyPointMatches()) {
                keyPointsFeedback.add(new KeyPointFeedback(
                        match.getKeyPointContent(),
                        match.isMatched(),
                        match.getMatchScore(),
                        match.getMatchedKeywords(),
                        match.getUnmatchedKeywords()
                ));
            }
        }
        feedback.setKeyPointsFeedback(keyPointsFeedback);
        
        // Add detailed explanation
        DetailedAnswer detailedAnswer = question.getDetailedAnswer();
        if (detailedAnswer != null) {
            feedback.setCorrectExplanation(detailedAnswer.getCorrectExplanation());
            feedback.setReasoningSteps(detailedAnswer.getReasoningSteps());
            feedback.setExamples(detailedAnswer.getExamples());
            feedback.setFormulas(detailedAnswer.getFormulas());
            feedback.setImageUrl(detailedAnswer.getImageUrl());
            feedback.setScoringRubric(detailedAnswer.getScoringRubric());
        } else {
            feedback.setCorrectExplanation(question.getExplanation());
        }
        
        return feedback;
    }
    
    /**
     * Get feedback for a specific student answer in a submission
     * Requirements: 6.4, 7.2
     * 
     * @param submissionId The test submission ID
     * @param questionId The question ID
     * @param studentId The student ID (for verification)
     * @return Feedback object (MCQFeedbackDTO or ShortAnswerFeedbackDTO)
     */
    public Object getFeedbackForAnswer(Long submissionId, Long questionId, Long studentId) {
        logger.debug("Getting feedback for submission {} question {} by student {}", 
                submissionId, questionId, studentId);
        
        // Find the submission
        TestSubmission submission = testSubmissionRepository.findById(submissionId)
                .orElseThrow(() -> new FeedbackAccessDeniedException(studentId, questionId, 
                        "Không tìm thấy bài nộp với ID: " + submissionId));
        
        // Verify the submission belongs to the student
        if (!submission.getStudent().getId().equals(studentId)) {
            throw new FeedbackAccessDeniedException(studentId, questionId, 
                    "Bài nộp không thuộc về học sinh này");
        }
        
        // Check if submission is completed
        if (submission.getStatus() == SubmissionStatus.IN_PROGRESS) {
            throw new FeedbackAccessDeniedException(studentId, submission.getTest().getId());
        }
        
        // Find the specific answer
        Optional<StudentAnswer> answerOpt = submission.getAnswers().stream()
                .filter(a -> a.getQuestion().getId().equals(questionId))
                .findFirst();
        
        if (answerOpt.isEmpty()) {
            throw new FeedbackAccessDeniedException(studentId, questionId, 
                    "Không tìm thấy câu trả lời cho câu hỏi này trong bài nộp");
        }
        
        StudentAnswer answer = answerOpt.get();
        Question question = answer.getQuestion();
        
        if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE ||
            question.getType() == Question.QuestionType.TRUE_FALSE) {
            // MCQ feedback
            Long selectedOptionId = answer.getSelectedOption() != null ? 
                    answer.getSelectedOption().getId() : null;
            
            MCQGradingRequest request = new MCQGradingRequest();
            request.setQuestionId(questionId);
            request.setSelectedOptionId(selectedOptionId);
            
            return gradingService.getDetailedFeedback(request);
        } else if (question.getType() == Question.QuestionType.SHORT_ANSWER) {
            // Short Answer feedback
            return buildShortAnswerFeedback(question, answer.getAnswerText());
        }
        
        throw new IllegalArgumentException("Loại câu hỏi không được hỗ trợ: " + question.getType());
    }
}
