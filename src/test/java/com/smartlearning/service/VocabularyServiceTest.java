package com.smartlearning.service;

import com.smartlearning.dto.vocabulary.*;
import com.smartlearning.entity.*;
import com.smartlearning.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VocabularyServiceTest {

    @Mock
    private VocabularyLevelRepository levelRepository;

    @Mock
    private VocabularyTopicRepository topicRepository;

    @Mock
    private VocabularyRepository vocabularyRepository;

    @InjectMocks
    private VocabularyService vocabularyService;

    private VocabularyLevel testLevel;
    private VocabularyTopic testTopic;
    private Vocabulary testVocabulary;

    @BeforeEach
    void setUp() {
        // Setup test level
        testLevel = new VocabularyLevel();
        testLevel.setId(1L);
        testLevel.setCode("CAP1");
        testLevel.setName("Cấp 1");
        testLevel.setDescription("Từ vựng cấp 1");
        testLevel.setOrderIndex(1);
        testLevel.setIsActive(true);

        // Setup test topic
        testTopic = new VocabularyTopic();
        testTopic.setId(1L);
        testTopic.setName("School");
        testTopic.setLevel(testLevel);
        testTopic.setDescription("School vocabulary");
        testTopic.setImageUrl("http://example.com/school.jpg");
        testTopic.setOrderIndex(1);
        testTopic.setIsActive(true);

        // Setup test vocabulary
        testVocabulary = new Vocabulary();
        testVocabulary.setId(1L);
        testVocabulary.setWord("book");
        testVocabulary.setPhonetic("/bʊk/");
        testVocabulary.setMeaningVi("sách");
        testVocabulary.setImageUrl("http://example.com/book.jpg");
        testVocabulary.setAudioUrl("http://example.com/book.mp3");
        testVocabulary.setLevel(testLevel);
        testVocabulary.setTopic(testTopic);
        testVocabulary.setBaseDifficulty(2);
        testVocabulary.setStatus(VocabularyStatus.DRAFT);
        testVocabulary.setCreatedAt(LocalDateTime.now());
    }

    // ==================== Level Management Tests ====================

    @Test
    void testCreateLevel_Success() {
        // Arrange
        CreateVocabularyLevelRequest request = new CreateVocabularyLevelRequest();
        request.setCode("CAP2");
        request.setName("Cấp 2");
        request.setDescription("Từ vựng cấp 2");
        request.setOrderIndex(2);

        when(levelRepository.findByCode("CAP2")).thenReturn(Optional.empty());
        when(levelRepository.save(any(VocabularyLevel.class))).thenReturn(testLevel);

        // Act
        VocabularyLevel result = vocabularyService.createLevel(request);

        // Assert
        assertNotNull(result);
        verify(levelRepository).findByCode("CAP2");
        verify(levelRepository).save(any(VocabularyLevel.class));
    }

    @Test
    void testCreateLevel_DuplicateCode_ThrowsException() {
        // Arrange
        CreateVocabularyLevelRequest request = new CreateVocabularyLevelRequest();
        request.setCode("CAP1");
        request.setName("Cấp 1");

        when(levelRepository.findByCode("CAP1")).thenReturn(Optional.of(testLevel));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vocabularyService.createLevel(request)
        );
        assertTrue(exception.getMessage().contains("Mã cấp độ đã tồn tại"));
    }

    @Test
    void testUpdateLevel_Success() {
        // Arrange
        UpdateVocabularyLevelRequest request = new UpdateVocabularyLevelRequest();
        request.setName("Cấp 1 Updated");
        request.setDescription("Updated description");
        request.setOrderIndex(5);

        when(levelRepository.findById(1L)).thenReturn(Optional.of(testLevel));
        when(levelRepository.save(any(VocabularyLevel.class))).thenReturn(testLevel);

        // Act
        VocabularyLevel result = vocabularyService.updateLevel(1L, request);

        // Assert
        assertNotNull(result);
        verify(levelRepository).findById(1L);
        verify(levelRepository).save(any(VocabularyLevel.class));
    }

    @Test
    void testToggleLevelStatus_Success() {
        // Arrange
        when(levelRepository.findById(1L)).thenReturn(Optional.of(testLevel));
        when(levelRepository.save(any(VocabularyLevel.class))).thenReturn(testLevel);

        boolean originalStatus = testLevel.getIsActive();

        // Act
        VocabularyLevel result = vocabularyService.toggleLevelStatus(1L);

        // Assert
        assertNotNull(result);
        verify(levelRepository).findById(1L);
        verify(levelRepository).save(any(VocabularyLevel.class));
    }

    @Test
    void testGetAllLevels_ReturnsOrderedList() {
        // Arrange
        VocabularyLevel level2 = new VocabularyLevel();
        level2.setId(2L);
        level2.setCode("CAP2");
        level2.setOrderIndex(2);

        List<VocabularyLevel> levels = Arrays.asList(testLevel, level2);
        when(levelRepository.findAllByOrderByOrderIndexAsc()).thenReturn(levels);

        // Act
        List<VocabularyLevel> result = vocabularyService.getAllLevels();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(levelRepository).findAllByOrderByOrderIndexAsc();
    }

    @Test
    void testGetActiveLevels_ReturnsOnlyActive() {
        // Arrange
        List<VocabularyLevel> activeLevels = Arrays.asList(testLevel);
        when(levelRepository.findByIsActiveTrueOrderByOrderIndexAsc()).thenReturn(activeLevels);

        // Act
        List<VocabularyLevel> result = vocabularyService.getActiveLevels();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsActive());
        verify(levelRepository).findByIsActiveTrueOrderByOrderIndexAsc();
    }

    // ==================== Topic Management Tests ====================

    @Test
    void testCreateTopic_Success() {
        // Arrange
        CreateVocabularyTopicRequest request = new CreateVocabularyTopicRequest();
        request.setLevelId(1L);
        request.setName("Family");
        request.setDescription("Family vocabulary");
        request.setImageUrl("http://example.com/family.jpg");
        request.setOrderIndex(2);

        when(levelRepository.findById(1L)).thenReturn(Optional.of(testLevel));
        when(topicRepository.save(any(VocabularyTopic.class))).thenReturn(testTopic);

        // Act
        VocabularyTopic result = vocabularyService.createTopic(request);

        // Assert
        assertNotNull(result);
        verify(levelRepository).findById(1L);
        verify(topicRepository).save(any(VocabularyTopic.class));
    }

    @Test
    void testCreateTopic_InvalidLevel_ThrowsException() {
        // Arrange
        CreateVocabularyTopicRequest request = new CreateVocabularyTopicRequest();
        request.setLevelId(999L);
        request.setName("Family");

        when(levelRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vocabularyService.createTopic(request)
        );
        assertTrue(exception.getMessage().contains("Không tìm thấy cấp độ"));
    }

    @Test
    void testUpdateTopic_Success() {
        // Arrange
        UpdateVocabularyTopicRequest request = new UpdateVocabularyTopicRequest();
        request.setName("School Updated");
        request.setDescription("Updated description");

        when(topicRepository.findById(1L)).thenReturn(Optional.of(testTopic));
        when(topicRepository.save(any(VocabularyTopic.class))).thenReturn(testTopic);

        // Act
        VocabularyTopic result = vocabularyService.updateTopic(1L, request);

        // Assert
        assertNotNull(result);
        verify(topicRepository).findById(1L);
        verify(topicRepository).save(any(VocabularyTopic.class));
    }

    @Test
    void testToggleTopicStatus_Success() {
        // Arrange
        when(topicRepository.findById(1L)).thenReturn(Optional.of(testTopic));
        when(topicRepository.save(any(VocabularyTopic.class))).thenReturn(testTopic);

        // Act
        VocabularyTopic result = vocabularyService.toggleTopicStatus(1L);

        // Assert
        assertNotNull(result);
        verify(topicRepository).findById(1L);
        verify(topicRepository).save(any(VocabularyTopic.class));
    }

    @Test
    void testGetTopicsByLevel_ReturnsFilteredList() {
        // Arrange
        List<VocabularyTopic> topics = Arrays.asList(testTopic);
        when(topicRepository.findByLevelIdOrderByOrderIndexAsc(1L)).thenReturn(topics);

        // Act
        List<VocabularyTopic> result = vocabularyService.getTopicsByLevel(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getLevel().getId());
        verify(topicRepository).findByLevelIdOrderByOrderIndexAsc(1L);
    }

    @Test
    void testGetActiveTopicsByLevel_ReturnsOnlyActive() {
        // Arrange
        List<VocabularyTopic> activeTopics = Arrays.asList(testTopic);
        when(topicRepository.findByLevelIdAndIsActiveTrueOrderByOrderIndexAsc(1L)).thenReturn(activeTopics);

        // Act
        List<VocabularyTopic> result = vocabularyService.getActiveTopicsByLevel(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsActive());
        verify(topicRepository).findByLevelIdAndIsActiveTrueOrderByOrderIndexAsc(1L);
    }

    // ==================== Vocabulary Management Tests ====================

    @Test
    void testCreateVocabulary_Success() {
        // Arrange
        CreateVocabularyRequest request = new CreateVocabularyRequest();
        request.setWord("pen");
        request.setPhonetic("/pen/");
        request.setMeaningVi("bút");
        request.setImageUrl("http://example.com/pen.jpg");
        request.setAudioUrl("http://example.com/pen.mp3");
        request.setLevelId(1L);
        request.setTopicId(1L);
        request.setBaseDifficulty(2);

        when(levelRepository.findById(1L)).thenReturn(Optional.of(testLevel));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(testTopic));
        when(vocabularyRepository.existsByWordAndTopicIdAndLevelId("pen", 1L, 1L)).thenReturn(false);
        when(vocabularyRepository.save(any(Vocabulary.class))).thenReturn(testVocabulary);

        // Act
        Vocabulary result = vocabularyService.createVocabulary(request);

        // Assert
        assertNotNull(result);
        verify(levelRepository).findById(1L);
        verify(topicRepository).findById(1L);
        verify(vocabularyRepository).existsByWordAndTopicIdAndLevelId("pen", 1L, 1L);
        verify(vocabularyRepository).save(any(Vocabulary.class));
    }

    @Test
    void testCreateVocabulary_DuplicateWord_ThrowsException() {
        // Arrange
        CreateVocabularyRequest request = new CreateVocabularyRequest();
        request.setWord("book");
        request.setMeaningVi("sách");
        request.setLevelId(1L);
        request.setTopicId(1L);
        request.setBaseDifficulty(2);

        when(levelRepository.findById(1L)).thenReturn(Optional.of(testLevel));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(testTopic));
        when(vocabularyRepository.existsByWordAndTopicIdAndLevelId("book", 1L, 1L)).thenReturn(true);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vocabularyService.createVocabulary(request)
        );
        assertTrue(exception.getMessage().contains("Từ vựng đã tồn tại"));
    }

    @Test
    void testCreateVocabulary_CAP1WithoutImage_ThrowsException() {
        // Arrange
        CreateVocabularyRequest request = new CreateVocabularyRequest();
        request.setWord("pen");
        request.setMeaningVi("bút");
        request.setImageUrl(null); // No image
        request.setLevelId(1L);
        request.setTopicId(1L);
        request.setBaseDifficulty(2);

        when(levelRepository.findById(1L)).thenReturn(Optional.of(testLevel));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(testTopic));
        when(vocabularyRepository.existsByWordAndTopicIdAndLevelId("pen", 1L, 1L)).thenReturn(false);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vocabularyService.createVocabulary(request)
        );
        assertTrue(exception.getMessage().contains("Hình ảnh bắt buộc"));
    }

    @Test
    void testUpdateVocabulary_Success() {
        // Arrange
        UpdateVocabularyRequest request = new UpdateVocabularyRequest();
        request.setMeaningVi("quyển sách");
        request.setPhonetic("/bʊk/ updated");

        when(vocabularyRepository.findById(1L)).thenReturn(Optional.of(testVocabulary));
        when(vocabularyRepository.save(any(Vocabulary.class))).thenReturn(testVocabulary);

        // Act
        Vocabulary result = vocabularyService.updateVocabulary(1L, request);

        // Assert
        assertNotNull(result);
        verify(vocabularyRepository).findById(1L);
        verify(vocabularyRepository).save(any(Vocabulary.class));
    }

    @Test
    void testUpdateVocabularyStatus_ValidTransition_Success() {
        // Arrange
        testVocabulary.setStatus(VocabularyStatus.DRAFT);
        when(vocabularyRepository.findById(1L)).thenReturn(Optional.of(testVocabulary));
        when(vocabularyRepository.save(any(Vocabulary.class))).thenReturn(testVocabulary);

        // Act
        Vocabulary result = vocabularyService.updateVocabularyStatus(1L, VocabularyStatus.REVIEW);

        // Assert
        assertNotNull(result);
        verify(vocabularyRepository).findById(1L);
        verify(vocabularyRepository).save(any(Vocabulary.class));
    }

    @Test
    void testUpdateVocabularyStatus_InvalidTransition_ThrowsException() {
        // Arrange
        testVocabulary.setStatus(VocabularyStatus.DRAFT);
        when(vocabularyRepository.findById(1L)).thenReturn(Optional.of(testVocabulary));

        // Act & Assert - DRAFT to ACTIVE is invalid (must go through REVIEW)
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vocabularyService.updateVocabularyStatus(1L, VocabularyStatus.ACTIVE)
        );
        assertTrue(exception.getMessage().contains("Không thể chuyển trạng thái"));
    }

    @Test
    void testGetVocabularies_WithFilters_Success() {
        // Arrange
        VocabularyFilterRequest filter = new VocabularyFilterRequest();
        filter.setLevelId(1L);
        filter.setTopicId(1L);
        filter.setStatus(VocabularyStatus.ACTIVE);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Vocabulary> page = new PageImpl<>(Arrays.asList(testVocabulary));

        when(vocabularyRepository.findByLevelIdAndTopicIdAndStatus(1L, 1L, VocabularyStatus.ACTIVE, pageable))
                .thenReturn(page);

        // Act
        Page<Vocabulary> result = vocabularyService.getVocabularies(filter, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(vocabularyRepository).findByLevelIdAndTopicIdAndStatus(1L, 1L, VocabularyStatus.ACTIVE, pageable);
    }

    @Test
    void testGetVocabularies_NoFilters_ReturnsAll() {
        // Arrange
        VocabularyFilterRequest filter = new VocabularyFilterRequest();
        Pageable pageable = PageRequest.of(0, 10);
        Page<Vocabulary> page = new PageImpl<>(Arrays.asList(testVocabulary));

        when(vocabularyRepository.findAll(pageable)).thenReturn(page);

        // Act
        Page<Vocabulary> result = vocabularyService.getVocabularies(filter, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(vocabularyRepository).findAll(pageable);
    }

    @Test
    void testConvertLevelToDTO_Success() {
        // Arrange
        when(topicRepository.countByLevelId(1L)).thenReturn(5L);
        when(vocabularyRepository.countByLevelIdAndStatus(1L, VocabularyStatus.ACTIVE)).thenReturn(100L);

        // Act
        VocabularyLevelDTO result = vocabularyService.convertLevelToDTO(testLevel);

        // Assert
        assertNotNull(result);
        assertEquals(testLevel.getId(), result.getId());
        assertEquals(testLevel.getCode(), result.getCode());
        assertEquals(testLevel.getName(), result.getName());
        assertEquals(5, result.getTopicCount());
        assertEquals(100, result.getVocabularyCount());
    }

    @Test
    void testConvertTopicToDTO_Success() {
        // Arrange
        when(vocabularyRepository.countByTopicIdAndStatus(1L, VocabularyStatus.ACTIVE)).thenReturn(50L);

        // Act
        VocabularyTopicDTO result = vocabularyService.convertTopicToDTO(testTopic);

        // Assert
        assertNotNull(result);
        assertEquals(testTopic.getId(), result.getId());
        assertEquals(testTopic.getName(), result.getName());
        assertEquals(testTopic.getLevel().getId(), result.getLevelId());
        assertEquals(50, result.getVocabularyCount());
    }

    @Test
    void testConvertVocabularyToDTO_Success() {
        // Act
        VocabularyDTO result = vocabularyService.convertVocabularyToDTO(testVocabulary);

        // Assert
        assertNotNull(result);
        assertEquals(testVocabulary.getId(), result.getId());
        assertEquals(testVocabulary.getWord(), result.getWord());
        assertEquals(testVocabulary.getMeaningVi(), result.getMeaningVi());
        assertEquals(testVocabulary.getLevel().getId(), result.getLevelId());
        assertEquals(testVocabulary.getTopic().getId(), result.getTopicId());
    }
}
