package com.smartlearning.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlearning.dto.vocabulary.*;
import com.smartlearning.entity.*;
import com.smartlearning.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * PracticeEngine generates various types of practice questions for vocabulary review.
 * Supports: MC_MEANING, LISTEN_WRITE, VI_TO_EN, MATCHING, NEGATIVE_RECOGNITION, 
 * SPEED_REVIEW, FILL_BLANK
 */
@Service
public class PracticeEngine {

    private static final int DEFAULT_MC_OPTIONS = 4;
    private static final int DEFAULT_MATCHING_PAIRS = 5;
    private static final int DEFAULT_SPEED_REVIEW_WORDS = 10;
    private static final int SPEED_REVIEW_MIN_TIME = 3;
    private static final int SPEED_REVIEW_MAX_TIME = 5;
    private static final int TYPO_TOLERANCE = 1;

    private final DistractorGenerator distractorGenerator;
    private final VocabularyRepository vocabularyRepository;
    private final PracticeTypeRepository practiceTypeRepository;
    private final PracticeTemplateRepository practiceTemplateRepository;
    private final PracticeSessionRepository practiceSessionRepository;
    private final PracticeAnswerRepository practiceAnswerRepository;
    private final UserVocabularyRepository userVocabularyRepository;
    private final ReviewEngine reviewEngine;
    private final ObjectMapper objectMapper;

    public PracticeEngine(DistractorGenerator distractorGenerator,
                          VocabularyRepository vocabularyRepository,
                          PracticeTypeRepository practiceTypeRepository,
                          PracticeTemplateRepository practiceTemplateRepository,
                          PracticeSessionRepository practiceSessionRepository,
                          PracticeAnswerRepository practiceAnswerRepository,
                          UserVocabularyRepository userVocabularyRepository,
                          ReviewEngine reviewEngine,
                          ObjectMapper objectMapper) {
        this.distractorGenerator = distractorGenerator;
        this.vocabularyRepository = vocabularyRepository;
        this.practiceTypeRepository = practiceTypeRepository;
        this.practiceTemplateRepository = practiceTemplateRepository;
        this.practiceSessionRepository = practiceSessionRepository;
        this.practiceAnswerRepository = practiceAnswerRepository;
        this.userVocabularyRepository = userVocabularyRepository;
        this.reviewEngine = reviewEngine;
        this.objectMapper = objectMapper;
    }

    // ==================== MC_MEANING Practice ====================

    /**
     * Generate MC_MEANING practice question.
     * Displays English word and 4 Vietnamese meaning options.
     * Requirements: 8.1, 8.2, 8.6, 8.7
     *
     * @param vocabulary Target vocabulary word
     * @param userId User ID for personalization
     * @return PracticeQuestionDTO with question and options
     */
    public PracticeQuestionDTO generateMCMeaning(Vocabulary vocabulary, Long userId) {
        if (vocabulary == null) {
            throw new IllegalArgumentException("Vocabulary cannot be null");
        }

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("MC_MEANING");
        question.setVocabulary(VocabularyDTO.fromEntity(vocabulary));
        question.setPrompt("Chọn nghĩa đúng của từ: " + vocabulary.getWord());

        // Generate options: 1 correct + 3 distractors
        List<OptionDTO> options = new ArrayList<>();
        
        // Add correct answer
        String correctId = UUID.randomUUID().toString();
        options.add(new OptionDTO(correctId, vocabulary.getMeaningVi(), true));

        // Generate 3 distractors
        try {
            List<Vocabulary> distractors = distractorGenerator.generateMeaningDistractors(vocabulary, 3);
            for (Vocabulary distractor : distractors) {
                options.add(new OptionDTO(UUID.randomUUID().toString(), distractor.getMeaningVi(), false));
            }
        } catch (IllegalArgumentException e) {
            // Not enough distractors available, try with broader scope
            List<Vocabulary> fallbackDistractors = getFallbackDistractors(vocabulary, 3);
            for (Vocabulary distractor : fallbackDistractors) {
                options.add(new OptionDTO(UUID.randomUUID().toString(), distractor.getMeaningVi(), false));
            }
        }

        // Shuffle options
        Collections.shuffle(options);
        question.setOptions(options);

        return question;
    }

    // ==================== LISTEN_WRITE Practice ====================

