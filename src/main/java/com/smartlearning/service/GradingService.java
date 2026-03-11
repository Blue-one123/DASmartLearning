package com.smartlearning.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlearning.dto.MCQFeedbackDTO;
import com.smartlearning.dto.MCQFeedbackDTO.OptionFeedback;
import com.smartlearning.dto.MCQGradingRequest;
import com.smartlearning.dto.MCQGradingResult;
import com.smartlearning.entity.DetailedAnswer;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.QuestionOption;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.QuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class GradingService {
    
    private static final Logger logger = LoggerFactory.getLogger(GradingService.class);
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    
    public GradingService(QuestionRepository questionRepository, ObjectMapper objectMapper) {
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
    }
    
    public MCQGradingResult gradeMCQ(MCQGradingRequest request) {
        logger.debug("Grading MCQ for question ID: {}", request.getQuestionId());
        validateGradingRequest(request);
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new QuestionNotFoundException(request.getQuestionId()));
        if (question.getType() != Question.QuestionType.MULTIPLE_CHOICE &&
            question.getType() != Question.QuestionType.TRUE_FALSE) {
            throw new IllegalArgumentException("Câu hỏi không phải dạng trắc nghiệm");
        }
        List<Long> correctOptionIds = question.getOptions().stream()
                .filter(QuestionOption::getIsCorrect)
                .map(QuestionOption::getId)
                .collect(Collectors.toList());
        MCQGradingResult result = new MCQGradingResult();
        result.setQuestionId(question.getId());
        result.setMaxPoints(question.getPoints());
        result.setCorrectOptionIds(correctOptionIds);
        result.setTotalCorrectOptions(correctOptionIds.size());
        Boolean isMultiSelect = question.getIsMultiSelect();
        if (isMultiSelect != null && isMultiSelect) {
            result = gradeMultiSelectMCQ(request, question, correctOptionIds, result);
        } else {
            result = gradeSingleSelectMCQ(request, question, correctOptionIds, result);
        }
        logger.debug("Grading result for question {}: correct={}, points={}/{}", 
                question.getId(), result.isCorrect(), result.getPointsEarned(), result.getMaxPoints());
        return result;
    }
    
    private MCQGradingResult gradeSingleSelectMCQ(MCQGradingRequest request, Question question,
                                                   List<Long> correctOptionIds, MCQGradingResult result) {
        Long selectedOptionId = request.getSelectedOptionId();
        if (selectedOptionId == null && request.getSelectedOptionIds() != null 
                && !request.getSelectedOptionIds().isEmpty()) {
            selectedOptionId = request.getSelectedOptionIds().get(0);
        }
        result.setSelectedOptionId(selectedOptionId);
        if (selectedOptionId != null) {
            validateOptionBelongsToQuestion(selectedOptionId, question);
        }
        boolean isCorrect = selectedOptionId != null && correctOptionIds.contains(selectedOptionId);
        result.setCorrect(isCorrect);
        result.setPointsEarned(isCorrect ? question.getPoints() : 0);
        return result;
    }
    
    private MCQGradingResult gradeMultiSelectMCQ(MCQGradingRequest request, Question question,
                                                  List<Long> correctOptionIds, MCQGradingResult result) {
        List<Long> selectedOptionIds = request.getSelectedOptionIds();
        if ((selectedOptionIds == null || selectedOptionIds.isEmpty()) 
                && request.getSelectedOptionId() != null) {
            selectedOptionIds = Collections.singletonList(request.getSelectedOptionId());
        }
        if (selectedOptionIds == null) {
            selectedOptionIds = Collections.emptyList();
        }
        result.setSelectedOptionIds(selectedOptionIds);
        for (Long optionId : selectedOptionIds) {
            validateOptionBelongsToQuestion(optionId, question);
        }
        Set<Long> correctSet = new HashSet<>(correctOptionIds);
        Set<Long> selectedSet = new HashSet<>(selectedOptionIds);
        Set<Long> correctSelections = new HashSet<>(selectedSet);
        correctSelections.retainAll(correctSet);
        int correctSelectionsCount = correctSelections.size();
        Set<Long> incorrectSelections = new HashSet<>(selectedSet);
        incorrectSelections.removeAll(correctSet);
        int incorrectSelectionsCount = incorrectSelections.size();
        result.setCorrectSelectionsCount(correctSelectionsCount);
        boolean isFullyCorrect = correctSelectionsCount == correctOptionIds.size() 
                && incorrectSelectionsCount == 0;
        result.setCorrect(isFullyCorrect);
        int maxPoints = question.getPoints();
        int totalCorrect = correctOptionIds.size();
        if (totalCorrect > 0) {
            double pointsRatio = (double) (correctSelectionsCount - incorrectSelectionsCount) / totalCorrect;
            int pointsEarned = (int) Math.max(0, Math.round(pointsRatio * maxPoints));
            result.setPointsEarned(pointsEarned);
        } else {
            result.setPointsEarned(0);
        }
        return result;
    }
    
    public MCQFeedbackDTO getDetailedFeedback(MCQGradingRequest request) {
        logger.debug("Getting detailed feedback for question ID: {}", request.getQuestionId());
        MCQGradingResult gradingResult = gradeMCQ(request);
        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new QuestionNotFoundException(request.getQuestionId()));
        MCQFeedbackDTO feedback = new MCQFeedbackDTO();
        feedback.setQuestionId(question.getId());
        feedback.setQuestionContent(question.getContent());
        feedback.setCorrect(gradingResult.isCorrect());
        feedback.setPointsEarned(gradingResult.getPointsEarned());
        feedback.setMaxPoints(gradingResult.getMaxPoints());
        Set<Long> selectedIds = getSelectedOptionIds(request, question);
        List<OptionFeedback> allOptions = new ArrayList<>();
        List<OptionFeedback> selectedOptions = new ArrayList<>();
        List<OptionFeedback> correctOptions = new ArrayList<>();
        Map<Long, String> incorrectExplanationsMap = getIncorrectExplanationsMap(question);
        for (QuestionOption option : question.getOptions()) {
            boolean isSelected = selectedIds.contains(option.getId());
            boolean isCorrect = option.getIsCorrect();
            String explanation = option.getExplanation();
            if ((explanation == null || explanation.isEmpty()) && !isCorrect) {
                explanation = incorrectExplanationsMap.get(option.getId());
            }
            OptionFeedback optionFeedback = new OptionFeedback(
                    option.getId(), option.getContent(), isCorrect, isSelected,
                    explanation, option.getImageUrl(), option.getOrder());
            allOptions.add(optionFeedback);
            if (isSelected) {
                selectedOptions.add(optionFeedback);
            }
            if (isCorrect) {
                correctOptions.add(optionFeedback);
            }
        }
        allOptions.sort(Comparator.comparing(OptionFeedback::getOrder, 
                Comparator.nullsLast(Comparator.naturalOrder())));
        selectedOptions.sort(Comparator.comparing(OptionFeedback::getOrder, 
                Comparator.nullsLast(Comparator.naturalOrder())));
        correctOptions.sort(Comparator.comparing(OptionFeedback::getOrder, 
                Comparator.nullsLast(Comparator.naturalOrder())));
        feedback.setAllOptions(allOptions);
        feedback.setSelectedOptions(selectedOptions);
        feedback.setCorrectOptions(correctOptions);
        DetailedAnswer detailedAnswer = question.getDetailedAnswer();
        if (detailedAnswer != null) {
            feedback.setCorrectExplanation(detailedAnswer.getCorrectExplanation());
            feedback.setImageUrl(detailedAnswer.getImageUrl());
            feedback.setFormulas(detailedAnswer.getFormulas());
            feedback.setExamples(detailedAnswer.getExamples());
        } else {
            feedback.setCorrectExplanation(question.getExplanation());
        }
        logger.debug("Generated feedback for question {}: {} options, correct={}", 
                question.getId(), allOptions.size(), feedback.isCorrect());
        return feedback;
    }
    
    private Set<Long> getSelectedOptionIds(MCQGradingRequest request, Question question) {
        Set<Long> selectedIds = new HashSet<>();
        Boolean isMultiSelect = question.getIsMultiSelect();
        if (isMultiSelect != null && isMultiSelect) {
            if (request.getSelectedOptionIds() != null) {
                selectedIds.addAll(request.getSelectedOptionIds());
            }
            if (request.getSelectedOptionId() != null) {
                selectedIds.add(request.getSelectedOptionId());
            }
        } else {
            if (request.getSelectedOptionId() != null) {
                selectedIds.add(request.getSelectedOptionId());
            } else if (request.getSelectedOptionIds() != null && !request.getSelectedOptionIds().isEmpty()) {
                selectedIds.add(request.getSelectedOptionIds().get(0));
            }
        }
        return selectedIds;
    }
    
    private Map<Long, String> getIncorrectExplanationsMap(Question question) {
        Map<Long, String> explanationsMap = new HashMap<>();
        DetailedAnswer detailedAnswer = question.getDetailedAnswer();
        if (detailedAnswer == null || detailedAnswer.getIncorrectExplanations() == null) {
            return explanationsMap;
        }
        try {
            String json = detailedAnswer.getIncorrectExplanations();
            explanationsMap = objectMapper.readValue(json, new TypeReference<Map<Long, String>>() {});
        } catch (JsonProcessingException e) {
            logger.warn("Failed to parse incorrect explanations JSON for question {}: {}", 
                    question.getId(), e.getMessage());
            try {
                Map<String, Object> rawMap = objectMapper.readValue(
                        detailedAnswer.getIncorrectExplanations(), 
                        new TypeReference<Map<String, Object>>() {});
                for (Map.Entry<String, Object> entry : rawMap.entrySet()) {
                    try {
                        Long optionId = Long.parseLong(entry.getKey());
                        String explanation;
                        if (entry.getValue() instanceof String) {
                            explanation = (String) entry.getValue();
                        } else if (entry.getValue() instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> valueMap = (Map<String, Object>) entry.getValue();
                            explanation = valueMap.get("explanation") != null 
                                    ? valueMap.get("explanation").toString() : null;
                        } else {
                            explanation = entry.getValue().toString();
                        }
                        if (explanation != null) {
                            explanationsMap.put(optionId, explanation);
                        }
                    } catch (NumberFormatException nfe) {
                        logger.debug("Skipping non-numeric key in incorrect explanations: {}", entry.getKey());
                    }
                }
            } catch (JsonProcessingException e2) {
                logger.warn("Failed to parse incorrect explanations with alternative format: {}", e2.getMessage());
            }
        }
        return explanationsMap;
    }
    
    private void validateGradingRequest(MCQGradingRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Yêu cầu chấm điểm không được null");
        }
        if (request.getQuestionId() == null) {
            throw new IllegalArgumentException("ID câu hỏi không được null");
        }
        if (request.getSelectedOptionId() == null && 
            (request.getSelectedOptionIds() == null || request.getSelectedOptionIds().isEmpty())) {
            throw new IllegalArgumentException("Phải chọn ít nhất một đáp án");
        }
    }
    
    private void validateOptionBelongsToQuestion(Long optionId, Question question) {
        boolean belongs = question.getOptions().stream()
                .anyMatch(opt -> opt.getId().equals(optionId));
        if (!belongs) {
            throw new IllegalArgumentException(
                    String.format("Đáp án với ID %d không thuộc câu hỏi %d", optionId, question.getId()));
        }
    }
    
    public List<MCQGradingResult> gradeMCQBatch(List<MCQGradingRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return Collections.emptyList();
        }
        return requests.stream()
                .map(this::gradeMCQ)
                .collect(Collectors.toList());
    }
    
    public List<MCQFeedbackDTO> getDetailedFeedbackBatch(List<MCQGradingRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return Collections.emptyList();
        }
        return requests.stream()
                .map(this::getDetailedFeedback)
                .collect(Collectors.toList());
    }
}
