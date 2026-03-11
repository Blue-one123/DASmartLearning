package com.smartlearning.service;

import com.smartlearning.entity.MasteryLevel;
import com.smartlearning.entity.PracticeSession;
import com.smartlearning.entity.UserVocabulary;
import com.smartlearning.repository.PracticeSessionRepository;
import com.smartlearning.repository.UserVocabularyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ReviewEngine implements the Spaced Repetition algorithm with Mastery-Based Learning.
 * 
 * Core Features:
 * 1. Spaced Repetition: interval = baseInterval / userDifficulty (baseInterval = 3 days)
 * 2. Mastery Tracking: 10 consecutive correct answers → MASTERED
 * 3. Reset on Error: Any wrong answer resets consecutive count to 0
 * 4. Continuous Review: Words continue appearing until MASTERED (10 correct in a row)
 */
@Service
public class ReviewEngine {

    private static final int MASTERY_THRESHOLD = 10;  // 10 consecutive correct answers for mastery
    
    @Autowired
    private UserVocabularyRepository userVocabularyRepository;
    
    @Autowired
    private PracticeSessionRepository practiceSessionRepository;

    /**
     * Calculate next review date based on user difficulty and correct streak.
     * New streak-based logic:
     * - Easy words (difficulty 1-2): +5 days base
     * - Hard words (difficulty 3-4): +1-2 days base
     * - Streak bonus: +1 day for every 3 consecutive correct answers
     * 
     * @param userDifficulty difficulty rating (1-4)
     * @param correctStreak consecutive correct answers
     * @return next review date
     */
    public LocalDate calculateNextReviewDate(Integer userDifficulty, Integer correctStreak) {
        if (userDifficulty == null || userDifficulty < 1 || userDifficulty > 4) {
            throw new IllegalArgumentException("User difficulty must be between 1 and 4");
        }
        if (correctStreak == null) {
            correctStreak = 0;
        }
        
        // Base interval based on difficulty
        int baseInterval;
        if (userDifficulty <= 2) {
            // Easy words: +5 days
            baseInterval = 5;
        } else if (userDifficulty == 3) {
            // Medium-hard words: +2 days
            baseInterval = 2;
        } else {
            // Hard words: +1 day
            baseInterval = 1;
        }
        
        // Streak bonus: +1 day for every 3 consecutive correct answers
        int streakBonus = correctStreak / 3;
        
        int totalInterval = baseInterval + streakBonus;
        return LocalDate.now().plusDays(totalInterval);
    }

    /**
     * Get words that are due for review.
     * Includes words with nextReviewDate <= today OR not yet mastered.
     * Prioritizes words with higher userDifficulty and earlier nextReviewDate.
     * 
     * @param userId user ID
     * @param count maximum number of words to return
     * @return list of UserVocabulary records due for review
     */
    public List<UserVocabulary> getWordsForReview(Long userId, int count) {
        LocalDate today = LocalDate.now();
        
        // Get all words due for review (not mastered OR due date passed)
        List<UserVocabulary> dueWords = userVocabularyRepository
            .findByUserIdAndNextReviewDateLessThanEqual(userId, today);
        
        // Also include words that are not mastered yet (continuous review)
        List<UserVocabulary> notMasteredWords = userVocabularyRepository
            .findByUserIdAndMasteryLevelNot(userId, MasteryLevel.MASTERED);
        
        // Combine and deduplicate
        dueWords.addAll(notMasteredWords);
        List<UserVocabulary> uniqueWords = dueWords.stream()
            .distinct()
            .collect(Collectors.toList());
        
        // Sort by difficulty (higher first) then by nextReviewDate (earlier first)
        return uniqueWords.stream()
            .sorted((a, b) -> {
                int diffCompare = Integer.compare(b.getUserDifficulty(), a.getUserDifficulty());
                if (diffCompare != 0) {
                    return diffCompare;
                }
                LocalDate dateA = a.getNextReviewDate() != null ? a.getNextReviewDate() : LocalDate.now();
                LocalDate dateB = b.getNextReviewDate() != null ? b.getNextReviewDate() : LocalDate.now();
                return dateA.compareTo(dateB);
            })
            .limit(count)
            .collect(Collectors.toList());
    }

    /**
     * Update review progress after student answers a question.
     * 
     * @param userId user ID
     * @param vocabularyId vocabulary ID
     * @param isCorrect whether the answer was correct
     */
    @Transactional
    public void updateReviewProgress(Long userId, Long vocabularyId, boolean isCorrect) {
        UserVocabulary userVocab = userVocabularyRepository
            .findByUserIdAndVocabularyId(userId, vocabularyId)
            .orElseThrow(() -> new IllegalArgumentException(
                "UserVocabulary not found for user " + userId + " and vocabulary " + vocabularyId));
        
        if (isCorrect) {
            processCorrectAnswer(userVocab);
        } else {
            processWrongAnswer(userVocab);
        }
        
        // Update mastery level
        userVocab.setMasteryLevel(calculateMasteryLevel(userVocab));
        
        userVocabularyRepository.save(userVocab);
    }