    /**
     * Generate LISTEN_WRITE practice question.
     * Plays audio and prompts student to type the word.
     * Requirements: 9.1
     *
     * @param vocabulary Target vocabulary word
     * @return PracticeQuestionDTO with audio URL
     */
    public PracticeQuestionDTO generateListenWrite(Vocabulary vocabulary) {
        if (vocabulary == null) {
            throw new IllegalArgumentException("Vocabulary cannot be null");
        }

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("LISTEN_WRITE");
        question.setVocabulary(VocabularyDTO.fromEntity(vocabulary));
        question.setPrompt("Nghe và viết từ bạn nghe được");
        question.setAudioUrl(vocabulary.getAudioUrl());
        question.setHint(vocabulary.getMeaningVi()); // Vietnamese meaning as hint

        return question;
    }

    // ==================== VI_TO_EN Practice ====================

    /**
     * Generate VI_TO_EN practice question.
     * Displays Vietnamese meaning and 4 English word options.
     * Requirements: 10.1, 10.2, 10.3
     *
     * @param vocabulary Target vocabulary word
     * @param userId User ID for personalization
     * @return PracticeQuestionDTO with question and options
     */
    public PracticeQuestionDTO generateViToEn(Vocabulary vocabulary, Long userId) {
        if (vocabulary == null) {
            throw new IllegalArgumentException("Vocabulary cannot be null");
        }

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("VI_TO_EN");
        question.setVocabulary(VocabularyDTO.fromEntity(vocabulary));
        question.setPrompt("Chọn từ tiếng Anh có nghĩa: " + vocabulary.getMeaningVi());

        // Generate options: 1 correct + 3 distractors
        List<OptionDTO> options = new ArrayList<>();
        
        // Add correct answer
        options.add(new OptionDTO(UUID.randomUUID().toString(), vocabulary.getWord(), true));

        // Generate 3 distractors
        try {
            List<Vocabulary> distractors = distractorGenerator.generateWordDistractors(vocabulary, 3);
            for (Vocabulary distractor : distractors) {
                options.add(new OptionDTO(UUID.randomUUID().toString(), distractor.getWord(), false));
            }
        } catch (IllegalArgumentException e) {
            List<Vocabulary> fallbackDistractors = getFallbackDistractors(vocabulary, 3);
            for (Vocabulary distractor : fallbackDistractors) {
                options.add(new OptionDTO(UUID.randomUUID().toString(), distractor.getWord(), false));
            }
        }

        // Shuffle options
        Collections.shuffle(options);
        question.setOptions(options);

        return question;
    }

    // ==================== MATCHING Practice ====================

    /**
     * Generate MATCHING practice question.
     * Creates 5 word-meaning pairs with shuffled columns.
     * Requirements: 11.1, 11.2, 11.3
     *
     * @param vocabularies List of vocabularies (at least 5)
     * @return PracticeQuestionDTO with matching pairs
     */
    public PracticeQuestionDTO generateMatching(List<Vocabulary> vocabularies) {
        if (vocabularies == null || vocabularies.size() < DEFAULT_MATCHING_PAIRS) {
            throw new IllegalArgumentException("At least " + DEFAULT_MATCHING_PAIRS + " vocabularies required for matching");
        }

        // Take first 5 vocabularies
        List<Vocabulary> selectedVocabs = vocabularies.subList(0, Math.min(DEFAULT_MATCHING_PAIRS, vocabularies.size()));

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("MATCHING");
        question.setPrompt("Ghép từ với nghĩa tương ứng");

        // Create matching pairs
        List<MatchingPairDTO> pairs = new ArrayList<>();
        for (Vocabulary vocab : selectedVocabs) {
            String pairId = UUID.randomUUID().toString();
            pairs.add(new MatchingPairDTO(
                pairId + "_left",
                vocab.getWord(),
                pairId + "_right",
                vocab.getMeaningVi()
            ));
        }

        // Shuffle pairs for display (both columns will be shuffled on frontend)
        Collections.shuffle(pairs);
        question.setMatchingPairs(pairs);

        return question;
    }

    // ==================== NEGATIVE_RECOGNITION Practice ====================

