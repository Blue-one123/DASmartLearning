package com.smartlearning.service;

import com.smartlearning.dto.vocabulary.LearningProgressDTO;
import com.smartlearning.entity.*;
import com.smartlearning.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing student learning activities.
 * Implements Requirements: 5.1, 5.6, 5.7, 6.1, 6.2
 */
@Service
@Transactional
public class LearningService {

    private static final Logger logger = LoggerFactory.getLogger(LearningService.class);
    private static final int BASE_INTERVAL_DAYS = 3;

    @Autowired
    private VocabularyRepository vocabularyRepository;

    @Autowired
    private UserVocabularyRepository userVocabularyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VocabularyLevelRepository levelRepository;

    @Autowired
    private VocabularyTopicRepository topicRepository;

    /**
     * Get daily learning words for a student.
     * Returns up to 'count' words that the user has not yet learned.
     * 
     * Requirements: 5.1 - Present 25 new words from selected level and topic
     * Property 11: Daily Learning Word Selection
     * 
     * @param userId The ID of the user
     * @param levelId The ID of the vocabulary level
     * @param topicId The ID of the vocabulary topic
     * @param count Maximum number of words to return (default 25)
     * @return List of unlearned vocabularies
     */
    public List<Vocabulary> getDailyLearningWords(Long userId, Long levelId, Long topicId, int count) {
        logger.info("Getting daily learning words for user {}, level {}, topic {}, count {}", 
                    userId, levelId, topicId, count);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + userId));

        // Validate level exists
        VocabularyLevel level = levelRepository.findById(levelId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + levelId));

        // Validate topic exists
        VocabularyTopic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ đề với ID: " + topicId));

        // Validate topic belongs to level
        if (!topic.getLevel().getId().equals(levelId)) {
            throw new IllegalArgumentException("Chủ đề không thuộc cấp độ đã chọn");
        }

        // Get unlearned vocabularies (not in UserVocabulary table for this user)
        // Ordered by difficulty (easier first) then alphabetically
        List<Vocabulary> unlearnedWords = vocabularyRepository.findUnlearnedVocabularies(
                userId, levelId, topicId, PageRequest.of(0, count));

        logger.info("Found {} unlearned words for user {}", unlearnedWords.size(), userId);

        // If no more words to learn, suggest next topic or level
        if (unlearnedWords.isEmpty()) {
            logger.info("User {} has learned all words in topic {} (level {})", userId, topicId, levelId);
        }

        return unlearnedWords;
    }

    /**
     * Record learning progress when a student completes learning a word.
     * Creates or updates UserVocabulary record with initial learning data.
     * 
     * Requirements: 5.6, 5.7, 6.1, 6.2 - Save userDifficulty, set masteryLevel to LEARNING, record lastLearnedDate
     * Property 12: Learning Progress Recording
     * 
     * @param userId The ID of the user
     * @param vocabularyId The ID of the vocabulary being learned
     * @param userDifficulty The difficulty rating provided by the user (1-4)
     * @return The created or updated UserVocabulary record
     */
    public UserVocabulary recordLearning(Long userId, Long vocabularyId, Integer userDifficulty) {
        logger.info("Recording learning for user {}, vocabulary {}, difficulty {}", 
                    userId, vocabularyId, userDifficulty);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + userId));

        // Validate vocabulary exists
        Vocabulary vocabulary = vocabularyRepository.findById(vocabularyId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy từ vựng với ID: " + vocabularyId));

        // Validate vocabulary is ACTIVE
        if (vocabulary.getStatus() != VocabularyStatus.ACTIVE) {
            throw new IllegalArgumentException("Từ vựng không ở trạng thái ACTIVE");
        }

        // Validate userDifficulty is between 1 and 4
        if (userDifficulty < 1 || userDifficulty > 4) {
            throw new IllegalArgumentException("Độ khó phải từ 1 đến 4");
        }

        // Check if UserVocabulary already exists
        Optional<UserVocabulary> existingOpt = userVocabularyRepository.findByUserIdAndVocabularyId(userId, vocabularyId);

        UserVocabulary userVocabulary;
        if (existingOpt.isPresent()) {
            // Update existing record
            userVocabulary = existingOpt.get();
            logger.info("Updating existing UserVocabulary record ID: {}", userVocabulary.getId());
            
            // Update difficulty and last learned date
            userVocabulary.setUserDifficulty(userDifficulty);
            userVocabulary.setLastLearnedDate(LocalDate.now());
            
            // If it was NEW, move to LEARNING
            if (userVocabulary.getMasteryLevel() == MasteryLevel.NEW) {
                userVocabulary.setMasteryLevel(MasteryLevel.LEARNING);
            }
        } else {
            // Create new record
            userVocabulary = new UserVocabulary();
            userVocabulary.setUser(user);
            userVocabulary.setVocabulary(vocabulary);
            userVocabulary.setUserDifficulty(userDifficulty);
            userVocabulary.setLastLearnedDate(LocalDate.now());
            userVocabulary.setReviewCount(0);
            userVocabulary.setCorrectCount(0);
            userVocabulary.setWrongCount(0);
            userVocabulary.setMasteryLevel(MasteryLevel.LEARNING);
            
            logger.info("Creating new UserVocabulary record for user {} and vocabulary {}", userId, vocabularyId);
        }

        // Calculate next review date based on user difficulty
        // Formula: interval = baseInterval / userDifficulty
        // baseInterval = 3 days
        LocalDate nextReviewDate = calculateNextReviewDate(userDifficulty);
        userVocabulary.setNextReviewDate(nextReviewDate);

        UserVocabulary saved = userVocabularyRepository.save(userVocabulary);
        logger.info("Saved UserVocabulary ID: {}, nextReviewDate: {}", saved.getId(), nextReviewDate);

        return saved;
    }

    /**
     * Get learning progress for a user by level and/or topic.
     * 
     * Requirements: 6.2 - Track learning progress
     * 
     * @param userId The ID of the user
     * @param levelId The ID of the vocabulary level (optional)
     * @param topicId The ID of the vocabulary topic (optional)
     * @return Learning progress statistics
     */
    public LearningProgressDTO getLearningProgress(Long userId, Long levelId, Long topicId) {
        logger.info("Getting learning progress for user {}, level {}, topic {}", userId, levelId, topicId);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + userId));

        String levelName = null;
        String topicName = null;
        Long effectiveLevelId = levelId;

        // Get level name if levelId provided
        if (levelId != null) {
            final Long finalLevelId = levelId;
            VocabularyLevel level = levelRepository.findById(finalLevelId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + finalLevelId));
            levelName = level.getName();
        }

        // Get topic name if topicId provided
        if (topicId != null) {
            final Long finalTopicId = topicId;
            VocabularyTopic topic = topicRepository.findById(finalTopicId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ đề với ID: " + finalTopicId));
            topicName = topic.getName();
            
            // If topic is provided, also get its level
            if (effectiveLevelId == null) {
                effectiveLevelId = topic.getLevel().getId();
                levelName = topic.getLevel().getName();
            }
        }

        // Count total active vocabularies
        int totalWords = 0;
        if (effectiveLevelId != null && topicId != null) {
            totalWords = vocabularyRepository.findByLevelIdAndTopicIdAndStatus(
                    effectiveLevelId, topicId, VocabularyStatus.ACTIVE).size();
        } else if (effectiveLevelId != null) {
            totalWords = vocabularyRepository.findByLevelIdAndStatus(
                    effectiveLevelId, VocabularyStatus.ACTIVE).size();
        } else if (topicId != null) {
            totalWords = vocabularyRepository.findByTopicIdAndStatus(
                    topicId, VocabularyStatus.ACTIVE).size();
        }

        // Get user vocabularies for the specified level/topic
        List<UserVocabulary> userVocabularies;
        if (effectiveLevelId != null && topicId != null) {
            userVocabularies = userVocabularyRepository.findByUserIdAndLevelIdAndTopicId(userId, effectiveLevelId, topicId);
        } else if (effectiveLevelId != null) {
            userVocabularies = userVocabularyRepository.findByUserIdAndLevelId(userId, effectiveLevelId);
        } else if (topicId != null) {
            userVocabularies = userVocabularyRepository.findByUserIdAndTopicId(userId, topicId);
        } else {
            userVocabularies = userVocabularyRepository.findByUserId(userId);
        }

        // Count by mastery level
        int learnedWords = 0;  // All non-NEW words
        int learningWords = 0;
        int reviewingWords = 0;
        int masteredWords = 0;

        for (UserVocabulary uv : userVocabularies) {
            MasteryLevel level = uv.getMasteryLevel();
            if (level != MasteryLevel.NEW) {
                learnedWords++;
            }
            
            switch (level) {
                case LEARNING:
                    learningWords++;
                    break;
                case REVIEWING:
                    reviewingWords++;
                    break;
                case MASTERED:
                    masteredWords++;
                    break;
                default:
                    break;
            }
        }

        LearningProgressDTO progress = new LearningProgressDTO();
        progress.setUserId(userId);
        progress.setLevelId(effectiveLevelId);
        progress.setLevelName(levelName);
        progress.setTopicId(topicId);
        progress.setTopicName(topicName);
        progress.setTotalWords(totalWords);
        progress.setLearnedWords(learnedWords);
        progress.setLearningWords(learningWords);
        progress.setReviewingWords(reviewingWords);
        progress.setMasteredWords(masteredWords);

        logger.info("Progress for user {}: {}/{} words learned ({} learning, {} reviewing, {} mastered)", 
                    userId, learnedWords, totalWords, learningWords, reviewingWords, masteredWords);

        return progress;
    }

    /**
     * Calculate next review date based on user difficulty.
     * Formula: interval = floor(baseInterval / userDifficulty)
     * baseInterval = 3 days
     * 
     * Requirements: 7.1, 7.2 - Spaced repetition interval calculation
     * 
     * @param userDifficulty The difficulty rating (1-4)
     * @return The next review date
     */
    private LocalDate calculateNextReviewDate(Integer userDifficulty) {
        // Formula: interval = baseInterval / userDifficulty
        // userDifficulty 1 (đã biết) -> 3 days
        // userDifficulty 2 (dễ) -> 1-2 days (1.5 rounds to 1)
        // userDifficulty 3 (bình thường) -> 1 day
        // userDifficulty 4 (khó) -> 0-1 days (0.75 rounds to 0, so same day or next day)
        
        int intervalDays = BASE_INTERVAL_DAYS / userDifficulty;
        
        // For difficulty 4, ensure at least same day review (0 days) or next day
        if (intervalDays == 0) {
            intervalDays = 1; // Next day review for very difficult words
        }
        
        return LocalDate.now().plusDays(intervalDays);
    }

    /**
     * Get user vocabulary record for a specific vocabulary.
     * 
     * @param userId The ID of the user
     * @param vocabularyId The ID of the vocabulary
     * @return Optional UserVocabulary record
     */
    public Optional<UserVocabulary> getUserVocabulary(Long userId, Long vocabularyId) {
        return userVocabularyRepository.findByUserIdAndVocabularyId(userId, vocabularyId);
    }

    /**
     * Get all user vocabularies for a specific level.
     * 
     * @param userId The ID of the user
     * @param levelId The ID of the level
     * @return List of UserVocabulary records
     */
    public List<UserVocabulary> getUserVocabulariesByLevel(Long userId, Long levelId) {
        return userVocabularyRepository.findByUserIdAndLevelId(userId, levelId);
    }
}
