package com.smartlearning.service;

import com.smartlearning.dto.QuestionListItemDTO;
import com.smartlearning.dto.TestGenerationCriteriaDTO;
import com.smartlearning.dto.TestGenerationResultDTO;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Test;
import com.smartlearning.entity.Topic;
import com.smartlearning.exception.InsufficientQuestionsException;
import com.smartlearning.exception.InvalidQuestionDataException;
import com.smartlearning.repository.QuestionRepository;
import com.smartlearning.repository.SubjectRepository;
import com.smartlearning.repository.TestRepository;
import com.smartlearning.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for automatic test generation
 * Requirements: 9.1, 9.2, 9.3, 9.4, 9.5
 */
@Service
@Transactional
public class TestGenerationService {
    
    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private SubjectRepository subjectRepository;
    
    @Autowired
    private TopicRepository topicRepository;
    
    @Autowired
    private TestRepository testRepository;
    
    private static final double DISTRIBUTION_TOLERANCE = 0.05; // 5% tolerance
    
    /**
     * Validate input criteria for test generation
     * Requirements: 9.1
     */
    public void validateCriteria(TestGenerationCriteriaDTO criteria) {
        // Validate subject exists
        if (criteria.getSubjectId() == null) {
            throw new InvalidQuestionDataException("Môn học là bắt buộc");
        }
        
        Subject subject = subjectRepository.findById(criteria.getSubjectId())
            .orElseThrow(() -> new InvalidQuestionDataException("Môn học không tồn tại"));
        
        // Validate topics belong to subject if specified
        if (criteria.getTopicIds() != null && !criteria.getTopicIds().isEmpty()) {
            for (Long topicId : criteria.getTopicIds()) {
                Topic topic = topicRepository.findById(topicId)
                    .orElseThrow(() -> new InvalidQuestionDataException("Chủ đề ID " + topicId + " không tồn tại"));
                
                if (!topic.getSubject().getId().equals(subject.getId())) {
                    throw new InvalidQuestionDataException("Chủ đề '" + topic.getName() + "' không thuộc môn học '" + subject.getName() + "'");
                }
            }
        }
        
        // Validate total questions
        if (criteria.getTotalQuestions() == null || criteria.getTotalQuestions() < 1) {
            throw new InvalidQuestionDataException("Số lượng câu hỏi phải lớn hơn 0");
        }
        
        // Validate difficulty distribution if provided
        if (criteria.getDifficultyDistribution() != null && !criteria.getDifficultyDistribution().isEmpty()) {
            validateDistribution(criteria.getDifficultyDistribution(), "độ khó", 
                Arrays.asList("EASY", "MEDIUM", "HARD"));
        }
        
        // Validate cognitive level distribution if provided
        if (criteria.getCognitiveLevelDistribution() != null && !criteria.getCognitiveLevelDistribution().isEmpty()) {
            validateDistribution(criteria.getCognitiveLevelDistribution(), "mức độ tư duy",
                Arrays.asList("REMEMBER", "UNDERSTAND", "APPLY", "ANALYZE"));
        }
    }
    
    /**
     * Validate distribution percentages
     */
    private void validateDistribution(Map<String, Integer> distribution, String type, List<String> validKeys) {
        int total = 0;
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            // Validate key
            if (!validKeys.contains(entry.getKey().toUpperCase())) {
                throw new InvalidQuestionDataException("Giá trị " + type + " không hợp lệ: " + entry.getKey());
            }
            
            // Validate percentage
            if (entry.getValue() < 0 || entry.getValue() > 100) {
                throw new InvalidQuestionDataException("Tỷ lệ phần trăm phải từ 0 đến 100");
            }
            
            total += entry.getValue();
        }
        