    /**
     * Generate NEGATIVE_RECOGNITION practice question.
     * Displays Vietnamese meaning and 4 English words (3 correct, 1 wrong).
     * Requirements: 12.1, 12.2, 12.3
     *
     * @param vocabulary Target vocabulary word (the correct one)
     * @param userId User ID for personalization
     * @return PracticeQuestionDTO with question and options
     */
    public PracticeQuestionDTO generateNegativeRecognition(Vocabulary vocabulary, Long userId) {
        if (vocabulary == null) {
            throw new IllegalArgumentException("Vocabulary cannot be null");
        }

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("NEGATIVE_RECOGNITION");
        question.setVocabulary(VocabularyDTO.fromEntity(vocabulary));
        question.setPrompt("Từ nào KHÔNG có nghĩa là: " + vocabulary.getMeaningVi() + "?");

        List<OptionDTO> options = new ArrayList<>();

        // Find words with the same meaning (synonyms) - these are correct options
        List<Vocabulary> sameTopicWords = vocabularyRepository.findByTopicIdAndLevelId(
            vocabulary.getTopic().getId(),
            vocabulary.getLevel().getId()
        );

        // Add the target word as a correct option (it HAS the meaning)
        options.add(new OptionDTO(UUID.randomUUID().toString(), vocabulary.getWord(), false));

        // Find 2 more words that could have similar meaning (correct options)
        List<Vocabulary> similarWords = sameTopicWords.stream()
            .filter(v -> !v.getId().equals(vocabulary.getId()))
            .filter(v -> v.getMeaningVi().equalsIgnoreCase(vocabulary.getMeaningVi()) ||
                        v.getMeaningVi().toLowerCase().contains(vocabulary.getMeaningVi().toLowerCase().split(",")[0].trim()))
            .limit(2)
            .collect(Collectors.toList());

        for (Vocabulary similar : similarWords) {
            options.add(new OptionDTO(UUID.randomUUID().toString(), similar.getWord(), false));
        }

        // If we don't have enough similar words, just add the target word variations
        while (options.size() < 3) {
            options.add(new OptionDTO(UUID.randomUUID().toString(), vocabulary.getWord(), false));
        }

        // Add 1 wrong word (different meaning) - this is the correct answer to select
        List<Vocabulary> differentMeaningWords = sameTopicWords.stream()
            .filter(v -> !v.getId().equals(vocabulary.getId()))
            .filter(v -> !v.getMeaningVi().equalsIgnoreCase(vocabulary.getMeaningVi()))
            .limit(1)
            .collect(Collectors.toList());

        if (!differentMeaningWords.isEmpty()) {
            options.add(new OptionDTO(UUID.randomUUID().toString(), differentMeaningWords.get(0).getWord(), true));
        } else {
            // Fallback: use a distractor
            try {
                List<Vocabulary> distractors = distractorGenerator.generateMeaningDistractors(vocabulary, 1);
                options.add(new OptionDTO(UUID.randomUUID().toString(), distractors.get(0).getWord(), true));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Cannot generate negative recognition question: insufficient vocabulary");
            }
        }

        // Shuffle options
        Collections.shuffle(options);
        question.setOptions(options);

        return question;
    }


    // ==================== SPEED_REVIEW Practice ====================

