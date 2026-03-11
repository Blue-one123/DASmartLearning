package com.smartlearning.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlearning.dto.DetailedAnswerDTO;
import com.smartlearning.entity.DetailedAnswer;
import com.smartlearning.entity.Question;
import com.smartlearning.exception.InvalidQuestionDataException;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.DetailedAnswerRepository;
import com.smartlearning.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for managing detailed answers for questions
 * Requirements: 1.2, 2.2, 2.4
 */
@Service
@Transactional
public class DetailedAnswerService {
    
    @Autowired
    private DetailedAnswerRepository detailedAnswerRepository;
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private com.smartlearning.util.QuestionSanitizer questionSanitizer;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Tạo detailed answer cho câu hỏi trắc nghiệm (MCQ)
     * Requirements: 1.2
     * 
     * @param questionId ID của câu hỏi
     * @param dto DTO chứa thông tin detailed answer
     * @return DetailedAnswerDTO đã được tạo
     */
    public DetailedAnswerDTO createDetailedAnswerForMCQ(Long questionId, DetailedAnswerDTO dto) {
        // Validate question exists and is MCQ
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException("Câu hỏi không tồn tại với ID: " + questionId));
        
        if (question.getType() != Question.QuestionType.MULTIPLE_CHOICE && 
            question.getType() != Question.QuestionType.TRUE_FALSE) {
            throw new InvalidQuestionDataException("Câu hỏi không phải là dạng trắc nghiệm");
        }
        
        // Check if detailed answer already exists
        if (detailedAnswerRepository.existsByQuestionId(questionId)) {
            throw new InvalidQuestionDataException("Câu hỏi đã có đáp án chi tiết");
        }
        
        // Validate JSON structure for incorrectExplanations
        if (dto.getIncorrectExplanations() != null && !dto.getIncorrectExplanations().isEmpty()) {
            validateJsonStructure(dto.getIncorrectExplanations(), "incorrectExplanations");
        }
        
        // Create detailed answer entity
        DetailedAnswer detailedAnswer = new DetailedAnswer();
        detailedAnswer.setQuestion(question);
        detailedAnswer.setCorrectExplanation(questionSanitizer.sanitizeDetailedAnswer(dto.getCorrectExplanation()));
        detailedAnswer.setIncorrectExplanations(dto.getIncorrectExplanations()); // JSON structure, validated separately
        detailedAnswer.setExamples(questionSanitizer.sanitizeDetailedAnswer(dto.getExamples()));
        detailedAnswer.setFormulas(questionSanitizer.sanitizeDetailedAnswer(dto.getFormulas()));
        detailedAnswer.setImageUrl(dto.getImageUrl());
        
        // Save to database
        DetailedAnswer saved = detailedAnswerRepository.save(detailedAnswer);
        
