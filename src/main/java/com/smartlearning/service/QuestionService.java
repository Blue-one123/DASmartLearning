package com.smartlearning.service;

import com.smartlearning.dto.*;
import com.smartlearning.entity.*;
import com.smartlearning.exception.InvalidQuestionDataException;
import com.smartlearning.exception.QuestionInUseException;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuestionService {
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private TopicRepository topicRepository;
    
    @Autowired
    private TeacherRepository teacherRepository;
    
    @Autowired
    private DetailedAnswerRepository detailedAnswerRepository;
    
    @Autowired
    private com.smartlearning.util.QuestionSanitizer questionSanitizer;
    
    /**
     * Tạo câu hỏi trắc nghiệm với validation
     * Requirements: 1.1, 1.5
     */
    public QuestionResponseDTO createMCQQuestion(CreateQuestionRequest request, Long teacherId) {
        // Validate MCQ specific requirements
        validateMCQRequest(request);
        
        // Fetch related entities
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new InvalidQuestionDataException("Môn học không tồn tại"));
        
        Topic topic = null;
        if (request.getTopicId() != null) {
            topic = topicRepository.findById(request.getTopicId())
                .orElseThrow(() -> new InvalidQuestionDataException("Chủ đề không tồn tại"));
            
            // Validate topic belongs to subject
            if (!topic.getSubject().getId().equals(subject.getId())) {
                throw new InvalidQuestionDataException("Chủ đề không thuộc môn học được chọn");
            }
        }
        
        // Fetch teacher if teacherId is provided (null for admin users)
        Teacher teacher = null;
        if (teacherId != null) {
            teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new InvalidQuestionDataException("Giáo viên không tồn tại"));
        }
        
        // Create question entity
        Question question = new Question();
        question.setContent(questionSanitizer.sanitizeQuestionContent(request.getContent()));
        question.setType(request.getType());
        question.setSubject(subject);
        question.setTopic(topic);
        question.setDifficulty(request.getDifficulty());
        question.setCognitiveLevel(request.getCognitiveLevel());
        question.setGrade(request.getGrade());
        question.setImageUrl(request.getImageUrl());
        question.setAudioUrl(request.getAudioUrl());
        question.setPoints(request.getPoints());
        question.setIsMultiSelect(request.getIsMultiSelect());
        question.setIsUsedInTest(false);
        question.setCreatedBy(teacher);
        question.setExplanation(questionSanitizer.sanitizeExplanation(request.getExplanation()));
        question.setLastModified(LocalDateTime.now());
        
        // Create options
        if (request.getOptions() != null && !request.getOptions().isEmpty()) {
            for (QuestionOptionRequest optionReq : request.getOptions()) {
                QuestionOption option = new QuestionOption();
                option.setContent(questionSanitizer.sanitizeOptionContent(optionReq.getContent()));
                option.setIsCorrect(optionReq.getIsCorrect());
                option.setImageUrl(optionReq.getImageUrl());
                option.setOrder(optionReq.getOrder());
                option.setExplanation(questionSanitizer.sanitizeExplanation(optionReq.getExplanation()));
                option.setQuestion(question);
                question.getOptions().add(option);
            }
        }
        
        // Save question
        Question savedQuestion = questionRepository.save(question);
        
        return convertToResponseDTO(savedQuestion);
    }
    
    /**
     * Tạo câu hỏi tự luận ngắn với validation
     * Requirements: 2.1, 2.5
     */
    public QuestionResponseDTO createShortAnswerQuestion(CreateQuestionRequest request, Long teacherId) {
        // Validate Short Answer specific requirements
        validateShortAnswerRequest(request);
        
        // Fetch related entities
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new InvalidQuestionDataException("Môn học không tồn tại"));
        
        Topic topic = null;
        if (request.getTopicId() != null) {
            topic = topicRepository.findById(request.getTopicId())
                .orElseThrow(() -> new InvalidQuestionDataException("Chủ đề không tồn tại"));
            
            // Validate topic belongs to subject
            if (!topic.getSubject().getId().equals(subject.getId())) {
                throw new InvalidQuestionDataException("Chủ đề không thuộc môn học được chọn");
            }
        }
        
        // Fetch teacher if teacherId is provided (null for admin users)
        Teacher teacher = null;
        if (teacherId != null) {
            teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new InvalidQuestionDataException("Giáo viên không tồn tại"));
        }
        
        // Create question entity
        Question question = new Question();
        question.setContent(questionSanitizer.sanitizeQuestionContent(request.getContent()));
        question.setType(request.getType());
        question.setSubject(subject);
        question.setTopic(topic);
        question.setDifficulty(request.getDifficulty());
        question.setCognitiveLevel(request.getCognitiveLevel());
        question.setGrade(request.getGrade());
        question.setImageUrl(request.getImageUrl());
        question.setAudioUrl(request.getAudioUrl());
        question.setPoints(request.getPoints());
        question.setCorrectAnswer(questionSanitizer.sanitizeQuestionContent(request.getCorrectAnswer()));
        question.setExpectedAnswer(questionSanitizer.sanitizeQuestionContent(request.getExpectedAnswer()));
        question.setExplanation(questionSanitizer.sanitizeExplanation(request.getExplanation()));
        question.setIsUsedInTest(false);
        question.setCreatedBy(teacher);
        question.setLastModified(LocalDateTime.now());
        
        // Save question
        Question savedQuestion = questionRepository.save(question);
        
        return convertToResponseDTO(savedQuestion);
    }
    
    /**
     * Cập nhật câu hỏi với kiểm tra isUsedInTest
     * Requirements: 4.1, 4.2
     */
    public QuestionResponseDTO updateQuestion(Long questionId, UpdateQuestionRequest request, Long teacherId) {
        // Find existing question
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        // Check if question is used in test
        if (Boolean.TRUE.equals(question.getIsUsedInTest())) {
            throw new QuestionInUseException(questionId);
        }
        
        // Validate ownership (skip for admin users where teacherId is null)
        if (teacherId != null && question.getCreatedBy() != null && 
            !question.getCreatedBy().getId().equals(teacherId)) {
            throw new InvalidQuestionDataException("Bạn không có quyền sửa câu hỏi này");
        }
        
        // Validate based on question type
        if (request.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
            validateMCQRequest(request);
        } else if (request.getType() == Question.QuestionType.SHORT_ANSWER) {
            validateShortAnswerRequest(request);
        }
        
        // Fetch related entities
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new InvalidQuestionDataException("Môn học không tồn tại"));
        
        Topic topic = null;
        if (request.getTopicId() != null) {
            topic = topicRepository.findById(request.getTopicId())
                .orElseThrow(() -> new InvalidQuestionDataException("Chủ đề không tồn tại"));
            
            // Validate topic belongs to subject
            if (!topic.getSubject().getId().equals(subject.getId())) {
                throw new InvalidQuestionDataException("Chủ đề không thuộc môn học được chọn");
            }
        }
        
        // Update question fields
        question.setContent(questionSanitizer.sanitizeQuestionContent(request.getContent()));
        question.setType(request.getType());
        question.setSubject(subject);
        question.setTopic(topic);
        question.setDifficulty(request.getDifficulty());
        question.setCognitiveLevel(request.getCognitiveLevel());
        question.setGrade(request.getGrade());
        question.setImageUrl(request.getImageUrl());
        question.setAudioUrl(request.getAudioUrl());
        question.setPoints(request.getPoints());
        question.setExplanation(questionSanitizer.sanitizeExplanation(request.getExplanation()));
        question.setLastModified(LocalDateTime.now());
        
        // Update type-specific fields
        if (request.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
            question.setIsMultiSelect(request.getIsMultiSelect());
            
            // Clear existing options and add new ones
            question.getOptions().clear();
            if (request.getOptions() != null && !request.getOptions().isEmpty()) {
                for (QuestionOptionRequest optionReq : request.getOptions()) {
                    QuestionOption option = new QuestionOption();
                    option.setContent(questionSanitizer.sanitizeOptionContent(optionReq.getContent()));
                    option.setIsCorrect(optionReq.getIsCorrect());
                    option.setImageUrl(optionReq.getImageUrl());
                    option.setOrder(optionReq.getOrder());
                    option.setExplanation(questionSanitizer.sanitizeExplanation(optionReq.getExplanation()));
                    option.setQuestion(question);
                    question.getOptions().add(option);
                }
            }
        } else if (request.getType() == Question.QuestionType.SHORT_ANSWER) {
            question.setCorrectAnswer(questionSanitizer.sanitizeQuestionContent(request.getCorrectAnswer()));
            question.setExpectedAnswer(questionSanitizer.sanitizeQuestionContent(request.getExpectedAnswer()));
        }
        
        // Save updated question
        Question updatedQuestion = questionRepository.save(question);
        
        return convertToResponseDTO(updatedQuestion);
    }
    
    /**
     * Xóa câu hỏi với kiểm tra isUsedInTest
     * Requirements: 4.3, 4.4
     */
    public void deleteQuestion(Long questionId, Long teacherId) {
        // Find existing question
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        // Check if question is used in test
        if (Boolean.TRUE.equals(question.getIsUsedInTest())) {
            throw new QuestionInUseException(questionId);
        }
        
        // Validate ownership (skip for admin users where teacherId is null)
        if (teacherId != null && question.getCreatedBy() != null && 
            !question.getCreatedBy().getId().equals(teacherId)) {
            throw new InvalidQuestionDataException("Bạn không có quyền xóa câu hỏi này");
        }
        
        // Delete question (cascade will handle options and detailed answer)
        questionRepository.delete(question);
    }
    
    /**
     * Nhân bản câu hỏi
     * Requirements: 4.5
     */
    public QuestionResponseDTO duplicateQuestion(Long questionId, Long teacherId) {
        // Find existing question
        Question originalQuestion = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        // Validate ownership (skip for admin users where teacherId is null)
        if (teacherId != null && originalQuestion.getCreatedBy() != null && 
            !originalQuestion.getCreatedBy().getId().equals(teacherId)) {
            throw new InvalidQuestionDataException("Bạn không có quyền nhân bản câu hỏi này");
        }
        
        // Create new question with same content
        Question duplicatedQuestion = new Question();
        duplicatedQuestion.setContent(originalQuestion.getContent() + " (Bản sao)");
        duplicatedQuestion.setType(originalQuestion.getType());
        duplicatedQuestion.setSubject(originalQuestion.getSubject());
        duplicatedQuestion.setTopic(originalQuestion.getTopic());
        duplicatedQuestion.setDifficulty(originalQuestion.getDifficulty());
        duplicatedQuestion.setCognitiveLevel(originalQuestion.getCognitiveLevel());
        duplicatedQuestion.setGrade(originalQuestion.getGrade());
        duplicatedQuestion.setImageUrl(originalQuestion.getImageUrl());
        duplicatedQuestion.setAudioUrl(originalQuestion.getAudioUrl());
        duplicatedQuestion.setPoints(originalQuestion.getPoints());
        duplicatedQuestion.setIsMultiSelect(originalQuestion.getIsMultiSelect());
        duplicatedQuestion.setCorrectAnswer(originalQuestion.getCorrectAnswer());
        duplicatedQuestion.setExpectedAnswer(originalQuestion.getExpectedAnswer());
        duplicatedQuestion.setExplanation(originalQuestion.getExplanation());
        duplicatedQuestion.setIsUsedInTest(false);
        duplicatedQuestion.setCreatedBy(originalQuestion.getCreatedBy());
        duplicatedQuestion.setLastModified(LocalDateTime.now());
        
        // Duplicate options if MCQ
        if (originalQuestion.getType() == Question.QuestionType.MULTIPLE_CHOICE) {
            for (QuestionOption originalOption : originalQuestion.getOptions()) {
                QuestionOption duplicatedOption = new QuestionOption();
                duplicatedOption.setContent(originalOption.getContent());
                duplicatedOption.setIsCorrect(originalOption.getIsCorrect());
                duplicatedOption.setImageUrl(originalOption.getImageUrl());
                duplicatedOption.setOrder(originalOption.getOrder());
                duplicatedOption.setExplanation(originalOption.getExplanation());
                duplicatedOption.setQuestion(duplicatedQuestion);
                duplicatedQuestion.getOptions().add(duplicatedOption);
            }
        }
        
        // Save duplicated question
        Question savedQuestion = questionRepository.save(duplicatedQuestion);
        
        // Duplicate detailed answer if exists
        if (originalQuestion.getDetailedAnswer() != null) {
            DetailedAnswer originalDA = originalQuestion.getDetailedAnswer();
            DetailedAnswer duplicatedDA = new DetailedAnswer();
            duplicatedDA.setQuestion(savedQuestion);
            duplicatedDA.setCorrectExplanation(originalDA.getCorrectExplanation());
            duplicatedDA.setIncorrectExplanations(originalDA.getIncorrectExplanations());
            duplicatedDA.setKeyPoints(originalDA.getKeyPoints());
            duplicatedDA.setReasoningSteps(originalDA.getReasoningSteps());
            duplicatedDA.setExamples(originalDA.getExamples());
            duplicatedDA.setFormulas(originalDA.getFormulas());
            duplicatedDA.setScoringRubric(originalDA.getScoringRubric());
            duplicatedDA.setImageUrl(originalDA.getImageUrl());
            detailedAnswerRepository.save(duplicatedDA);
            savedQuestion.setDetailedAnswer(duplicatedDA);
        }
        
        return convertToResponseDTO(savedQuestion);
    }
    
    /**
     * Lấy câu hỏi theo ID với detailed answer
     * Requirements: 5.5
     */
    @Transactional(readOnly = true)
    public QuestionResponseDTO getQuestionById(Long questionId) {
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        return convertToResponseDTO(question);
    }
    
    /**
     * Lấy danh sách câu hỏi với pagination và filters
     * Requirements: 5.1, 5.2, 5.3, 5.4
     */
    @Transactional(readOnly = true)
    public Page<QuestionListItemDTO> getQuestions(
            String searchText,
            Long subjectId,
            Long topicId,
            Question.Difficulty difficulty,
            Question.CognitiveLevel cognitiveLevel,
            Question.QuestionType type,
            Long teacherId,
            Pageable pageable) {
        
        Page<Question> questions = questionRepository.searchWithFilters(
            searchText, subjectId, topicId, difficulty, cognitiveLevel, type, teacherId, pageable);
        
        return questions.map(this::convertToListItemDTO);
    }
    
    /**
     * Lấy danh sách câu hỏi của giáo viên với pagination
     */
    @Transactional(readOnly = true)
    public Page<QuestionListItemDTO> getTeacherQuestions(Long teacherId, Pageable pageable) {
        Page<Question> questions = questionRepository.searchWithFilters(
            null, null, null, null, null, null, teacherId, pageable);
        
        return questions.map(this::convertToListItemDTO);
    }
    
    /**
     * Convert Question entity to QuestionListItemDTO
     * Requirements: 5.1
     */
    private QuestionListItemDTO convertToListItemDTO(Question question) {
        QuestionListItemDTO dto = new QuestionListItemDTO();
        dto.setId(question.getId());
        
        // Truncate content for preview (max 100 characters)
        String content = question.getContent();
        if (content != null && content.length() > 100) {
            dto.setContentPreview(content.substring(0, 100) + "...");
        } else {
            dto.setContentPreview(content);
        }
        
        dto.setType(question.getType());
        dto.setSubjectName(question.getSubject() != null ? question.getSubject().getName() : null);
        dto.setTopicName(question.getTopic() != null ? question.getTopic().getName() : null);
        dto.setDifficulty(question.getDifficulty());
        dto.setCognitiveLevel(question.getCognitiveLevel());
        dto.setGrade(question.getGrade());
        dto.setPoints(question.getPoints());
        dto.setIsUsedInTest(question.getIsUsedInTest());
        dto.setCreatedAt(question.getCreatedAt());
        dto.setLastModified(question.getLastModified());
        
        // Add creator information
        if (question.getCreatedBy() != null) {
            dto.setCreatedById(question.getCreatedBy().getId());
            dto.setCreatedByName(question.getCreatedBy().getFullName());
        }
        
        return dto;
    }
    
    // ==================== Validation Methods ====================
    
    /**
     * Validate MCQ request
     * Requirements: 1.5
     */
    private void validateMCQRequest(CreateQuestionRequest request) {
        // Check if options exist
        if (request.getOptions() == null || request.getOptions().isEmpty()) {
            throw new InvalidQuestionDataException("Câu hỏi trắc nghiệm phải có ít nhất 4 đáp án");
        }
        
        // Check minimum number of options (4-6)
        if (request.getOptions().size() < 4 || request.getOptions().size() > 6) {
            throw new InvalidQuestionDataException("Câu hỏi trắc nghiệm phải có từ 4 đến 6 đáp án");
        }
        
        // Check at least one correct answer
        long correctCount = request.getOptions().stream()
            .filter(QuestionOptionRequest::getIsCorrect)
            .count();
        
        if (correctCount == 0) {
            throw new InvalidQuestionDataException("Phải có ít nhất một đáp án đúng");
        }
        
        // If multiple correct answers, ensure isMultiSelect is true
        if (correctCount > 1 && !Boolean.TRUE.equals(request.getIsMultiSelect())) {
            throw new InvalidQuestionDataException("Câu hỏi có nhiều đáp án đúng phải được đánh dấu là multi-select");
        }
    }
    
    /**
     * Validate MCQ update request
     */
    private void validateMCQRequest(UpdateQuestionRequest request) {
        // Check if options exist
        if (request.getOptions() == null || request.getOptions().isEmpty()) {
            throw new InvalidQuestionDataException("Câu hỏi trắc nghiệm phải có ít nhất 4 đáp án");
        }
        
        // Check minimum number of options (4-6)
        if (request.getOptions().size() < 4 || request.getOptions().size() > 6) {
            throw new InvalidQuestionDataException("Câu hỏi trắc nghiệm phải có từ 4 đến 6 đáp án");
        }
        
        // Check at least one correct answer
        long correctCount = request.getOptions().stream()
            .filter(QuestionOptionRequest::getIsCorrect)
            .count();
        
        if (correctCount == 0) {
            throw new InvalidQuestionDataException("Phải có ít nhất một đáp án đúng");
        }
        
        // If multiple correct answers, ensure isMultiSelect is true
        if (correctCount > 1 && !Boolean.TRUE.equals(request.getIsMultiSelect())) {
            throw new InvalidQuestionDataException("Câu hỏi có nhiều đáp án đúng phải được đánh dấu là multi-select");
        }
    }
    
    /**
     * Validate Short Answer request
     * Requirements: 2.5
     */
    private void validateShortAnswerRequest(CreateQuestionRequest request) {
        // Check if correct answer exists
        if (request.getCorrectAnswer() == null || request.getCorrectAnswer().trim().isEmpty()) {
            throw new InvalidQuestionDataException("Câu hỏi tự luận phải có đáp án mẫu");
        }
    }
    
    /**
     * Validate Short Answer update request
     */
    private void validateShortAnswerRequest(UpdateQuestionRequest request) {
        // Check if correct answer exists
        if (request.getCorrectAnswer() == null || request.getCorrectAnswer().trim().isEmpty()) {
            throw new InvalidQuestionDataException("Câu hỏi tự luận phải có đáp án mẫu");
        }
    }
    
    // ==================== Conversion Methods ====================
    
    /**
     * Convert Question entity to QuestionResponseDTO
     */
    private QuestionResponseDTO convertToResponseDTO(Question question) {
        QuestionResponseDTO dto = new QuestionResponseDTO();
        dto.setId(question.getId());
        dto.setContent(question.getContent());
        dto.setType(question.getType());
        dto.setSubjectId(question.getSubject().getId());
        dto.setSubjectName(question.getSubject().getName());
        
        if (question.getTopic() != null) {
            dto.setTopicId(question.getTopic().getId());
            dto.setTopicName(question.getTopic().getName());
        }
        
        dto.setDifficulty(question.getDifficulty());
        dto.setCognitiveLevel(question.getCognitiveLevel());
        dto.setGrade(question.getGrade());
        dto.setImageUrl(question.getImageUrl());
        dto.setAudioUrl(question.getAudioUrl());
        dto.setPoints(question.getPoints());
        dto.setIsMultiSelect(question.getIsMultiSelect());
        dto.setIsUsedInTest(question.getIsUsedInTest());
        dto.setCreatedById(question.getCreatedBy().getId());
        dto.setCreatedByName(question.getCreatedBy().getFullName());
        dto.setCreatedAt(question.getCreatedAt());
        dto.setLastModified(question.getLastModified());
        dto.setExplanation(question.getExplanation());
        
        // Convert options for MCQ
        if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE && question.getOptions() != null) {
            List<QuestionOptionDTO> optionDTOs = question.getOptions().stream()
                .map(this::convertToOptionDTO)
                .collect(Collectors.toList());
            dto.setOptions(optionDTOs);
        }
        
        // Set correct answer and expected answer for short answer
        if (question.getType() == Question.QuestionType.SHORT_ANSWER) {
            dto.setCorrectAnswer(question.getCorrectAnswer());
            dto.setExpectedAnswer(question.getExpectedAnswer());
        }
        
        // Convert detailed answer if exists
        if (question.getDetailedAnswer() != null) {
            dto.setDetailedAnswer(convertToDetailedAnswerDTO(question.getDetailedAnswer()));
        }
        
        // Convert statistics if exists
        if (question.getStatistics() != null) {
            dto.setStatistics(convertToStatisticsDTO(question.getStatistics()));
        }
        
        return dto;
    }
    
    /**
     * Convert QuestionOption to QuestionOptionDTO
     */
    private QuestionOptionDTO convertToOptionDTO(QuestionOption option) {
        return new QuestionOptionDTO(
            option.getId(),
            option.getContent(),
            option.getIsCorrect(),
            option.getImageUrl(),
            option.getOrder(),
            option.getExplanation()
        );
    }
    
    /**
     * Convert DetailedAnswer to DetailedAnswerDTO
     */
    private DetailedAnswerDTO convertToDetailedAnswerDTO(DetailedAnswer detailedAnswer) {
        return new DetailedAnswerDTO(
            detailedAnswer.getId(),
            detailedAnswer.getQuestion().getId(),
            detailedAnswer.getCorrectExplanation(),
            detailedAnswer.getIncorrectExplanations(),
            detailedAnswer.getKeyPoints(),
            detailedAnswer.getReasoningSteps(),
            detailedAnswer.getExamples(),
            detailedAnswer.getFormulas(),
            detailedAnswer.getScoringRubric(),
            detailedAnswer.getImageUrl(),
            detailedAnswer.getCreatedAt(),
            detailedAnswer.getUpdatedAt()
        );
    }
    
    /**
     * Convert QuestionStatistics to QuestionStatisticsDTO
     */
    private QuestionStatisticsDTO convertToStatisticsDTO(QuestionStatistics statistics) {
        QuestionStatisticsDTO dto = new QuestionStatisticsDTO();
        dto.setId(statistics.getId());
        dto.setQuestionId(statistics.getQuestion().getId());
        dto.setTotalAttempts(statistics.getTotalAttempts());
        dto.setCorrectAttempts(statistics.getCorrectAttempts());
        dto.setIncorrectAttempts(statistics.getIncorrectAttempts());
        dto.setIncorrectPercentage(statistics.getIncorrectPercentage());
        dto.setLastAttemptAt(statistics.getLastAttemptAt());
        dto.setUpdatedAt(statistics.getUpdatedAt());
        return dto;
    }
}

