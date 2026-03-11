package com.smartlearning.service;

import com.smartlearning.entity.Vocabulary;
import com.smartlearning.entity.VocabularyLevel;
import com.smartlearning.entity.VocabularyStatus;
import com.smartlearning.entity.VocabularyTopic;
import com.smartlearning.repository.VocabularyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DistractorGeneratorTest {

    @Mock
    private VocabularyRepository vocabularyRepository;

    @InjectMocks
    private DistractorGenerator distractorGenerator;

    private VocabularyLevel level;
    private VocabularyTopic topic;
    private Vocabulary targetVocabulary;
    private List<Vocabulary> candidateVocabularies;

    @BeforeEach
    void setUp() {
        level = new VocabularyLevel();
        level.setId(1L);
        level.setCode("CAP1");
        level.setName("Cap 1");
        level.setOrderIndex(1);
        level.setIsActive(true);

        topic = new VocabularyTopic();
        topic.setId(1L);
        topic.setName("School");
        topic.setLevel(level);
        topic.setOrderIndex(1);
        topic.setIsActive(true);

        targetVocabulary = createVocabulary(1L, "apple", "tao", 2);

        candidateVocabularies = new ArrayList<>();
        candidateVocabularies.add(targetVocabulary);
        candidateVocabularies.add(createVocabulary(2L, "banana", "chuoi", 2));
        candidateVocabularies.add(createVocabulary(3L, "orange", "cam", 2));
        candidateVocabularies.add(createVocabulary(4L, "grape", "nho", 3));
        candidateVocabularies.add(createVocabulary(5L, "mango", "xoai", 1));
        candidateVocabularies.add(createVocabulary(6L, "pear", "le", 2));
    }

    private Vocabulary createVocabulary(Long id, String word, String meaning, int difficulty) {
        Vocabulary vocab = new Vocabulary();
        vocab.setId(id);
        vocab.setWord(word);
        vocab.setPhonetic("/" + word + "/");
        vocab.setMeaningVi(meaning);
        vocab.setLevel(level);
        vocab.setTopic(topic);
        vocab.setBaseDifficulty(difficulty);
        vocab.setStatus(VocabularyStatus.ACTIVE);
        vocab.setCreatedAt(LocalDateTime.now());
        return vocab;
    }

    @Test
    void generateMeaningDistractors_shouldReturnRequestedNumberOfDistractors() {
        when(vocabularyRepository.findByTopicIdAndLevelId(anyLong(), anyLong()))
                .thenReturn(candidateVocabularies);

        List<Vocabulary> distractors = distractorGenerator.generateMeaningDistractors(targetVocabulary, 3);

        assertThat(distractors).hasSize(3);
        assertThat(distractors).doesNotContain(targetVocabulary);
    }

    @Test
    void generateMeaningDistractors_shouldExcludeTargetVocabulary() {
        when(vocabularyRepository.findByTopicIdAndLevelId(anyLong(), anyLong()))
                .thenReturn(candidateVocabularies);

        List<Vocabulary> distractors = distractorGenerator.generateMeaningDistractors(targetVocabulary, 3);

        assertThat(distractors).doesNotContain(targetVocabulary);
        assertThat(distractors).allMatch(v -> !v.getId().equals(targetVocabulary.getId()));
    }

    @Test
    void generateMeaningDistractors_shouldThrowExceptionWhenTargetIsNull() {
        assertThatThrownBy(() -> distractorGenerator.generateMeaningDistractors(null, 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Target vocabulary cannot be null");
    }

    @Test
    void generateMeaningDistractors_shouldThrowExceptionWhenCountIsZero() {
        assertThatThrownBy(() -> distractorGenerator.generateMeaningDistractors(targetVocabulary, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Count must be positive");
    }

    @Test
    void generateWordDistractors_shouldReturnRequestedNumberOfDistractors() {
        when(vocabularyRepository.findByTopicIdAndLevelId(anyLong(), anyLong()))
                .thenReturn(candidateVocabularies);

        List<Vocabulary> distractors = distractorGenerator.generateWordDistractors(targetVocabulary, 3);

        assertThat(distractors).hasSize(3);
        assertThat(distractors).doesNotContain(targetVocabulary);
    }

    @Test
    void generateWordDistractors_shouldThrowExceptionWhenTargetIsNull() {
        assertThatThrownBy(() -> distractorGenerator.generateWordDistractors(null, 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Target vocabulary cannot be null");
    }

    @Test
    void generateDistractors_shouldUseSameTopicWhenConfigured() {
        DistractorGenerator.DistractorConfig config = new DistractorGenerator.DistractorConfig(true, false, 1);
        when(vocabularyRepository.findByTopicIdAndLevelId(anyLong(), anyLong()))
                .thenReturn(candidateVocabularies);

        List<Vocabulary> distractors = distractorGenerator.generateDistractors(targetVocabulary, 3, config);

        assertThat(distractors).hasSize(3);
        verify(vocabularyRepository).findByTopicIdAndLevelId(topic.getId(), level.getId());
    }

    @Test
    void generateDistractors_shouldThrowExceptionWhenConfigIsNull() {
        assertThatThrownBy(() -> distractorGenerator.generateDistractors(targetVocabulary, 3, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Config cannot be null");
    }
}