        return convertToDTO(saved);
    }
    
    /**
     * Tạo detailed answer cho câu hỏi tự luận (Short Answer)
     * Requirements: 2.2, 2.4
     * 
     * @param questionId ID của câu hỏi
     * @param dto DTO chứa thông tin detailed answer
     * @return DetailedAnswerDTO đã được tạo
     */
    public DetailedAnswerDTO createDetailedAnswerForShortAnswer(Long questionId, DetailedAnswerDTO dto) {
        // Validate question exists and is Short Answer
        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new QuestionNotFoundException("Câu hỏi không tồn tại với ID: " + questionId));
        
        if (question.getType() != Question.QuestionType.SHORT_ANSWER) {
            throw new InvalidQuestionDataException("Câu hỏi không phải là dạng tự luận");
        }
        
        // Check if detailed answer already exists
        if (detailedAnswerRepository.existsByQuestionId(questionId)) {
            throw new InvalidQuestionDataException("Câu hỏi đã có đáp án chi tiết");
        }
        
        // Validate JSON structures
        if (dto.getKeyPoints() != null && !dto.getKeyPoints().isEmpty()) {
            validateJsonStructure(dto.getKeyPoints(), "keyPoints");
        }
        
        if (dto.getReasoningSteps() != null && !dto.getReasoningSteps().isEmpty()) {
            validateJsonStructure(dto.getReasoningSteps(), "reasoningSteps");
        }
        
        if (dto.getScoringRubric() != null && !dto.getScoringRubric().isEmpty()) {
            validateJsonStructure(dto.getScoringRubric(), "scoringRubric");
        }
        
        // Create detailed answer entity
        DetailedAnswer detailedAnswer = new DetailedAnswer();
        detailedAnswer.setQuestion(question);
        detailedAnswer.setCorrectExplanation(questionSanitizer.sanitizeDetailedAnswer(dto.getCorrectExplanation()));
        detailedAnswer.setKeyPoints(dto.getKeyPoints()); // JSON structure, validated separately
        detailedAnswer.setReasoningSteps(dto.getReasoningSteps()); // JSON structure, validated separately
        detailedAnswer.setExamples(questionSanitizer.sanitizeDetailedAnswer(dto.getExamples()));
        detailedAnswer.setFormulas(questionSanitizer.sanitizeDetailedAnswer(dto.getFormulas()));
        detailedAnswer.setScoringRubric(dto.getScoringRubric()); // JSON structure, validated separately
        detailedAnswer.setImageUrl(dto.getImageUrl());
        
        // Save to database
        DetailedAnswer saved = detailedAnswerRepository.save(detailedAnswer);
        
        return convertToDTO(saved);
    }
    
    /**
     * Cập nhật detailed answer
     * Requirements: 1.2, 2.2, 2.4
     * 
     * @param questionId ID của câu hỏi
     * @param dto DTO chứa thông tin cập nhật
     * @return DetailedAnswerDTO đã được cập nhật
     */
    public DetailedAnswerDTO updateDetailedAnswer(Long questionId, DetailedAnswerDTO dto) {
        // Find existing detailed answer
        DetailedAnswer detailedAnswer = detailedAnswerRepository.findByQuestionId(questionId)
            .orElseThrow(() -> new QuestionNotFoundException("Không tìm thấy đáp án chi tiết cho câu hỏi ID: " + questionId));
        
        Question question = detailedAnswer.getQuestion();
        
        // Validate JSON structures based on question type
        if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE || 
            question.getType() == Question.QuestionType.TRUE_FALSE) {
            // For MCQ, validate incorrectExplanations
            if (dto.getIncorrectExplanations() != null && !dto.getIncorrectExplanations().isEmpty()) {
                validateJsonStructure(dto.getIncorrectExplanations(), "incorrectExplanations");
            }
        } else if (question.getType() == Question.QuestionType.SHORT_ANSWER) {
            // For Short Answer, validate keyPoints, reasoningSteps, scoringRubric
            if (dto.getKeyPoints() != null && !dto.getKeyPoints().isEmpty()) {
                validateJsonStructure(dto.getKeyPoints(), "keyPoints");
            }
            
            if (dto.getReasoningSteps() != null && !dto.getReasoningSteps().isEmpty()) {
                validateJsonStructure(dto.getReasoningSteps(), "reasoningSteps");
            }
            
            if (dto.getScoringRubric() != null && !dto.getScoringRubric().isEmpty()) {
                validateJsonStructure(dto.getScoringRubric(), "scoringRubric");
            }
        }
        
        // Update fields
        if (dto.getCorrectExplanation() != null) {
            detailedAnswer.setCorrectExplanation(questionSanitizer.sanitizeDetailedAnswer(dto.getCorrectExplanation()));
        }
        
        if (dto.getIncorrectExplanations() != null) {
            detailedAnswer.setIncorrectExplanations(dto.getIncorrectExplanations()); // JSON structure, validated separately
        }
        
        if (dto.getKeyPoints() != null) {
            detailedAnswer.setKeyPoints(dto.getKeyPoints()); // JSON structure, validated separately
        }
        
        if (dto.getReasoningSteps() != null) {
            detailedAnswer.setReasoningSteps(dto.getReasoningSteps()); // JSON structure, validated separately
        }
        
        if (dto.getExamples() != null) {
            detailedAnswer.setExamples(questionSanitizer.sanitizeDetailedAnswer(dto.getExamples()));
        }
        
        if (dto.getFormulas() != null) {
            detailedAnswer.setFormulas(questionSanitizer.sanitizeDetailedAnswer(dto.getFormulas()));
        }
        
        if (dto.getScoringRubric() != null) {
            detailedAnswer.setScoringRubric(dto.getScoringRubric()); // JSON structure, validated separately
        }
        
        if (dto.getImageUrl() != null) {
            detailedAnswer.setImageUrl(dto.getImageUrl());
        }
        
        // Save updated entity
        DetailedAnswer updated = detailedAnswerRepository.save(detailedAnswer);
        
        return convertToDTO(updated);
    }
    
    /**
     * Lấy detailed answer theo question ID
     * Requirements: 1.2, 2.2
     * 
     * @param questionId ID của câu hỏi
     * @return DetailedAnswerDTO hoặc null nếu không tồn tại
     */
    public DetailedAnswerDTO getDetailedAnswer(Long questionId) {
        Optional<DetailedAnswer> detailedAnswer = detailedAnswerRepository.findByQuestionId(questionId);
        
        return detailedAnswer.map(this::convertToDTO).orElse(null);
    }
    
    /**
     * Validate JSON structure
     * Requirements: 2.2, 2.4
     * 
     * @param jsonString JSON string to validate
     * @param fieldName Name of the field for error message
     * @throws InvalidQuestionDataException if JSON is invalid
     */
    private void validateJsonStructure(String jsonString, String fieldName) {
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            
            // Additional validation: ensure it's an object or array
            if (!jsonNode.isObject() && !jsonNode.isArray()) {
                throw new InvalidQuestionDataException(
                    "Trường " + fieldName + " phải là JSON object hoặc array hợp lệ"
                );
            }
        } catch (JsonProcessingException e) {
            throw new InvalidQuestionDataException(
                "Trường " + fieldName + " không phải là JSON hợp lệ: " + e.getMessage()
            );
        }
    }
    
    /**
     * Convert DetailedAnswer entity to DTO
     * 
     * @param detailedAnswer Entity to convert
     * @return DetailedAnswerDTO
     */
    private DetailedAnswerDTO convertToDTO(DetailedAnswer detailedAnswer) {
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setId(detailedAnswer.getId());
        dto.setQuestionId(detailedAnswer.getQuestion().getId());
        dto.setCorrectExplanation(detailedAnswer.getCorrectExplanation());
        dto.setIncorrectExplanations(detailedAnswer.getIncorrectExplanations());
        dto.setKeyPoints(detailedAnswer.getKeyPoints());
        dto.setReasoningSteps(detailedAnswer.getReasoningSteps());
        dto.setExamples(detailedAnswer.getExamples());
        dto.setFormulas(detailedAnswer.getFormulas());
        dto.setScoringRubric(detailedAnswer.getScoringRubric());
        dto.setImageUrl(detailedAnswer.getImageUrl());
        dto.setCreatedAt(detailedAnswer.getCreatedAt());
        dto.setUpdatedAt(detailedAnswer.getUpdatedAt());
        
        return dto;
    }
}