    /**
     * Generate SPEED_REVIEW practice session.
     * Creates 10 word-meaning pairs with 3-5 seconds per word.
     * Requirements: 13.1, 13.2, 13.4, 13.5
     *
     * @param vocabularies List of vocabularies (at least 10)
     * @return PracticeQuestionDTO with speed review data
     */
    public PracticeQuestionDTO generateSpeedReview(List<Vocabulary> vocabularies) {
        if (vocabularies == null || vocabularies.isEmpty()) {
            throw new IllegalArgumentException("Vocabularies cannot be null or empty");
        }

        // Take up to 10 vocabularies
        List<Vocabulary> selectedVocabs = vocabularies.subList(0, Math.min(DEFAULT_SPEED_REVIEW_WORDS, vocabularies.size()));

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("SPEED_REVIEW");
        question.setPrompt("Ôn nhanh: Đúng hay Sai?");
        
        // Random time between 3-5 seconds
        Random random = new Random();
        int maxTime = SPEED_REVIEW_MIN_TIME + random.nextInt(SPEED_REVIEW_MAX_TIME - SPEED_REVIEW_MIN_TIME + 1);
        question.setMaxTime(maxTime);

        // Create options for each word (True/False style)
        List<OptionDTO> options = new ArrayList<>();
        for (Vocabulary vocab : selectedVocabs) {
            // Randomly decide if we show correct or incorrect meaning
            boolean showCorrect = random.nextBoolean();
            String displayMeaning;
            
            if (showCorrect) {
                displayMeaning = vocab.getMeaningVi();
            } else {
                // Get a wrong meaning from another word
                List<Vocabulary> others = vocabularies.stream()
                    .filter(v -> !v.getId().equals(vocab.getId()))
                    .collect(Collectors.toList());
                if (!others.isEmpty()) {
                    displayMeaning = others.get(random.nextInt(others.size())).getMeaningVi();
                } else {
                    displayMeaning = vocab.getMeaningVi();
                    showCorrect = true;
                }
            }
            
            // Option value format: "word|meaning|isCorrectPairing"
            options.add(new OptionDTO(
                vocab.getId().toString(),
                vocab.getWord() + " = " + displayMeaning,
                showCorrect
            ));
        }

        question.setOptions(options);
        return question;
    }

    // ==================== FILL_BLANK Practice ====================

    /**
     * Generate FILL_BLANK practice question.
     * Displays sentence with blank and Vietnamese hint.
     * Requirements: 20.1, 20.2
     *
     * @param vocabulary Target vocabulary word
     * @return PracticeQuestionDTO with fill blank data
     */
    public PracticeQuestionDTO generateFillBlank(Vocabulary vocabulary) {
        if (vocabulary == null) {
            throw new IllegalArgumentException("Vocabulary cannot be null");
        }

        PracticeQuestionDTO question = new PracticeQuestionDTO();
        question.setType("FILL_BLANK");
        question.setVocabulary(VocabularyDTO.fromEntity(vocabulary));

        // Use example sentence if available, otherwise create a simple prompt
        String sentence;
        if (vocabulary.getExampleSentence() != null && !vocabulary.getExampleSentence().isEmpty()) {
            // Replace the word with blank in the example sentence
            sentence = vocabulary.getExampleSentence().replaceAll(
                "(?i)" + vocabulary.getWord(),
                "_____"
            );
        } else {
            sentence = "The word means \"" + vocabulary.getMeaningVi() + "\": _____";
        }

        question.setPrompt(sentence);
        question.setHint(vocabulary.getMeaningVi());

        return question;
    }

    // ==================== Answer Validation ====================

    /**
     * Validate text answer with case-insensitive comparison and optional typo tolerance.
     * Requirements: 9.3, 9.4
     *
     * @param userAnswer User's answer
     * @param correctAnswer Correct answer
     * @param allowTypoTolerance Whether to allow typo tolerance
     * @return true if answer is correct
     */
    public boolean validateTextAnswer(String userAnswer, String correctAnswer, boolean allowTypoTolerance) {
        if (userAnswer == null || correctAnswer == null) {
            return false;
        }

        String normalizedUser = userAnswer.trim().toLowerCase();
        String normalizedCorrect = correctAnswer.trim().toLowerCase();

        // Case-insensitive exact match
        if (normalizedUser.equals(normalizedCorrect)) {
            return true;
        }

        // Typo tolerance using Levenshtein distance
        if (allowTypoTolerance) {
            int distance = calculateLevenshteinDistance(normalizedUser, normalizedCorrect);
            return distance <= TYPO_TOLERANCE;
        }

        return false;
    }