        // Total must be 100
        if (total != 100) {
            throw new InvalidQuestionDataException("Tổng tỷ lệ phần trăm " + type + " phải bằng 100 (hiện tại: " + total + ")");
        }
    }
    
    /**
     * Find questions matching the criteria
     * Requirements: 9.2
     */
    public List<Question> findMatchingQuestions(TestGenerationCriteriaDTO criteria) {
        List<Question> allQuestions;
        
        // Get questions by subject
        allQuestions = questionRepository.findBySubjectId(criteria.getSubjectId());
        
        // Filter by topics if specified
        if (criteria.getTopicIds() != null && !criteria.getTopicIds().isEmpty()) {
            allQuestions = allQuestions.stream()
                .filter(q -> q.getTopic() != null && criteria.getTopicIds().contains(q.getTopic().getId()))
                .collect(Collectors.toList());
        }
        
        // Filter by grade if specified
        if (criteria.getGrade() != null && !criteria.getGrade().isEmpty()) {
            allQuestions = allQuestions.stream()
                .filter(q -> criteria.getGrade().equals(q.getGrade()))
                .collect(Collectors.toList());
        }
        
        // Filter by teacher if specified
        if (criteria.getTeacherId() != null) {
            allQuestions = allQuestions.stream()
                .filter(q -> q.getCreatedBy() != null && criteria.getTeacherId().equals(q.getCreatedBy().getId()))
                .collect(Collectors.toList());
        }
        
        // Exclude used questions if specified
        if (Boolean.TRUE.equals(criteria.getExcludeUsedQuestions())) {
            allQuestions = allQuestions.stream()
                .filter(q -> !Boolean.TRUE.equals(q.getIsUsedInTest()))
                .collect(Collectors.toList());
        }
        
        return allQuestions;
    }
    
    /**
     * Check if there are sufficient questions to meet the criteria
     * Requirements: 9.3
     */
    public TestGenerationResultDTO checkSufficientQuestions(TestGenerationCriteriaDTO criteria) {
        List<Question> availableQuestions = findMatchingQuestions(criteria);
        
        TestGenerationResultDTO result = new TestGenerationResultDTO();
        result.setTotalQuestionsRequested(criteria.getTotalQuestions());
        result.setTotalAvailableQuestions(availableQuestions.size());
        
        // Calculate available by difficulty
        Map<String, Integer> availableByDifficulty = new HashMap<>();
        for (Question.Difficulty diff : Question.Difficulty.values()) {
            int count = (int) availableQuestions.stream()
                .filter(q -> q.getDifficulty() == diff)
                .count();
            availableByDifficulty.put(diff.name(), count);
        }
        result.setAvailableByDifficulty(availableByDifficulty);
        
        // Calculate available by cognitive level
        Map<String, Integer> availableByCognitiveLevel = new HashMap<>();
        for (Question.CognitiveLevel level : Question.CognitiveLevel.values()) {
            int count = (int) availableQuestions.stream()
                .filter(q -> q.getCognitiveLevel() == level)
                .count();
            availableByCognitiveLevel.put(level.name(), count);
        }
        result.setAvailableByCognitiveLevel(availableByCognitiveLevel);
        
        // Check if we have enough questions
        List<String> suggestions = new ArrayList<>();
        
        if (availableQuestions.size() < criteria.getTotalQuestions()) {
            result.setSuccess(false);
            result.setMessage("Không đủ câu hỏi để tạo đề");
            suggestions.add("Giảm số lượng câu hỏi xuống còn " + availableQuestions.size());
            suggestions.add("Thêm câu hỏi mới vào ngân hàng câu hỏi");
            if (Boolean.TRUE.equals(criteria.getExcludeUsedQuestions())) {
                suggestions.add("Cho phép sử dụng lại câu hỏi đã dùng trong test khác");
            }
        } else {
            // Check distribution requirements
            boolean canMeetDistribution = true;
            
            if (criteria.getDifficultyDistribution() != null) {
                for (Map.Entry<String, Integer> entry : criteria.getDifficultyDistribution().entrySet()) {
                    int required = (int) Math.ceil(criteria.getTotalQuestions() * entry.getValue() / 100.0);
                    int available = availableByDifficulty.getOrDefault(entry.getKey().toUpperCase(), 0);
                    if (available < required) {
                        canMeetDistribution = false;
                        suggestions.add("Cần thêm " + (required - available) + " câu hỏi độ khó " + entry.getKey());
                    }
                }
            }
            
            if (criteria.getCognitiveLevelDistribution() != null) {
                for (Map.Entry<String, Integer> entry : criteria.getCognitiveLevelDistribution().entrySet()) {
                    int required = (int) Math.ceil(criteria.getTotalQuestions() * entry.getValue() / 100.0);
                    int available = availableByCognitiveLevel.getOrDefault(entry.getKey().toUpperCase(), 0);
                    if (available < required) {
                        canMeetDistribution = false;
                        suggestions.add("Cần thêm " + (required - available) + " câu hỏi mức độ " + entry.getKey());
                    }
                }
            }
            
            if (canMeetDistribution) {
                result.setSuccess(true);
                result.setMessage("Đủ câu hỏi để tạo đề theo tiêu chí");
            } else {
                result.setSuccess(false);
                result.setMessage("Không đủ câu hỏi để đáp ứng phân bổ yêu cầu");
            }
        }
        
        result.setSuggestions(suggestions);
        return result;
    }

    
    /**
     * Select questions based on distribution requirements
     * Requirements: 9.4
     */
    public List<Question> selectQuestionsByDistribution(TestGenerationCriteriaDTO criteria) {
        // Validate criteria first
        validateCriteria(criteria);
        
        // Get all matching questions
        List<Question> availableQuestions = findMatchingQuestions(criteria);
        
        // Check if we have enough questions
        if (availableQuestions.size() < criteria.getTotalQuestions()) {
            Map<String, Integer> availableByDifficulty = calculateAvailableByDifficulty(availableQuestions);
            Map<String, Integer> availableByCognitiveLevel = calculateAvailableByCognitiveLevel(availableQuestions);
            
            List<String> suggestions = new ArrayList<>();
            suggestions.add("Giảm số lượng câu hỏi xuống còn " + availableQuestions.size());
            suggestions.add("Thêm câu hỏi mới vào ngân hàng câu hỏi");
            
            throw new InsufficientQuestionsException(
                criteria.getTotalQuestions(),
                availableQuestions.size(),
                availableByDifficulty,
                availableByCognitiveLevel,
                suggestions
            );
        }
        
        List<Question> selectedQuestions = new ArrayList<>();
        Set<Long> selectedIds = new HashSet<>();
        
        // If both distributions are specified, use combined selection
        if (criteria.getDifficultyDistribution() != null && !criteria.getDifficultyDistribution().isEmpty() &&
            criteria.getCognitiveLevelDistribution() != null && !criteria.getCognitiveLevelDistribution().isEmpty()) {
            selectedQuestions = selectByCombinedDistribution(availableQuestions, criteria, selectedIds);
        }
        // If only difficulty distribution is specified
        else if (criteria.getDifficultyDistribution() != null && !criteria.getDifficultyDistribution().isEmpty()) {
            selectedQuestions = selectByDifficultyDistribution(availableQuestions, criteria, selectedIds);
        }
        // If only cognitive level distribution is specified
        else if (criteria.getCognitiveLevelDistribution() != null && !criteria.getCognitiveLevelDistribution().isEmpty()) {
            selectedQuestions = selectByCognitiveLevelDistribution(availableQuestions, criteria, selectedIds);
        }
        // No distribution specified - random selection
        else {
            selectedQuestions = selectRandomQuestions(availableQuestions, criteria.getTotalQuestions(), selectedIds);
        }
        
        return selectedQuestions;
    }
    
    /**
     * Select questions by difficulty distribution
     */
    private List<Question> selectByDifficultyDistribution(List<Question> availableQuestions, 
            TestGenerationCriteriaDTO criteria, Set<Long> selectedIds) {
        
        List<Question> selected = new ArrayList<>();
        Map<String, Integer> distribution = criteria.getDifficultyDistribution();
        int totalQuestions = criteria.getTotalQuestions();
        
        // Group questions by difficulty
        Map<Question.Difficulty, List<Question>> questionsByDifficulty = availableQuestions.stream()
            .collect(Collectors.groupingBy(Question::getDifficulty));
        
        // Select questions for each difficulty level
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            Question.Difficulty difficulty = Question.Difficulty.valueOf(entry.getKey().toUpperCase());
            int requiredCount = (int) Math.round(totalQuestions * entry.getValue() / 100.0);
            
            List<Question> questionsForDifficulty = questionsByDifficulty.getOrDefault(difficulty, new ArrayList<>());
            List<Question> selectedForDifficulty = selectRandomQuestions(questionsForDifficulty, requiredCount, selectedIds);
            selected.addAll(selectedForDifficulty);
        }
        
        // If we're short due to rounding, fill with random questions
        if (selected.size() < totalQuestions) {
            List<Question> remaining = availableQuestions.stream()
                .filter(q -> !selectedIds.contains(q.getId()))
                .collect(Collectors.toList());
            List<Question> additional = selectRandomQuestions(remaining, totalQuestions - selected.size(), selectedIds);
            selected.addAll(additional);
        }
        
        // If we have too many due to rounding, trim
        if (selected.size() > totalQuestions) {
            selected = selected.subList(0, totalQuestions);
        }
        
        return selected;
    }
    
    /**
     * Select questions by cognitive level distribution
     */
    private List<Question> selectByCognitiveLevelDistribution(List<Question> availableQuestions,
            TestGenerationCriteriaDTO criteria, Set<Long> selectedIds) {
        
        List<Question> selected = new ArrayList<>();
        Map<String, Integer> distribution = criteria.getCognitiveLevelDistribution();
        int totalQuestions = criteria.getTotalQuestions();
        
        // Group questions by cognitive level
        Map<Question.CognitiveLevel, List<Question>> questionsByCognitiveLevel = availableQuestions.stream()
            .filter(q -> q.getCognitiveLevel() != null)
            .collect(Collectors.groupingBy(Question::getCognitiveLevel));
        
        // Select questions for each cognitive level
        for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            Question.CognitiveLevel level = Question.CognitiveLevel.valueOf(entry.getKey().toUpperCase());
            int requiredCount = (int) Math.round(totalQuestions * entry.getValue() / 100.0);
            
            List<Question> questionsForLevel = questionsByCognitiveLevel.getOrDefault(level, new ArrayList<>());
            List<Question> selectedForLevel = selectRandomQuestions(questionsForLevel, requiredCount, selectedIds);
            selected.addAll(selectedForLevel);
        }
        
        // If we're short due to rounding, fill with random questions
        if (selected.size() < totalQuestions) {
            List<Question> remaining = availableQuestions.stream()
                .filter(q -> !selectedIds.contains(q.getId()))
                .collect(Collectors.toList());
            List<Question> additional = selectRandomQuestions(remaining, totalQuestions - selected.size(), selectedIds);
            selected.addAll(additional);
        }
        
        // If we have too many due to rounding, trim
        if (selected.size() > totalQuestions) {
            selected = selected.subList(0, totalQuestions);
        }
        
        return selected;
    }
    
    /**
     * Select questions by combined difficulty and cognitive level distribution
     */
    private List<Question> selectByCombinedDistribution(List<Question> availableQuestions,
            TestGenerationCriteriaDTO criteria, Set<Long> selectedIds) {
        
        // First, try to satisfy difficulty distribution
        List<Question> selected = selectByDifficultyDistribution(availableQuestions, criteria, selectedIds);
        
        // Verify cognitive level distribution is within tolerance
        Map<String, Integer> actualCognitiveDistribution = calculateActualCognitiveLevelDistribution(selected);
        Map<String, Integer> requiredCognitiveDistribution = criteria.getCognitiveLevelDistribution();
        
        // Check if we need to adjust
        boolean needsAdjustment = false;
        for (Map.Entry<String, Integer> entry : requiredCognitiveDistribution.entrySet()) {
            int required = entry.getValue();
            int actual = actualCognitiveDistribution.getOrDefault(entry.getKey().toUpperCase(), 0);
            if (Math.abs(required - actual) > DISTRIBUTION_TOLERANCE * 100) {
                needsAdjustment = true;
                break;
            }
        }
        
        // If adjustment needed, try to swap questions to better match cognitive level
        if (needsAdjustment) {
            selected = adjustForCognitiveLevelDistribution(selected, availableQuestions, criteria, selectedIds);
        }
        
        return selected;
    }
    
    /**
     * Adjust selection to better match cognitive level distribution
     */
    private List<Question> adjustForCognitiveLevelDistribution(List<Question> currentSelection,
            List<Question> availableQuestions, TestGenerationCriteriaDTO criteria, Set<Long> selectedIds) {
        
        // This is a best-effort adjustment - we try to swap questions to improve cognitive level distribution
        // while maintaining difficulty distribution
        
        Map<String, Integer> requiredCognitiveDistribution = criteria.getCognitiveLevelDistribution();
        int totalQuestions = criteria.getTotalQuestions();
        
        for (Map.Entry<String, Integer> entry : requiredCognitiveDistribution.entrySet()) {
            Question.CognitiveLevel targetLevel = Question.CognitiveLevel.valueOf(entry.getKey().toUpperCase());
            int requiredCount = (int) Math.round(totalQuestions * entry.getValue() / 100.0);
            
            long currentCount = currentSelection.stream()
                .filter(q -> q.getCognitiveLevel() == targetLevel)
                .count();
            
            // If we need more of this cognitive level
            while (currentCount < requiredCount) {
                // Find a question to swap out (different cognitive level, same difficulty available)
                Question toSwapOut = null;
                Question toSwapIn = null;
                
                for (Question selected : currentSelection) {
                    if (selected.getCognitiveLevel() != targetLevel) {
                        // Find a replacement with same difficulty but target cognitive level
                        Question.Difficulty difficulty = selected.getDifficulty();
                        Optional<Question> replacement = availableQuestions.stream()
                            .filter(q -> !selectedIds.contains(q.getId()))
                            .filter(q -> q.getDifficulty() == difficulty)
                            .filter(q -> q.getCognitiveLevel() == targetLevel)
                            .findFirst();
                        
                        if (replacement.isPresent()) {
                            toSwapOut = selected;
                            toSwapIn = replacement.get();
                            break;
                        }
                    }
                }
                
                if (toSwapOut != null && toSwapIn != null) {
                    currentSelection.remove(toSwapOut);
                    selectedIds.remove(toSwapOut.getId());
                    currentSelection.add(toSwapIn);
                    selectedIds.add(toSwapIn.getId());
                    currentCount++;
                } else {
                    // No more swaps possible
                    break;
                }
            }
        }
        
        return currentSelection;
    }
    
    /**
     * Select random questions from a list
     */
    private List<Question> selectRandomQuestions(List<Question> questions, int count, Set<Long> excludeIds) {
        List<Question> available = questions.stream()
            .filter(q -> !excludeIds.contains(q.getId()))
            .collect(Collectors.toList());
        
        // Shuffle for randomness
        Collections.shuffle(available);
        
        int selectCount = Math.min(count, available.size());
        List<Question> selected = available.subList(0, selectCount);
        
        // Add to exclude set
        selected.forEach(q -> excludeIds.add(q.getId()));
        
        return new ArrayList<>(selected);
    }
    
    /**
     * Lock questions for a test (mark as used)
     * Requirements: 9.5
     */
    public void lockQuestionsForTest(Test test, List<Question> questions) {
        // Add questions to test
        test.getQuestions().addAll(questions);
        
        // Mark questions as used in test
        for (Question question : questions) {
            question.setIsUsedInTest(true);
            questionRepository.save(question);
        }
        
        // Save test
        testRepository.save(test);
    }
    
    /**
     * Generate test with selected questions
     * Requirements: 9.1, 9.2, 9.3, 9.4, 9.5
     */
    public TestGenerationResultDTO generateTest(TestGenerationCriteriaDTO criteria) {
        // Validate criteria
        validateCriteria(criteria);
        
        // Check if sufficient questions
        TestGenerationResultDTO checkResult = checkSufficientQuestions(criteria);
        if (!checkResult.isSuccess()) {
            return checkResult;
        }
        
        // Select questions
        List<Question> selectedQuestions = selectQuestionsByDistribution(criteria);
        
        // Build result
        TestGenerationResultDTO result = new TestGenerationResultDTO();
        result.setSuccess(true);
        result.setMessage("Đã chọn " + selectedQuestions.size() + " câu hỏi thành công");
        result.setTotalQuestionsRequested(criteria.getTotalQuestions());
        result.setTotalQuestionsSelected(selectedQuestions.size());
        
        // Convert to DTOs
        List<QuestionListItemDTO> questionDTOs = selectedQuestions.stream()
            .map(this::convertToListItemDTO)
            .collect(Collectors.toList());
        result.setSelectedQuestions(questionDTOs);
        
        // Calculate actual distributions
        result.setActualDifficultyDistribution(calculateActualDifficultyDistribution(selectedQuestions));
        result.setActualCognitiveLevelDistribution(calculateActualCognitiveLevelDistribution(selectedQuestions));
        
        return result;
    }
    
    // ==================== Helper Methods ====================
    
    private Map<String, Integer> calculateAvailableByDifficulty(List<Question> questions) {
        Map<String, Integer> result = new HashMap<>();
        for (Question.Difficulty diff : Question.Difficulty.values()) {
            int count = (int) questions.stream()
                .filter(q -> q.getDifficulty() == diff)
                .count();
            result.put(diff.name(), count);
        }
        return result;
    }
    
    private Map<String, Integer> calculateAvailableByCognitiveLevel(List<Question> questions) {
        Map<String, Integer> result = new HashMap<>();
        for (Question.CognitiveLevel level : Question.CognitiveLevel.values()) {
            int count = (int) questions.stream()
                .filter(q -> q.getCognitiveLevel() == level)
                .count();
            result.put(level.name(), count);
        }
        return result;
    }
    
    private Map<String, Integer> calculateActualDifficultyDistribution(List<Question> questions) {
        Map<String, Integer> result = new HashMap<>();
        int total = questions.size();
        if (total == 0) return result;
        
        for (Question.Difficulty diff : Question.Difficulty.values()) {
            int count = (int) questions.stream()
                .filter(q -> q.getDifficulty() == diff)
                .count();
            int percentage = (int) Math.round(count * 100.0 / total);
            result.put(diff.name(), percentage);
        }
        return result;
    }
    
    private Map<String, Integer> calculateActualCognitiveLevelDistribution(List<Question> questions) {
        Map<String, Integer> result = new HashMap<>();
        int total = questions.size();
        if (total == 0) return result;
        
        for (Question.CognitiveLevel level : Question.CognitiveLevel.values()) {
            int count = (int) questions.stream()
                .filter(q -> q.getCognitiveLevel() == level)
                .count();
            int percentage = (int) Math.round(count * 100.0 / total);
            result.put(level.name(), percentage);
        }
        return result;
    }
    
    /**
     * Convert Question entity to QuestionListItemDTO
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
        
        return dto;
    }
}
