package com.smartlearning.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlearning.entity.DetailedAnswer;
import com.smartlearning.entity.Question;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.QuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Service for auto-grading short answer questions
 * Requirements: 7.4, 7.5
 * 
 * This service implements:
 * - Keyword matching algorithm
 * - Similarity scoring using Levenshtein distance
 * - Score calculation based on key points matched
 */
@Service
@Transactional(readOnly = true)
public class AutoGradingService {
    
    private static final Logger logger = LoggerFactory.getLogger(AutoGradingService.class);
    
    private final QuestionRepository questionRepository;
    private final ObjectMapper objectMapper;
    
    // Threshold for similarity matching (0.0 to 1.0)
    private static final double SIMILARITY_THRESHOLD = 0.7;
    
    // Pattern for splitting text into words
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\s,;.!?]+");
    
    public AutoGradingService(QuestionRepository questionRepository, ObjectMapper objectMapper) {
        this.questionRepository = questionRepository;
        this.objectMapper = objectMapper;
    }

    
    /**
     * Auto-grade a short answer question
     * Requirements: 7.4, 7.5
     * 
     * @param questionId The question ID
     * @param studentAnswer The student's answer text
     * @return AutoGradingResult with score and details
     */
    public AutoGradingResult autoGradeShortAnswer(Long questionId, String studentAnswer) {
        logger.debug("Auto-grading short answer for question ID: {}", questionId);
        
        // Validate inputs
        if (questionId == null) {
            throw new IllegalArgumentException("ID câu hỏi không được null");
        }
        
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            return createEmptyAnswerResult(questionId);
        }
        
        // Fetch question
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException(questionId));
        
        // Validate question type
        if (question.getType() != Question.QuestionType.SHORT_ANSWER) {
            throw new IllegalArgumentException("Câu hỏi không phải dạng tự luận ngắn");
        }
        
        // Get key points from DetailedAnswer
        List<KeyPoint> keyPoints = getKeyPointsFromDetailedAnswer(question);
        
        // Get model answer
        String modelAnswer = question.getCorrectAnswer();
        
        AutoGradingResult result = new AutoGradingResult();
        result.setQuestionId(questionId);
        result.setStudentAnswer(studentAnswer);
        result.setModelAnswer(modelAnswer);
        result.setMaxPoints(question.getPoints());
        
        if (keyPoints.isEmpty()) {
            // If no key points defined, use simple similarity with model answer
            result = gradeUsingSimilarity(result, studentAnswer, modelAnswer, question.getPoints());
        } else {
            // Grade using key points matching
            result = gradeUsingKeyPoints(result, studentAnswer, keyPoints, question.getPoints());
        }
        
        logger.debug("Auto-grading result for question {}: score={}/{}, matchedKeyPoints={}/{}", 
                questionId, result.getPointsEarned(), result.getMaxPoints(),
                result.getMatchedKeyPointsCount(), result.getTotalKeyPoints());
        
        return result;
    }
    
    /**
     * Keyword matching algorithm
     * Requirements: 7.4
     * 
     * Compares student answer with expected keywords using exact and fuzzy matching
     * 
     * @param studentAnswer The student's answer
     * @param keywords List of expected keywords
     * @return KeywordMatchResult with matched keywords and score
     */
    public KeywordMatchResult keywordMatching(String studentAnswer, List<String> keywords) {
        if (studentAnswer == null || studentAnswer.trim().isEmpty()) {
            return new KeywordMatchResult(Collections.emptyList(), Collections.emptyList(), 0.0);
        }
        
        if (keywords == null || keywords.isEmpty()) {
            return new KeywordMatchResult(Collections.emptyList(), Collections.emptyList(), 0.0);
        }
        
        // Normalize student answer
        String normalizedAnswer = normalizeText(studentAnswer);
        Set<String> answerWords = extractWords(normalizedAnswer);
        
        List<String> matchedKeywords = new ArrayList<>();
        List<String> unmatchedKeywords = new ArrayList<>();
        
        for (String keyword : keywords) {
            String normalizedKeyword = normalizeText(keyword);
            
            // Check for exact match first
            if (containsKeyword(normalizedAnswer, normalizedKeyword)) {
                matchedKeywords.add(keyword);
                continue;
            }
            
            // Check for fuzzy match using similarity
            boolean fuzzyMatched = false;
            Set<String> keywordWords = extractWords(normalizedKeyword);
            
            for (String keywordWord : keywordWords) {
                for (String answerWord : answerWords) {
                    double similarity = similarityScoring(answerWord, keywordWord);
                    if (similarity >= SIMILARITY_THRESHOLD) {
                        fuzzyMatched = true;
                        break;
                    }
                }
                if (fuzzyMatched) break;
            }
            
            if (fuzzyMatched) {
                matchedKeywords.add(keyword);
            } else {
                unmatchedKeywords.add(keyword);
            }
        }
        
        double matchPercentage = keywords.isEmpty() ? 0.0 : 
                (double) matchedKeywords.size() / keywords.size();
        
        return new KeywordMatchResult(matchedKeywords, unmatchedKeywords, matchPercentage);
    }

    
    /**
     * Similarity scoring using Levenshtein distance
     * Requirements: 7.4
     * 
     * Calculates similarity between two strings using normalized Levenshtein distance
     * Returns a value between 0.0 (completely different) and 1.0 (identical)
     * 
     * @param str1 First string
     * @param str2 Second string
     * @return Similarity score between 0.0 and 1.0
     */
    public double similarityScoring(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return 0.0;
        }
        
        // Normalize strings
        String s1 = normalizeText(str1);
        String s2 = normalizeText(str2);
        
        if (s1.isEmpty() && s2.isEmpty()) {
            return 1.0;
        }
        
        if (s1.isEmpty() || s2.isEmpty()) {
            return 0.0;
        }
        
        // Exact match
        if (s1.equals(s2)) {
            return 1.0;
        }
        
        // Calculate Levenshtein distance
        int distance = levenshteinDistance(s1, s2);
        int maxLength = Math.max(s1.length(), s2.length());
        
        // Convert distance to similarity (0.0 to 1.0)
        return 1.0 - ((double) distance / maxLength);
    }
    
    /**
     * Calculate Levenshtein distance between two strings
     * 
     * @param str1 First string
     * @param str2 Second string
     * @return Edit distance (number of insertions, deletions, substitutions)
     */
    private int levenshteinDistance(String str1, String str2) {
        int m = str1.length();
        int n = str2.length();
        
        // Create distance matrix
        int[][] dp = new int[m + 1][n + 1];
        
        // Initialize first column
        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }
        
        // Initialize first row
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }
        
        // Fill the matrix
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int cost = (str1.charAt(i - 1) == str2.charAt(j - 1)) ? 0 : 1;
                
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1,      // deletion
                                 dp[i][j - 1] + 1),     // insertion
                        dp[i - 1][j - 1] + cost         // substitution
                );
            }
        }
        
        return dp[m][n];
    }
    
    /**
     * Calculate score based on key points matched
     * Requirements: 7.5
     * 
     * @param matchedKeyPoints Number of key points matched
     * @param totalKeyPoints Total number of key points
     * @param maxPoints Maximum points for the question
     * @return Calculated score
     */
    public int calculateScore(int matchedKeyPoints, int totalKeyPoints, int maxPoints) {
        if (totalKeyPoints <= 0) {
            return 0;
        }
        
        if (matchedKeyPoints <= 0) {
            return 0;
        }
        
        // Calculate percentage of key points matched
        double matchPercentage = (double) matchedKeyPoints / totalKeyPoints;
        
        // Calculate score based on percentage
        int score = (int) Math.round(matchPercentage * maxPoints);
        
        // Ensure score is within bounds
        return Math.max(0, Math.min(score, maxPoints));
    }

    
    /**
     * Get key points from DetailedAnswer entity
     * Requirements: 7.4, 7.5
     * 
     * @param question The question entity
     * @return List of KeyPoint objects
     */
    private List<KeyPoint> getKeyPointsFromDetailedAnswer(Question question) {
        DetailedAnswer detailedAnswer = question.getDetailedAnswer();
        
        if (detailedAnswer == null || detailedAnswer.getKeyPoints() == null 
                || detailedAnswer.getKeyPoints().trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        try {
            String keyPointsJson = detailedAnswer.getKeyPoints();
            JsonNode rootNode = objectMapper.readTree(keyPointsJson);
            
            List<KeyPoint> keyPoints = new ArrayList<>();
            
            if (rootNode.isArray()) {
                // Format: [{"content": "...", "weight": 1.0, "keywords": ["k1", "k2"]}, ...]
                for (JsonNode node : rootNode) {
                    KeyPoint keyPoint = parseKeyPointNode(node);
                    if (keyPoint != null) {
                        keyPoints.add(keyPoint);
                    }
                }
            } else if (rootNode.isObject()) {
                // Format: {"keyPoints": [...]} or {"1": "...", "2": "..."}
                if (rootNode.has("keyPoints") && rootNode.get("keyPoints").isArray()) {
                    for (JsonNode node : rootNode.get("keyPoints")) {
                        KeyPoint keyPoint = parseKeyPointNode(node);
                        if (keyPoint != null) {
                            keyPoints.add(keyPoint);
                        }
                    }
                } else {
                    // Simple key-value format
                    Iterator<Map.Entry<String, JsonNode>> fields = rootNode.fields();
                    while (fields.hasNext()) {
                        Map.Entry<String, JsonNode> entry = fields.next();
                        String content = entry.getValue().isTextual() ? 
                                entry.getValue().asText() : entry.getValue().toString();
                        keyPoints.add(new KeyPoint(content, 1.0, extractKeywordsFromContent(content)));
                    }
                }
            }
            
            return keyPoints;
            
        } catch (JsonProcessingException e) {
            logger.warn("Failed to parse key points JSON for question {}: {}", 
                    question.getId(), e.getMessage());
            return Collections.emptyList();
        }
    }
    
    /**
     * Parse a single key point node from JSON
     */
    private KeyPoint parseKeyPointNode(JsonNode node) {
        if (node == null) {
            return null;
        }
        
        String content;
        double weight = 1.0;
        List<String> keywords = new ArrayList<>();
        
        if (node.isTextual()) {
            // Simple string format
            content = node.asText();
            keywords = extractKeywordsFromContent(content);
        } else if (node.isObject()) {
            // Object format with content, weight, keywords
            content = node.has("content") ? node.get("content").asText() : 
                      node.has("text") ? node.get("text").asText() : 
                      node.has("point") ? node.get("point").asText() : null;
            
            if (content == null) {
                return null;
            }
            
            if (node.has("weight")) {
                weight = node.get("weight").asDouble(1.0);
            }
            
            if (node.has("keywords") && node.get("keywords").isArray()) {
                for (JsonNode kw : node.get("keywords")) {
                    keywords.add(kw.asText());
                }
            } else {
                keywords = extractKeywordsFromContent(content);
            }
        } else {
            return null;
        }
        
        return new KeyPoint(content, weight, keywords);
    }
    
    /**
     * Extract keywords from content text
     */
    private List<String> extractKeywordsFromContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        // Split into words and filter out common stop words
        Set<String> stopWords = Set.of(
                "là", "và", "của", "có", "được", "trong", "để", "với", "cho", "này",
                "the", "a", "an", "is", "are", "was", "were", "be", "been", "being",
                "have", "has", "had", "do", "does", "did", "will", "would", "could",
                "should", "may", "might", "must", "shall", "can", "need", "dare",
                "to", "of", "in", "for", "on", "with", "at", "by", "from", "as"
        );
        
        return Arrays.stream(WORD_PATTERN.split(content.toLowerCase()))
                .filter(word -> word.length() > 2)
                .filter(word -> !stopWords.contains(word))
                .distinct()
                .collect(Collectors.toList());
    }

    
    /**
     * Grade using key points matching
     */
    private AutoGradingResult gradeUsingKeyPoints(AutoGradingResult result, String studentAnswer,
                                                   List<KeyPoint> keyPoints, int maxPoints) {
        List<KeyPointMatch> keyPointMatches = new ArrayList<>();
        double totalWeight = 0.0;
        double matchedWeight = 0.0;
        
        for (KeyPoint keyPoint : keyPoints) {
            totalWeight += keyPoint.getWeight();
            
            // Check if key point is matched
            KeywordMatchResult matchResult = keywordMatching(studentAnswer, keyPoint.getKeywords());
            
            boolean isMatched = matchResult.getMatchPercentage() >= 0.5; // At least 50% keywords matched
            
            if (isMatched) {
                matchedWeight += keyPoint.getWeight() * matchResult.getMatchPercentage();
            }
            
            keyPointMatches.add(new KeyPointMatch(
                    keyPoint.getContent(),
                    isMatched,
                    matchResult.getMatchPercentage(),
                    matchResult.getMatchedKeywords(),
                    matchResult.getUnmatchedKeywords()
            ));
        }
        
        result.setKeyPointMatches(keyPointMatches);
        result.setTotalKeyPoints(keyPoints.size());
        result.setMatchedKeyPointsCount((int) keyPointMatches.stream().filter(KeyPointMatch::isMatched).count());
        
        // Calculate score based on weighted match
        double matchPercentage = totalWeight > 0 ? matchedWeight / totalWeight : 0.0;
        result.setMatchPercentage(matchPercentage);
        result.setPointsEarned(calculateScore(result.getMatchedKeyPointsCount(), keyPoints.size(), maxPoints));
        
        return result;
    }
    
    /**
     * Grade using simple similarity with model answer
     */
    private AutoGradingResult gradeUsingSimilarity(AutoGradingResult result, String studentAnswer,
                                                    String modelAnswer, int maxPoints) {
        if (modelAnswer == null || modelAnswer.trim().isEmpty()) {
            result.setPointsEarned(0);
            result.setMatchPercentage(0.0);
            result.setKeyPointMatches(Collections.emptyList());
            return result;
        }
        
        // Calculate overall similarity
        double similarity = similarityScoring(studentAnswer, modelAnswer);
        
        // Also check keyword matching with model answer words
        List<String> modelKeywords = extractKeywordsFromContent(modelAnswer);
        KeywordMatchResult keywordMatch = keywordMatching(studentAnswer, modelKeywords);
        
        // Combine similarity and keyword match (weighted average)
        double combinedScore = (similarity * 0.4) + (keywordMatch.getMatchPercentage() * 0.6);
        
        result.setMatchPercentage(combinedScore);
        result.setPointsEarned((int) Math.round(combinedScore * maxPoints));
        result.setTotalKeyPoints(modelKeywords.size());
        result.setMatchedKeyPointsCount(keywordMatch.getMatchedKeywords().size());
        
        // Create a single key point match for the model answer
        List<KeyPointMatch> matches = new ArrayList<>();
        matches.add(new KeyPointMatch(
                modelAnswer,
                combinedScore >= 0.5,
                combinedScore,
                keywordMatch.getMatchedKeywords(),
                keywordMatch.getUnmatchedKeywords()
        ));
        result.setKeyPointMatches(matches);
        
        return result;
    }
    
    /**
     * Create result for empty answer
     */
    private AutoGradingResult createEmptyAnswerResult(Long questionId) {
        AutoGradingResult result = new AutoGradingResult();
        result.setQuestionId(questionId);
        result.setStudentAnswer("");
        result.setPointsEarned(0);
        result.setMaxPoints(0);
        result.setMatchPercentage(0.0);
        result.setTotalKeyPoints(0);
        result.setMatchedKeyPointsCount(0);
        result.setKeyPointMatches(Collections.emptyList());
        return result;
    }
    
    /**
     * Normalize text for comparison
     */
    private String normalizeText(String text) {
        if (text == null) {
            return "";
        }
        
        return text.toLowerCase()
                .trim()
                // Remove Vietnamese diacritics for better matching
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                // Remove extra whitespace
                .replaceAll("\\s+", " ");
    }
    
    /**
     * Extract words from text
     */
    private Set<String> extractWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return Collections.emptySet();
        }
        
        return Arrays.stream(WORD_PATTERN.split(text))
                .filter(word -> !word.isEmpty())
                .collect(Collectors.toSet());
    }
    
    /**
     * Check if text contains keyword (as whole word or phrase)
     */
    private boolean containsKeyword(String text, String keyword) {
        if (text == null || keyword == null) {
            return false;
        }
        
        // Check for exact phrase match
        if (text.contains(keyword)) {
            return true;
        }
        
        // Check for word-by-word match
        Set<String> textWords = extractWords(text);
        Set<String> keywordWords = extractWords(keyword);
        
        return textWords.containsAll(keywordWords);
    }

    
    // ==================== Inner Classes ====================
    
    /**
     * Result of auto-grading a short answer
     */
    public static class AutoGradingResult {
        private Long questionId;
        private String studentAnswer;
        private String modelAnswer;
        private int pointsEarned;
        private int maxPoints;
        private double matchPercentage;
        private int totalKeyPoints;
        private int matchedKeyPointsCount;
        private List<KeyPointMatch> keyPointMatches;
        
        // Getters and Setters
        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }
        
        public String getStudentAnswer() { return studentAnswer; }
        public void setStudentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; }
        
        public String getModelAnswer() { return modelAnswer; }
        public void setModelAnswer(String modelAnswer) { this.modelAnswer = modelAnswer; }
        
        public int getPointsEarned() { return pointsEarned; }
        public void setPointsEarned(int pointsEarned) { this.pointsEarned = pointsEarned; }
        
        public int getMaxPoints() { return maxPoints; }
        public void setMaxPoints(int maxPoints) { this.maxPoints = maxPoints; }
        
        public double getMatchPercentage() { return matchPercentage; }
        public void setMatchPercentage(double matchPercentage) { this.matchPercentage = matchPercentage; }
        
        public int getTotalKeyPoints() { return totalKeyPoints; }
        public void setTotalKeyPoints(int totalKeyPoints) { this.totalKeyPoints = totalKeyPoints; }
        
        public int getMatchedKeyPointsCount() { return matchedKeyPointsCount; }
        public void setMatchedKeyPointsCount(int matchedKeyPointsCount) { this.matchedKeyPointsCount = matchedKeyPointsCount; }
        
        public List<KeyPointMatch> getKeyPointMatches() { return keyPointMatches; }
        public void setKeyPointMatches(List<KeyPointMatch> keyPointMatches) { this.keyPointMatches = keyPointMatches; }
    }
    
    /**
     * Result of keyword matching
     */
    public static class KeywordMatchResult {
        private final List<String> matchedKeywords;
        private final List<String> unmatchedKeywords;
        private final double matchPercentage;
        
        public KeywordMatchResult(List<String> matchedKeywords, List<String> unmatchedKeywords, double matchPercentage) {
            this.matchedKeywords = matchedKeywords;
            this.unmatchedKeywords = unmatchedKeywords;
            this.matchPercentage = matchPercentage;
        }
        
        public List<String> getMatchedKeywords() { return matchedKeywords; }
        public List<String> getUnmatchedKeywords() { return unmatchedKeywords; }
        public double getMatchPercentage() { return matchPercentage; }
    }
    
    /**
     * Represents a key point from the detailed answer
     */
    public static class KeyPoint {
        private final String content;
        private final double weight;
        private final List<String> keywords;
        
        public KeyPoint(String content, double weight, List<String> keywords) {
            this.content = content;
            this.weight = weight;
            this.keywords = keywords;
        }
        
        public String getContent() { return content; }
        public double getWeight() { return weight; }
        public List<String> getKeywords() { return keywords; }
    }
    
    /**
     * Result of matching a single key point
     */
    public static class KeyPointMatch {
        private final String keyPointContent;
        private final boolean matched;
        private final double matchScore;
        private final List<String> matchedKeywords;
        private final List<String> unmatchedKeywords;
        
        public KeyPointMatch(String keyPointContent, boolean matched, double matchScore,
                            List<String> matchedKeywords, List<String> unmatchedKeywords) {
            this.keyPointContent = keyPointContent;
            this.matched = matched;
            this.matchScore = matchScore;
            this.matchedKeywords = matchedKeywords;
            this.unmatchedKeywords = unmatchedKeywords;
        }
        
        public String getKeyPointContent() { return keyPointContent; }
        public boolean isMatched() { return matched; }
        public double getMatchScore() { return matchScore; }
        public List<String> getMatchedKeywords() { return matchedKeywords; }
        public List<String> getUnmatchedKeywords() { return unmatchedKeywords; }
    }
}
