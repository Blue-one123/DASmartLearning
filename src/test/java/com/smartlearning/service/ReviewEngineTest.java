package com.smartlearning.service;

import com.smartlearning.entity.MasteryLevel;
import com.smartlearning.entity.User;
import com.smartlearning.entity.UserVocabulary;
import com.smartlearning.entity.Vocabulary;
import com.smartlearning.entity.VocabularyLevel;
import com.smartlearning.entity.VocabularyTopic;
import com.smartlearning.repository.UserVocabularyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewEngineTest {

    @Mock
    private UserVocabularyRepository userVocabularyRepository;

    @InjectMocks
    private ReviewEngine reviewEngine;

    private User testUser;
    private Vocabulary testVocabulary;
    private UserVocabulary testUserVocabulary;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");

        VocabularyLevel level = new VocabularyLevel();
        level.setId(1L);
        level.setCode("CAP1");

        VocabularyTopic topic = new VocabularyTopic();
        topic.setId(1L);
        topic.setName("School");

        testVocabulary = new Vocabulary();
        testVocabulary.setId(1L);
        testVocabulary.setWord("hello");
        testVocabulary.setLevel(level);
        testVocabulary.setTopic(topic);

        testUserVocabulary = new UserVocabulary();
        testUserVocabulary.setId(1L);
        testUserVocabulary.setUser(testUser);
        testUserVocabulary.setVocabulary(testVocabulary);
        testUserVocabulary.setUserDifficulty(2);
        testUserVocabulary.setReviewCount(0);
        testUserVocabulary.setCorrectCount(0);
        testUserVocabulary.setWrongCount(0);
        testUserVocabulary.setLastLearnedDate(LocalDate.now());
        testUserVocabulary.setNextReviewDate(LocalDate.now());
        testUserVocabulary.setMasteryLevel(MasteryLevel.NEW);
    }

    @Test
    void testCalculateNextReviewDate_Difficulty1() {
        // Difficulty 1-2 (easy): +5 days base, no streak bonus
        LocalDate result = reviewEngine.calculateNextReviewDate(1, 0);
        assertEquals(LocalDate.now().plusDays(5), result);
    }

    @Test
    void testCalculateNextReviewDate_Difficulty2() {
        // Difficulty 2 (easy): +5 days base, no streak bonus
        LocalDate result = reviewEngine.calculateNextReviewDate(2, 0);
        assertEquals(LocalDate.now().plusDays(5), result);
    }

    @Test
    void testCalculateNextReviewDate_Difficulty3() {
        // Difficulty 3 (hard): +1 day base, no streak bonus
        LocalDate result = reviewEngine.calculateNextReviewDate(3, 0);
        assertEquals(LocalDate.now().plusDays(1), result);
    }

    @Test
    void testCalculateNextReviewDate_Difficulty4() {
        // Difficulty 4 (hard): +1 day base, no streak bonus
        LocalDate result = reviewEngine.calculateNextReviewDate(4, 0);
        assertEquals(LocalDate.now().plusDays(1), result);
    }

    @Test
    void testCalculateNextReviewDate_InvalidDifficulty() {
        assertThrows(IllegalArgumentException.class, () -> reviewEngine.calculateNextReviewDate(0, 0));
        assertThrows(IllegalArgumentException.class, () -> reviewEngine.calculateNextReviewDate(5, 0));
        assertThrows(IllegalArgumentException.class, () -> reviewEngine.calculateNextReviewDate(null, 0));
    }

    @Test
    void testGetWordsForReview_SortsByDifficultyAndDate() {
        UserVocabulary easy = createUserVocabulary(1L, 1, LocalDate.now().minusDays(5));
        UserVocabulary medium = createUserVocabulary(2L, 2, LocalDate.now().minusDays(3));
        UserVocabulary hard = createUserVocabulary(3L, 4, LocalDate.now().minusDays(1));

        when(userVocabularyRepository.findByUserIdAndNextReviewDateLessThanEqual(eq(1L), any(LocalDate.class)))
            .thenReturn(Arrays.asList(easy, medium, hard));

        List<UserVocabulary> result = reviewEngine.getWordsForReview(1L, 10);

        assertEquals(3, result.size());
        // Should be sorted by difficulty (higher first)
        assertEquals(4, result.get(0).getUserDifficulty());
        assertEquals(2, result.get(1).getUserDifficulty());
        assertEquals(1, result.get(2).getUserDifficulty());
    }

    @Test
    void testGetWordsForReview_LimitsCount() {
        UserVocabulary word1 = createUserVocabulary(1L, 2, LocalDate.now());
        UserVocabulary word2 = createUserVocabulary(2L, 2, LocalDate.now());
        UserVocabulary word3 = createUserVocabulary(3L, 2, LocalDate.now());

        when(userVocabularyRepository.findByUserIdAndNextReviewDateLessThanEqual(eq(1L), any(LocalDate.class)))
            .thenReturn(Arrays.asList(word1, word2, word3));

        List<UserVocabulary> result = reviewEngine.getWordsForReview(1L, 2);

        assertEquals(2, result.size());
    }

    @Test
    void testProcessCorrectAnswer() {
        testUserVocabulary.setUserDifficulty(2);
        testUserVocabulary.setCorrectCount(0);
        testUserVocabulary.setReviewCount(0);

        reviewEngine.processCorrectAnswer(testUserVocabulary);

        assertEquals(1, testUserVocabulary.getCorrectCount());
        assertEquals(1, testUserVocabulary.getReviewCount());
        assertEquals(LocalDate.now().plusDays(1), testUserVocabulary.getNextReviewDate());
        assertEquals(LocalDate.now(), testUserVocabulary.getLastLearnedDate());
    }

    @Test
    void testProcessWrongAnswer() {
        testUserVocabulary.setUserDifficulty(2);
        testUserVocabulary.setWrongCount(0);
        testUserVocabulary.setReviewCount(0);

        reviewEngine.processWrongAnswer(testUserVocabulary);

        assertEquals(1, testUserVocabulary.getWrongCount());
        assertEquals(1, testUserVocabulary.getReviewCount());
        assertEquals(3, testUserVocabulary.getUserDifficulty()); // Increased by 1
        assertEquals(LocalDate.now(), testUserVocabulary.getNextReviewDate());
        assertEquals(LocalDate.now(), testUserVocabulary.getLastLearnedDate());
    }

    @Test
    void testProcessWrongAnswer_MaxDifficulty() {
        testUserVocabulary.setUserDifficulty(4);
        testUserVocabulary.setWrongCount(0);

        reviewEngine.processWrongAnswer(testUserVocabulary);

        assertEquals(4, testUserVocabulary.getUserDifficulty()); // Should not exceed 4
    }

    @Test
    void testCalculateMasteryLevel_New() {
        testUserVocabulary.setReviewCount(0);
        testUserVocabulary.setCorrectCount(0);

        MasteryLevel result = reviewEngine.calculateMasteryLevel(testUserVocabulary);

        assertEquals(MasteryLevel.NEW, result);
    }

    @Test
    void testCalculateMasteryLevel_Learning() {
        testUserVocabulary.setReviewCount(2);
        testUserVocabulary.setCorrectCount(1);

        MasteryLevel result = reviewEngine.calculateMasteryLevel(testUserVocabulary);

        assertEquals(MasteryLevel.LEARNING, result);
    }

    @Test
    void testCalculateMasteryLevel_Reviewing() {
        testUserVocabulary.setReviewCount(5);
        testUserVocabulary.setCorrectCount(3); // 60% correct

        MasteryLevel result = reviewEngine.calculateMasteryLevel(testUserVocabulary);

        assertEquals(MasteryLevel.REVIEWING, result);
    }

    @Test
    void testCalculateMasteryLevel_Mastered() {
        testUserVocabulary.setReviewCount(5);
        testUserVocabulary.setCorrectCount(4); // 80% correct

        MasteryLevel result = reviewEngine.calculateMasteryLevel(testUserVocabulary);

        assertEquals(MasteryLevel.MASTERED, result);
    }

    @Test
    void testCalculateMasteryLevel_NotMasteredIfLessThan5Reviews() {
        testUserVocabulary.setReviewCount(4);
        testUserVocabulary.setCorrectCount(4); // 100% correct but only 4 reviews

        MasteryLevel result = reviewEngine.calculateMasteryLevel(testUserVocabulary);

        assertEquals(MasteryLevel.REVIEWING, result);
    }

    @Test
    void testProcessSelfAssessment_Remembered() {
        testUserVocabulary.setUserDifficulty(3);
        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.processSelfAssessment(1L, 1L, "remembered");

        assertEquals(2, testUserVocabulary.getUserDifficulty()); // Decreased by 1
        verify(userVocabularyRepository).save(testUserVocabulary);
    }

    @Test
    void testProcessSelfAssessment_Forgot() {
        testUserVocabulary.setUserDifficulty(2);
        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.processSelfAssessment(1L, 1L, "forgot");

        assertEquals(3, testUserVocabulary.getUserDifficulty()); // Increased by 1
        verify(userVocabularyRepository).save(testUserVocabulary);
    }

    @Test
    void testProcessSelfAssessment_Unsure() {
        testUserVocabulary.setUserDifficulty(2);
        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.processSelfAssessment(1L, 1L, "unsure");

        assertEquals(2, testUserVocabulary.getUserDifficulty()); // No change
        verify(userVocabularyRepository).save(testUserVocabulary);
    }

    @Test
    void testProcessSelfAssessment_MinDifficulty() {
        testUserVocabulary.setUserDifficulty(1);
        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.processSelfAssessment(1L, 1L, "remembered");

        assertEquals(1, testUserVocabulary.getUserDifficulty()); // Should not go below 1
    }

    @Test
    void testProcessSelfAssessment_MaxDifficulty() {
        testUserVocabulary.setUserDifficulty(4);
        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.processSelfAssessment(1L, 1L, "forgot");

        assertEquals(4, testUserVocabulary.getUserDifficulty()); // Should not exceed 4
    }

    @Test
    void testUpdateReviewProgress_Correct() {
        testUserVocabulary.setUserDifficulty(2);
        testUserVocabulary.setCorrectCount(0);
        testUserVocabulary.setReviewCount(0);
        testUserVocabulary.setMasteryLevel(MasteryLevel.NEW);

        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.updateReviewProgress(1L, 1L, true);

        assertEquals(1, testUserVocabulary.getCorrectCount());
        assertEquals(1, testUserVocabulary.getReviewCount());
        assertEquals(MasteryLevel.LEARNING, testUserVocabulary.getMasteryLevel());
        verify(userVocabularyRepository).save(testUserVocabulary);
    }

    @Test
    void testUpdateReviewProgress_Wrong() {
        testUserVocabulary.setUserDifficulty(2);
        testUserVocabulary.setWrongCount(0);
        testUserVocabulary.setReviewCount(0);

        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.updateReviewProgress(1L, 1L, false);

        assertEquals(1, testUserVocabulary.getWrongCount());
        assertEquals(1, testUserVocabulary.getReviewCount());
        assertEquals(3, testUserVocabulary.getUserDifficulty());
        verify(userVocabularyRepository).save(testUserVocabulary);
    }

    @Test
    void testUpdateUserDifficulty() {
        testUserVocabulary.setUserDifficulty(2);
        when(userVocabularyRepository.findByUserIdAndVocabularyId(1L, 1L))
            .thenReturn(Optional.of(testUserVocabulary));

        reviewEngine.updateUserDifficulty(1L, 1L, 3);

        assertEquals(3, testUserVocabulary.getUserDifficulty());
        assertEquals(LocalDate.now().plusDays(1), testUserVocabulary.getNextReviewDate());
        verify(userVocabularyRepository).save(testUserVocabulary);
    }

    @Test
    void testUpdateUserDifficulty_InvalidDifficulty() {
        // Don't stub the repository since validation happens before repository call
        assertThrows(IllegalArgumentException.class, 
            () -> reviewEngine.updateUserDifficulty(1L, 1L, 0));
        assertThrows(IllegalArgumentException.class, 
            () -> reviewEngine.updateUserDifficulty(1L, 1L, 5));
    }

    private UserVocabulary createUserVocabulary(Long id, Integer difficulty, LocalDate nextReviewDate) {
        UserVocabulary uv = new UserVocabulary();
        uv.setId(id);
        uv.setUser(testUser);
        uv.setVocabulary(testVocabulary);
        uv.setUserDifficulty(difficulty);
        uv.setNextReviewDate(nextReviewDate);
        uv.setReviewCount(0);
        uv.setCorrectCount(0);
        uv.setWrongCount(0);
        uv.setLastLearnedDate(LocalDate.now());
        uv.setMasteryLevel(MasteryLevel.NEW);
        return uv;
    }
}