    /**
     * Process correct answer: increment consecutive correct count and correct streak.
     * If reaches 10 consecutive correct answers, mark as MASTERED.
     * 
     * @param userVocab UserVocabulary record
     */
    public void processCorrectAnswer(UserVocabulary userVocab) {
        userVocab.setCorrectCount(userVocab.getCorrectCount() + 1);
        userVocab.setReviewCount(userVocab.getReviewCount() + 1);
        
        // Increment consecutive correct count (for mastery tracking)
        userVocab.setConsecutiveCorrectCount(userVocab.getConsecutiveCorrectCount() + 1);
        
        // Increment correct streak (for interval calculation)
        userVocab.incrementCorrectStreak();
        
        // Check if reached mastery threshold (10 consecutive correct)
        if (userVocab.getConsecutiveCorrectCount() >= MASTERY_THRESHOLD) {
            userVocab.setMasteryLevel(MasteryLevel.MASTERED);
            // Set next review far in the future for mastered words
            userVocab.setNextReviewDate(LocalDate.now().plusDays(30));
        } else {
            // Calculate next review date based on difficulty and streak
            LocalDate nextReview = calculateNextReviewDate(
                userVocab.getUserDifficulty(), 
                userVocab.getCorrectStreak()
            );
            userVocab.setNextReviewDate(nextReview);
        }
        
        userVocab.setLastLearnedDate(LocalDate.now());
    }

    /**
     * Process wrong answer: reset consecutive correct count and correct streak to 0.
     * Increase difficulty and schedule immediate review.
     * 
     * @param userVocab UserVocabulary record
     */
    public void processWrongAnswer(UserVocabulary userVocab) {
        userVocab.setWrongCount(userVocab.getWrongCount() + 1);
        userVocab.setReviewCount(userVocab.getReviewCount() + 1);
        
        // CRITICAL: Reset consecutive correct count to 0 on any wrong answer
        userVocab.setConsecutiveCorrectCount(0);
        
        // CRITICAL: Reset correct streak to 0 on any wrong answer
        userVocab.resetCorrectStreak();
        
        // Increase difficulty (max 4)
        int newDifficulty = Math.min(userVocab.getUserDifficulty() + 1, 4);
        userVocab.setUserDifficulty(newDifficulty);
        
        // Reset review to tomorrow for immediate practice
        userVocab.setNextReviewDate(LocalDate.now().plusDays(1));
        userVocab.setLastLearnedDate(LocalDate.now());
        
        // Downgrade mastery level if was mastered
        if (userVocab.getMasteryLevel() == MasteryLevel.MASTERED) {
            userVocab.setMasteryLevel(MasteryLevel.REVIEWING);
        }
    }

    /**
     * Calculate mastery level based on consecutive correct count.
     * 
     * New Rules (Mastery-Based Learning):
     * - NEW: reviewCount = 0
     * - LEARNING: reviewCount < 3
     * - REVIEWING: consecutiveCorrectCount < 10
     * - MASTERED: consecutiveCorrectCount >= 10
     * 
     * @param userVocabulary UserVocabulary record
     * @return calculated mastery level
     */
    public MasteryLevel calculateMasteryLevel(UserVocabulary userVocabulary) {
        int reviewCount = userVocabulary.getReviewCount();
        int consecutiveCorrect = userVocabulary.getConsecutiveCorrectCount();
        
        if (reviewCount == 0) {
            return MasteryLevel.NEW;
        }
        
        if (reviewCount < 3) {
            return MasteryLevel.LEARNING;
        }
        
        // Mastery is achieved by 10 consecutive correct answers
        if (consecutiveCorrect >= MASTERY_THRESHOLD) {
            return MasteryLevel.MASTERED;
        }
        
        return MasteryLevel.REVIEWING;
    }