    /**
     * Calculate Levenshtein distance between two strings.
     */
    private int calculateLevenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[s1.length()][s2.length()];
    }

    // ==================== Template Selection ====================

    /**
     * Select practice template based on user difficulty.
     * Requirements: 16.3, 16.4, 16.5, 16.6
     *
     * @param levelId Level ID
     * @param userDifficulty User's difficulty rating (1-4)
     * @return Selected PracticeTemplate or null if none found
     */
    public PracticeTemplate selectTemplate(Long levelId, Integer userDifficulty) {
        if (levelId == null || userDifficulty == null) {
            return null;
        }

        List<PracticeTemplate> templates;

        // Select templates based on difficulty
        if (userDifficulty <= 2) {
            // Easy difficulty: prefer MC_MEANING and MATCHING
            templates = practiceTemplateRepository.findEasyDifficultyTemplates(levelId);
        } else if (userDifficulty == 3) {
            // Medium difficulty: prefer VI_TO_EN
            templates = practiceTemplateRepository.findMediumDifficultyTemplates(levelId);
        } else {
            // Hard difficulty: prefer LISTEN_WRITE and FILL_BLANK
            templates = practiceTemplateRepository.findHardDifficultyTemplates(levelId);
        }

        // Fallback to any template for the difficulty
        if (templates.isEmpty()) {
            templates = practiceTemplateRepository.findByLevelIdAndDifficulty(levelId, userDifficulty);
        }

        // Return random template from available ones
        if (!templates.isEmpty()) {
            return templates.get(new Random().nextInt(templates.size()));
        }

        return null;
    }

    /**
     * Get preferred practice type codes based on difficulty.
     * Returns a weighted list where difficulty-appropriate types appear first,
     * but all active types are included to ensure variety.
     * Requirements: 16.4, 16.5, 16.6
     */
    public List<String> getPreferredPracticeTypes(Integer userDifficulty) {
        List<String> preferredTypes = new ArrayList<>();
        
        // Add difficulty-appropriate types first (higher priority)
        if (userDifficulty == null || userDifficulty <= 2) {
            preferredTypes.addAll(Arrays.asList("MC_MEANING", "MATCHING"));
        } else if (userDifficulty == 3) {
            preferredTypes.addAll(Arrays.asList("VI_TO_EN", "MC_MEANING"));
        } else {
            preferredTypes.addAll(Arrays.asList("LISTEN_WRITE", "FILL_BLANK", "VI_TO_EN"));
        }
        
        // Add other common types for variety (lower priority but still available)
        List<String> otherTypes = Arrays.asList("MC_MEANING", "VI_TO_EN", "MATCHING", "LISTEN_WRITE", "FILL_BLANK");
        for (String type : otherTypes) {
            if (!preferredTypes.contains(type)) {
                preferredTypes.add(type);
            }
        }
        
        return preferredTypes;
    }


    // ==================== Review Session Management ====================

    /**
     * Create a review session with mixed practice types.
     * Requirements: 19.5, 19.6
     *
     * @param user User entity
     * @param wordCount Number of words to review
     * @return ReviewSessionDTO with generated questions
     */
    @Transactional
    public ReviewSessionDTO createReviewSession(User user, int wordCount) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        // Get words due for review
        List<UserVocabulary> wordsForReview = reviewEngine.getWordsForReview(user.getId(), wordCount);
        
        if (wordsForReview.isEmpty()) {
            throw new IllegalArgumentException("No words available for review");
        }

        // Create session
        PracticeSession session = new PracticeSession();
        session.setUser(user);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(wordsForReview.size());
        session = practiceSessionRepository.save(session);

        // Generate questions with mixed practice types
        List<PracticeQuestionDTO> questions = generateMixedQuestions(wordsForReview, user.getId());

        // Create response
        ReviewSessionDTO dto = ReviewSessionDTO.fromEntity(session);
        dto.setQuestions(questions);

        return dto;
    }

    /**
     * Create review session with specific words (for "Review More" functionality).
     * Requirements: 19.8, 19.9
     *
     * @param user User entity
     * @param userVocabularies List of UserVocabulary to include in session
     * @return ReviewSessionDTO with generated questions
     */
    @Transactional
    public ReviewSessionDTO createReviewSessionWithWords(User user, List<UserVocabulary> userVocabularies) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        
        if (userVocabularies == null || userVocabularies.isEmpty()) {
            throw new IllegalArgumentException("No words provided for review session");
        }

        // Create session
        PracticeSession session = new PracticeSession();
        session.setUser(user);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(userVocabularies.size());
        session = practiceSessionRepository.save(session);

        // Generate questions with mixed practice types
        List<PracticeQuestionDTO> questions = generateMixedQuestions(userVocabularies, user.getId());

        // Create response
        ReviewSessionDTO dto = ReviewSessionDTO.fromEntity(session);
        dto.setQuestions(questions);

        return dto;
    }

    /**
     * Generate mixed practice questions for a review session.
     * Ensures at least 2 different practice types are used.
     * Requirements: 19.6
     */
    private List<PracticeQuestionDTO> generateMixedQuestions(List<UserVocabulary> userVocabularies, Long userId) {
        List<PracticeQuestionDTO> questions = new ArrayList<>();
        List<String> activePracticeTypes = getActivePracticeTypeCodes();
        
        if (activePracticeTypes.isEmpty()) {
            activePracticeTypes = Arrays.asList("MC_MEANING", "VI_TO_EN", "LISTEN_WRITE");
        }

        // Track type usage with counts to ensure better distribution
        Map<String, Integer> typeUsageCount = new HashMap<>();
        Random random = new Random();

        for (UserVocabulary uv : userVocabularies) {
            Vocabulary vocab = uv.getVocabulary();
            Integer difficulty = uv.getUserDifficulty();

            // Get preferred types based on difficulty
            List<String> preferredTypes = getPreferredPracticeTypes(difficulty);
            
            // Filter to only active types
            List<String> availableTypes = preferredTypes.stream()
                .filter(activePracticeTypes::contains)
                .collect(Collectors.toList());

            if (availableTypes.isEmpty()) {
                availableTypes = activePracticeTypes;
            }

            // Select a type with better distribution logic
            String selectedType;
            
            // Find the least used types from available types
            int minUsage = typeUsageCount.values().stream()
                .min(Integer::compareTo)
                .orElse(0);
            
            List<String> leastUsedTypes = availableTypes.stream()
                .filter(t -> typeUsageCount.getOrDefault(t, 0) <= minUsage)
                .collect(Collectors.toList());
            
            if (!leastUsedTypes.isEmpty()) {
                // Prefer least used types for better variety
                selectedType = leastUsedTypes.get(random.nextInt(leastUsedTypes.size()));
            } else {
                // Fallback to random selection from available types
                selectedType = availableTypes.get(random.nextInt(availableTypes.size()));
            }

            // Update usage count
            typeUsageCount.put(selectedType, typeUsageCount.getOrDefault(selectedType, 0) + 1);

            // Generate question based on type
            PracticeQuestionDTO question = generateQuestionByType(selectedType, vocab, userId);
            if (question != null) {
                question.setId((long) (questions.size() + 1));
                questions.add(question);
            }
        }

        return questions;
    }

    /**
     * Generate a question based on practice type.
     */
    private PracticeQuestionDTO generateQuestionByType(String type, Vocabulary vocab, Long userId) {
        try {
            switch (type) {
                case "MC_MEANING":
                    return generateMCMeaning(vocab, userId);
                case "VI_TO_EN":
                    return generateViToEn(vocab, userId);
                case "LISTEN_WRITE":
                    return generateListenWrite(vocab);
                case "FILL_BLANK":
                    return generateFillBlank(vocab);
                case "NEGATIVE_RECOGNITION":
                    return generateNegativeRecognition(vocab, userId);
                default:
                    return generateMCMeaning(vocab, userId);
            }
        } catch (Exception e) {
            // Fallback to MC_MEANING if generation fails
            return generateMCMeaning(vocab, userId);
        }
    }

    /**
     * Get list of active practice type codes.
     */
    private List<String> getActivePracticeTypeCodes() {
        return practiceTypeRepository.findByIsActiveTrue().stream()
            .map(PracticeType::getCode)
            .collect(Collectors.toList());
    }

    /**
     * Submit answer for a practice question.
     * The correct answer is determined internally based on the practice type.
     *
     * @param sessionId Session ID
     * @param vocabularyId Vocabulary ID
     * @param practiceTypeCode Practice type code
     * @param userAnswer User's answer
     * @return true if answer is correct
     */
    @Transactional
    public boolean submitAnswer(Long sessionId, Long vocabularyId, String practiceTypeCode, String userAnswer) {
        PracticeSession session = practiceSessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        Vocabulary vocabulary = vocabularyRepository.findById(vocabularyId)
            .orElseThrow(() -> new IllegalArgumentException("Vocabulary not found: " + vocabularyId));

        PracticeType practiceType = practiceTypeRepository.findByCode(practiceTypeCode)
            .orElseThrow(() -> new IllegalArgumentException("Practice type not found: " + practiceTypeCode));

        // Determine the correct answer based on practice type
        String correctAnswer = getCorrectAnswer(vocabulary, practiceTypeCode);

        // Determine if answer is correct
        boolean isCorrect;
        if ("LISTEN_WRITE".equals(practiceTypeCode) || "FILL_BLANK".equals(practiceTypeCode)) {
            isCorrect = validateTextAnswer(userAnswer, correctAnswer, true);
        } else {
            isCorrect = userAnswer != null && userAnswer.equals(correctAnswer);
        }

        // Create answer record
        PracticeAnswer answer = new PracticeAnswer(session, vocabulary, practiceType);
        answer.setUserAnswer(userAnswer);
        answer.setCorrectAnswer(correctAnswer);
        answer.setIsCorrect(isCorrect);
        practiceAnswerRepository.save(answer);

        // Update session stats
        if (isCorrect) {
            session.incrementCorrectAnswers();
        } else {
            session.incrementWrongAnswers();
        }
        practiceSessionRepository.save(session);

        // Update user vocabulary progress
        reviewEngine.updateReviewProgress(session.getUser().getId(), vocabularyId, isCorrect);

        return isCorrect;
    }

    /**
     * Get the correct answer for a vocabulary based on practice type.
     *
     * @param vocabulary The vocabulary word
     * @param practiceTypeCode The practice type code
     * @return The correct answer string
     */
    private String getCorrectAnswer(Vocabulary vocabulary, String practiceTypeCode) {
        switch (practiceTypeCode) {
            case "MC_MEANING":
            case "NEGATIVE_RECOGNITION":
                // For MC questions, the answer is the option ID (handled by frontend)
                return vocabulary.getMeaningVi();
            case "VI_TO_EN":
                return vocabulary.getWord();
            case "LISTEN_WRITE":
            case "FILL_BLANK":
                return vocabulary.getWord();
            case "MATCHING":
                // For matching, validation is done differently
                return vocabulary.getMeaningVi();
            case "SPEED_REVIEW":
                // For speed review, answer is true/false
                return "true";
            default:
                return vocabulary.getWord();
        }
    }

    /**
     * Complete a practice session.
     *
     * @param sessionId Session ID
     * @return PracticeResultDTO with session results
     */
    @Transactional
    public PracticeResultDTO completeSession(Long sessionId) {
        PracticeSession session = practiceSessionRepository.findById(sessionId)
            .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        session.complete();
        practiceSessionRepository.save(session);

        // Build result DTO
        PracticeResultDTO result = new PracticeResultDTO();
        result.setSessionId(session.getId());
        result.setTotalQuestions(session.getTotalQuestions());
        result.setCorrectAnswers(session.getCorrectAnswers());
        result.setWrongAnswers(session.getWrongAnswers());
        result.setScore(session.getScore());

        // Get question results
        List<QuestionResultDTO> questionResults = session.getAnswers().stream()
            .map(this::toQuestionResultDTO)
            .collect(Collectors.toList());
        result.setQuestionResults(questionResults);

        return result;
    }

    private QuestionResultDTO toQuestionResultDTO(PracticeAnswer answer) {
        QuestionResultDTO dto = new QuestionResultDTO();
        dto.setQuestionId(answer.getId());
        dto.setVocabularyId(answer.getVocabulary().getId());
        dto.setWord(answer.getVocabulary().getWord());
        dto.setMeaningVi(answer.getVocabulary().getMeaningVi());
        dto.setQuestionType(answer.getPracticeType().getCode());
        dto.setUserAnswer(answer.getUserAnswer());
        dto.setCorrectAnswer(answer.getCorrectAnswer());
        dto.setIsCorrect(answer.getIsCorrect());
        dto.setTimeTaken(answer.getTimeSpentSeconds());
        return dto;
    }

    // ==================== Helper Methods ====================

    /**
     * Get fallback distractors when not enough are available in the same topic.
     */
    private List<Vocabulary> getFallbackDistractors(Vocabulary target, int count) {
        List<Vocabulary> candidates = vocabularyRepository.findByLevelId(target.getLevel().getId());
        
        return candidates.stream()
            .filter(v -> !v.getId().equals(target.getId()))
            .filter(v -> !v.getMeaningVi().equalsIgnoreCase(target.getMeaningVi()))
            .limit(count)
            .collect(Collectors.toList());
    }
}
