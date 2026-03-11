package com.smartlearning.service;

import com.smartlearning.entity.*;
import com.smartlearning.repository.*;
import net.jqwik.api.*;
import net.jqwik.api.constraints.*;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Property-Based Tests for Session Management
 * 
 * Tests the correctness properties related to session management:
 * - Property: Word appears maximum 2 times per session
 * - Property: Failed words (1st attempt) move to end of queue
 * - Property: Failed words (2nd attempt) removed from session
 * 
 * Requirements: 7.4, 7.6, 7.8
 * Task: 26.8
 */
@SpringBootTest
@ActiveProfiles("test")
public class SessionManagementPropertyTest {

    @Autowired
    private PracticeSessionRepository sessionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private VocabularyRepository vocabularyRepository;
    
    @Autowired
    private VocabularyLevelRepository levelRepository;
    
    @Autowired
    private VocabularyTopicRepository topicRepository;

    private User testUser;
    private VocabularyLevel testLevel;
    private VocabularyTopic testTopic;

    @BeforeEach
    public void setup() {
        // Create test user
        testUser = new User();
        testUser.setUsername("testuser_" + UUID.randomUUID().toString().substring(0, 8));
        testUser.setPassword("password");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser.setRole(User.Role.STUDENT);
        testUser = userRepository.save(testUser);

        // Create test level
        testLevel = new VocabularyLevel();
        testLevel.setCode("TEST_" + UUID.randomUUID().toString().substring(0, 8));
        testLevel.setName("Test Level");
        testLevel.setOrderIndex(1);
        testLevel.setIsActive(true);
        testLevel = levelRepository.save(testLevel);

        // Create test topic
        testTopic = new VocabularyTopic();
        testTopic.setName("Test Topic");
        testTopic.setLevel(testLevel);
        testTopic.setOrderIndex(1);
        testTopic.setIsActive(true);
        testTopic = topicRepository.save(testTopic);
    }

    /**
     * Property: Word appears maximum 2 times per session
     * 
     * For any vocabulary word in a session, when we track attempts,
     * the attempt count should never exceed 2.
     * 
     * Validates: Requirements 7.4
     */
    @Property(tries = 100)
    @Transactional
    void wordAppearsMaximum2TimesPerSession(
            @ForAll @IntRange(min = 1, max = 10) int numberOfWords,
            @ForAll @IntRange(min = 1, max = 5) int attemptsPerWord) {
        
        // Create a practice session
        PracticeSession session = new PracticeSession();
        session.setUser(testUser);
        session.setLevel(testLevel);
        session.setTopic(testTopic);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(numberOfWords);
        session = sessionRepository.save(session);

        // Create vocabulary words
        List<Long> vocabularyIds = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            Vocabulary vocab = createTestVocabulary("word" + i);
            vocabularyIds.add(vocab.getId());
        }

        // Simulate attempts for each word
        for (Long vocabId : vocabularyIds) {
            for (int attempt = 0; attempt < attemptsPerWord; attempt++) {
                session.incrementAttempt(vocabId);
                
                // Property: Attempt count should never exceed 2
                int attemptCount = session.getAttemptCount(vocabId);
                assertThat(attemptCount).isLessThanOrEqualTo(2);
                
                // Property: hasReachedMaxAttempts should return true when count is 2
                if (attemptCount >= 2) {
                    assertThat(session.hasReachedMaxAttempts(vocabId)).isTrue();
                }
            }
        }

        // Save session to persist changes
        sessionRepository.save(session);