    /**
     * Process self-assessment and adjust difficulty.
     * 
     * @param userId user ID
     * @param vocabularyId vocabulary ID
     * @param assessment assessment value: "remembered", "unsure", "forgot"
     */
    @Transactional
    public void processSelfAssessment(Long userId, Long vocabularyId, String assessment) {
        UserVocabulary userVocab = userVocabularyRepository
            .findByUserIdAndVocabularyId(userId, vocabularyId)
            .orElseThrow(() -> new IllegalArgumentException(
                "UserVocabulary not found for user " + userId + " and vocabulary " + vocabularyId));
        
        int currentDifficulty = userVocab.getUserDifficulty();
        
        switch (assessment.toLowerCase()) {
            case "remembered":
                // Decrease difficulty (min 1)
                userVocab.setUserDifficulty(Math.max(currentDifficulty - 1, 1));
                break;
            case "forgot":
                // Increase difficulty (max 4)
                userVocab.setUserDifficulty(Math.min(currentDifficulty + 1, 4));
                break;
            case "unsure":
                // Keep current difficulty
                break;
            default:
                throw new IllegalArgumentException("Invalid assessment: " + assessment);
        }
        
        // Recalculate next review date based on updated difficulty
        LocalDate nextReview = calculateNextReviewDate(
            userVocab.getUserDifficulty(), 
            userVocab.getCorrectStreak()
        );
        userVocab.setNextReviewDate(nextReview);
        
        userVocabularyRepository.save(userVocab);
    }

    /**
     * Update user difficulty manually.
     * 
     * @param userId user ID
     * @param vocabularyId vocabulary ID
     * @param newDifficulty new difficulty value (1-4)
     */
    @Transactional
    public void updateUserDifficulty(Long userId, Long vocabularyId, Integer newDifficulty) {
        if (newDifficulty == null || newDifficulty < 1 || newDifficulty > 4) {
            throw new IllegalArgumentException("Difficulty must be between 1 and 4");
        }
        
        UserVocabulary userVocab = userVocabularyRepository
            .findByUserIdAndVocabularyId(userId, vocabularyId)
            .orElseThrow(() -> new IllegalArgumentException(
                "UserVocabulary not found for user " + userId + " and vocabulary " + vocabularyId));
        
        userVocab.setUserDifficulty(newDifficulty);
        
        // Recalculate next review date
        LocalDate nextReview = calculateNextReviewDate(
            newDifficulty, 
            userVocab.getCorrectStreak()
        );
        userVocab.setNextReviewDate(nextReview);
        
        userVocabularyRepository.save(userVocab);
    }

    /**
     * Get words for "Review More" functionality.
     * Excludes words completed successfully in previous session.
     * Includes failed words and overdue words.
     * Limited to 30 words.
     * 
     * Requirements: 19.8, 19.9
     * 
     * @param userId user ID
     * @param previousSessionId ID of previous session (to get completed/failed words)
     * @param count maximum number of words to return (default 30)
     * @return list of UserVocabulary records for review more
     */
    @Transactional(readOnly = true)
    public List<UserVocabulary> getReviewMoreWords(Long userId, Long previousSessionId, int count) {
        LocalDate today = LocalDate.now();
        
        // Get previous session to extract completed and failed words
        PracticeSession previousSession = practiceSessionRepository.findById(previousSessionId)
            .orElse(null);
        
        List<Long> completedWordIds = new ArrayList<>();
        List<Long> failedWordIds = new ArrayList<>();
        
        if (previousSession != null) {
            completedWordIds = previousSession.getCompletedWordsList();
            failedWordIds = previousSession.getFailedWordsList();
        }
        
        // Get all overdue words (nextReviewDate <= today)
        List<UserVocabulary> overdueWords = userVocabularyRepository
            .findByUserIdAndNextReviewDateLessThanEqual(userId, today);
        
        // Filter out words that were completed successfully in previous session
        List<Long> finalCompletedWordIds = completedWordIds;
        List<UserVocabulary> filteredWords = overdueWords.stream()
            .filter(uv -> !finalCompletedWordIds.contains(uv.getVocabulary().getId()))
            .collect(Collectors.toList());
        
        // Add failed words from previous session (they should be prioritized)
        List<Long> finalFailedWordIds = failedWordIds;
        List<UserVocabulary> failedWords = filteredWords.stream()
            .filter(uv -> finalFailedWordIds.contains(uv.getVocabulary().getId()))
            .collect(Collectors.toList());
        
        List<UserVocabulary> otherWords = filteredWords.stream()
            .filter(uv -> !finalFailedWordIds.contains(uv.getVocabulary().getId()))
            .collect(Collectors.toList());
        
        // Combine: failed words first, then other overdue words
        List<UserVocabulary> result = new ArrayList<>();
        result.addAll(failedWords);
        result.addAll(otherWords);
        
        // Sort by difficulty (higher first) then by nextReviewDate (earlier first)
        result = result.stream()
            .sorted((a, b) -> {
                int diffCompare = Integer.compare(b.getUserDifficulty(), a.getUserDifficulty());
                if (diffCompare != 0) {
                    return diffCompare;
                }
                LocalDate dateA = a.getNextReviewDate() != null ? a.getNextReviewDate() : LocalDate.now();
                LocalDate dateB = b.getNextReviewDate() != null ? b.getNextReviewDate() : LocalDate.now();
                return dateA.compareTo(dateB);
            })
            .limit(count)
            .collect(Collectors.toList());
        
        return result;
    }
}