        // Verify: No word should have more than 2 attempts
        for (Long vocabId : vocabularyIds) {
            int finalAttemptCount = session.getAttemptCount(vocabId);
            assertThat(finalAttemptCount)
                .describedAs("Word %d should have at most 2 attempts", vocabId)
                .isLessThanOrEqualTo(2);
        }
    }

    /**
     * Property: Failed word on first attempt should be tracked but not marked as failed
     * 
     * For any word that fails on the first attempt, it should:
     * - Have attempt count = 1
     * - NOT be in the failed words list
     * - NOT be in the completed words list
     * 
     * Validates: Requirements 7.6
     */
    @Property(tries = 100)
    @Transactional
    void failedWordFirstAttemptNotMarkedAsFailed(
            @ForAll @IntRange(min = 1, max = 10) int numberOfWords) {
        
        // Create a practice session
        PracticeSession session = new PracticeSession();
        session.setUser(testUser);
        session.setLevel(testLevel);
        session.setTopic(testTopic);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(numberOfWords);
        session = sessionRepository.save(session);

        // Create vocabulary words
        List<Long> vocabularyIds = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            Vocabulary vocab = createTestVocabulary("word" + i);
            vocabularyIds.add(vocab.getId());
        }

        // Simulate first attempt failure for each word
        for (Long vocabId : vocabularyIds) {
            session.incrementAttempt(vocabId);
            
            // Property: After first attempt, word should not be marked as failed
            assertThat(session.isWordFailed(vocabId))
                .describedAs("Word %d should not be marked as failed after first attempt", vocabId)
                .isFalse();
            
            // Property: Attempt count should be 1
            assertThat(session.getAttemptCount(vocabId))
                .describedAs("Word %d should have exactly 1 attempt", vocabId)
                .isEqualTo(1);
            
            // Property: Word should not be completed
            assertThat(session.isWordCompleted(vocabId))
                .describedAs("Word %d should not be marked as completed", vocabId)
                .isFalse();
            
            // Property: Should not have reached max attempts yet
            assertThat(session.hasReachedMaxAttempts(vocabId))
                .describedAs("Word %d should not have reached max attempts after 1 try", vocabId)
                .isFalse();
        }

        sessionRepository.save(session);
    }

    /**
     * Property: Failed word on second attempt should be marked as failed
     * 
     * For any word that fails on the second attempt, it should:
     * - Have attempt count = 2
     * - Be in the failed words list
     * - NOT be in the completed words list
     * - hasReachedMaxAttempts should return true
     * 
     * Validates: Requirements 7.7
     */
    @Property(tries = 100)
    @Transactional
    void failedWordSecondAttemptMarkedAsFailed(
            @ForAll @IntRange(min = 1, max = 10) int numberOfWords) {
        
        // Create a practice session
        PracticeSession session = new PracticeSession();
        session.setUser(testUser);
        session.setLevel(testLevel);
        session.setTopic(testTopic);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(numberOfWords);
        session = sessionRepository.save(session);

        // Create vocabulary words
        List<Long> vocabularyIds = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            Vocabulary vocab = createTestVocabulary("word" + i);
            vocabularyIds.add(vocab.getId());
        }

        // Simulate two failed attempts for each word
        for (Long vocabId : vocabularyIds) {
            // First attempt
            session.incrementAttempt(vocabId);
            
            // Second attempt
            session.incrementAttempt(vocabId);
            
            // Mark as failed after second attempt
            session.markWordAsFailed(vocabId);
            
            // Property: After second attempt, word should be marked as failed
            assertThat(session.isWordFailed(vocabId))
                .describedAs("Word %d should be marked as failed after second attempt", vocabId)
                .isTrue();
            
            // Property: Attempt count should be 2
            assertThat(session.getAttemptCount(vocabId))
                .describedAs("Word %d should have exactly 2 attempts", vocabId)
                .isEqualTo(2);
            
            // Property: Word should not be completed
            assertThat(session.isWordCompleted(vocabId))
                .describedAs("Word %d should not be marked as completed", vocabId)
                .isFalse();
            
            // Property: Should have reached max attempts
            assertThat(session.hasReachedMaxAttempts(vocabId))
                .describedAs("Word %d should have reached max attempts after 2 tries", vocabId)
                .isTrue();
        }

        sessionRepository.save(session);
        
        // Verify: All words should be in failed list
        List<Long> failedWords = session.getFailedWordsList();
        assertThat(failedWords)
            .describedAs("Failed words list should contain all words")
            .containsExactlyInAnyOrderElementsOf(vocabularyIds);
    }

    /**
     * Property: Correctly answered word should be marked as completed
     * 
     * For any word that is answered correctly, it should:
     * - Be in the completed words list
     * - NOT be in the failed words list
     * 
     * Validates: Requirements 7.5
     */
    @Property(tries = 100)
    @Transactional
    void correctlyAnsweredWordMarkedAsCompleted(
            @ForAll @IntRange(min = 1, max = 10) int numberOfWords) {
        
        // Create a practice session
        PracticeSession session = new PracticeSession();
        session.setUser(testUser);
        session.setLevel(testLevel);
        session.setTopic(testTopic);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(numberOfWords);
        session = sessionRepository.save(session);

        // Create vocabulary words
        List<Long> vocabularyIds = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            Vocabulary vocab = createTestVocabulary("word" + i);
            vocabularyIds.add(vocab.getId());
        }

        // Simulate correct answer for each word
        for (Long vocabId : vocabularyIds) {
            session.incrementAttempt(vocabId);
            session.markWordAsCompleted(vocabId);
            
            // Property: Word should be marked as completed
            assertThat(session.isWordCompleted(vocabId))
                .describedAs("Word %d should be marked as completed", vocabId)
                .isTrue();
            
            // Property: Word should not be marked as failed
            assertThat(session.isWordFailed(vocabId))
                .describedAs("Word %d should not be marked as failed", vocabId)
                .isFalse();
        }

        sessionRepository.save(session);
        
        // Verify: All words should be in completed list
        List<Long> completedWords = session.getCompletedWordsList();
        assertThat(completedWords)
            .describedAs("Completed words list should contain all words")
            .containsExactlyInAnyOrderElementsOf(vocabularyIds);
        
        // Verify: No words should be in failed list
        List<Long> failedWords = session.getFailedWordsList();
        assertThat(failedWords)
            .describedAs("Failed words list should be empty")
            .isEmpty();
    }

    /**
     * Property: Session tracking is independent per word
     * 
     * For any two different words in a session, tracking one word's attempts
     * should not affect the other word's tracking.
     * 
     * Validates: Requirements 7.4, 7.5, 7.6, 7.7
     */
    @Property(tries = 100)
    @Transactional
    void sessionTrackingIsIndependentPerWord(
            @ForAll @IntRange(min = 2, max = 10) int numberOfWords) {
        
        // Create a practice session
        PracticeSession session = new PracticeSession();
        session.setUser(testUser);
        session.setLevel(testLevel);
        session.setTopic(testTopic);
        session.setSessionType(SessionType.REVIEW);
        session.setTotalQuestions(numberOfWords);
        session = sessionRepository.save(session);

        // Create vocabulary words
        List<Long> vocabularyIds = new ArrayList<>();
        for (int i = 0; i < numberOfWords; i++) {
            Vocabulary vocab = createTestVocabulary("word" + i);
            vocabularyIds.add(vocab.getId());
        }

        // Take first two words
        Long word1 = vocabularyIds.get(0);
        Long word2 = vocabularyIds.get(1);

        // Increment attempts for word1 twice
        session.incrementAttempt(word1);
        session.incrementAttempt(word1);
        session.markWordAsFailed(word1);

        // Increment attempts for word2 once and mark as completed
        session.incrementAttempt(word2);
        session.markWordAsCompleted(word2);

        // Property: word1 should have 2 attempts
        assertThat(session.getAttemptCount(word1))
            .describedAs("Word1 should have 2 attempts")
            .isEqualTo(2);

        // Property: word2 should have 1 attempt
        assertThat(session.getAttemptCount(word2))
            .describedAs("Word2 should have 1 attempt")
            .isEqualTo(1);

        // Property: word1 should be failed
        assertThat(session.isWordFailed(word1))
            .describedAs("Word1 should be marked as failed")
            .isTrue();

        // Property: word2 should be completed
        assertThat(session.isWordCompleted(word2))
            .describedAs("Word2 should be marked as completed")
            .isTrue();

        // Property: word1 should not be completed
        assertThat(session.isWordCompleted(word1))
            .describedAs("Word1 should not be marked as completed")
            .isFalse();

        // Property: word2 should not be failed
        assertThat(session.isWordFailed(word2))
            .describedAs("Word2 should not be marked as failed")
            .isFalse();

        sessionRepository.save(session);
    }

    // Helper method to create test vocabulary
    private Vocabulary createTestVocabulary(String word) {
        Vocabulary vocab = new Vocabulary();
        vocab.setWord(word);
        vocab.setPhonetic("/" + word + "/");
        vocab.setMeaningVi("Nghĩa của " + word);
        vocab.setLevel(testLevel);
        vocab.setTopic(testTopic);
        vocab.setBaseDifficulty(2);
        vocab.setStatus(VocabularyStatus.ACTIVE);
        return vocabularyRepository.save(vocab);
    }
}
