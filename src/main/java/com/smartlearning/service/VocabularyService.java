package com.smartlearning.service;

import com.smartlearning.dto.vocabulary.*;
import com.smartlearning.entity.*;
import com.smartlearning.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing vocabulary levels, topics, and vocabulary entries.
 * Implements Requirements: 1.2, 1.3, 1.4, 2.1, 2.2, 2.3, 2.4, 2.5, 3.1, 3.2, 3.3, 3.4, 3.5
 */
@Service
@Transactional
public class VocabularyService {

    private static final Logger logger = LoggerFactory.getLogger(VocabularyService.class);

    @Autowired
    private VocabularyLevelRepository levelRepository;

    @Autowired
    private VocabularyTopicRepository topicRepository;

    @Autowired
    private VocabularyRepository vocabularyRepository;

    @Autowired
    private PracticeTypeRepository practiceTypeRepository;

    @Autowired
    private PracticeTemplateRepository practiceTemplateRepository;

    @Autowired
    private UserVocabularyRepository userVocabularyRepository;

    // ==================== Level Management ====================

    /**
     * Create a new vocabulary level.
     * Requirements: 1.2
     */
    public VocabularyLevel createLevel(CreateVocabularyLevelRequest request) {
        logger.info("Creating vocabulary level: {}", request.getCode());

        // Check if code already exists
        if (levelRepository.findByCode(request.getCode()).isPresent()) {
            throw new IllegalArgumentException("Mã cấp độ đã tồn tại: " + request.getCode());
        }

        VocabularyLevel level = new VocabularyLevel();
        level.setCode(request.getCode());
        level.setName(request.getName());
        level.setDescription(request.getDescription());
        level.setOrderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0);
        level.setIsActive(true);

        VocabularyLevel saved = levelRepository.save(level);
        logger.info("Created vocabulary level with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Update an existing vocabulary level.
     * Requirements: 1.2
     */
    public VocabularyLevel updateLevel(Long id, UpdateVocabularyLevelRequest request) {
        logger.info("Updating vocabulary level ID: {}", id);

        VocabularyLevel level = levelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + id));

        if (request.getName() != null) {
            level.setName(request.getName());
        }
        if (request.getDescription() != null) {
            level.setDescription(request.getDescription());
        }
        if (request.getOrderIndex() != null) {
            level.setOrderIndex(request.getOrderIndex());
        }

        VocabularyLevel updated = levelRepository.save(level);
        logger.info("Updated vocabulary level ID: {}", id);
        return updated;
    }

    /**
     * Toggle level active status.
     * Requirements: 1.3
     * Property 1: Level Toggle Preserves Data
     */
    public VocabularyLevel toggleLevelStatus(Long id) {
        logger.info("Toggling status for vocabulary level ID: {}", id);

        VocabularyLevel level = levelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + id));

        level.setIsActive(!level.getIsActive());
        VocabularyLevel updated = levelRepository.save(level);

        logger.info("Toggled level ID {} to isActive: {}", id, updated.getIsActive());
        return updated;
    }

    /**
     * Get all vocabulary levels ordered by orderIndex.
     * Requirements: 1.4
     * Property 2: Level Ordering
     */
    public List<VocabularyLevel> getAllLevels() {
        logger.debug("Fetching all vocabulary levels");
        return levelRepository.findAllByOrderByOrderIndexAsc();
    }

    /**
     * Get only active vocabulary levels ordered by orderIndex.
     * Requirements: 1.4
     */
    public List<VocabularyLevel> getActiveLevels() {
        logger.debug("Fetching active vocabulary levels");
        return levelRepository.findByIsActiveTrueOrderByOrderIndexAsc();
    }

    /**
     * Get level by ID.
     */
    public VocabularyLevel getLevelById(Long id) {
        return levelRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + id));
    }

    // ==================== Topic Management ====================

    /**
     * Create a new vocabulary topic.
     * Requirements: 2.1, 2.2
     */
    public VocabularyTopic createTopic(CreateVocabularyTopicRequest request) {
        logger.info("Creating vocabulary topic: {} for level ID: {}", request.getName(), request.getLevelId());

        VocabularyLevel level = levelRepository.findById(request.getLevelId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + request.getLevelId()));

        VocabularyTopic topic = new VocabularyTopic();
        topic.setName(request.getName());
        topic.setLevel(level);
        topic.setDescription(request.getDescription());
        topic.setImageUrl(request.getImageUrl());
        topic.setOrderIndex(request.getOrderIndex() != null ? request.getOrderIndex() : 0);
        topic.setIsActive(true);

        VocabularyTopic saved = topicRepository.save(topic);
        logger.info("Created vocabulary topic with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Update an existing vocabulary topic.
     * Requirements: 2.1
     */
    public VocabularyTopic updateTopic(Long id, UpdateVocabularyTopicRequest request) {
        logger.info("Updating vocabulary topic ID: {}", id);

        VocabularyTopic topic = topicRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ đề với ID: " + id));

        if (request.getName() != null) {
            topic.setName(request.getName());
        }
        if (request.getDescription() != null) {
            topic.setDescription(request.getDescription());
        }
        if (request.getImageUrl() != null) {
            topic.setImageUrl(request.getImageUrl());
        }
        if (request.getOrderIndex() != null) {
            topic.setOrderIndex(request.getOrderIndex());
        }

        VocabularyTopic updated = topicRepository.save(topic);
        logger.info("Updated vocabulary topic ID: {}", id);
        return updated;
    }

    /**
     * Toggle topic active status.
     * Requirements: 2.4
     */
    public VocabularyTopic toggleTopicStatus(Long id) {
        logger.info("Toggling status for vocabulary topic ID: {}", id);

        VocabularyTopic topic = topicRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ đề với ID: " + id));

        topic.setIsActive(!topic.getIsActive());
        VocabularyTopic updated = topicRepository.save(topic);

        logger.info("Toggled topic ID {} to isActive: {}", id, updated.getIsActive());
        return updated;
    }

    /**
     * Get all topics for a specific level.
     * Requirements: 2.3
     * Property 5: Topic Filtering by Level
     */
    public List<VocabularyTopic> getTopicsByLevel(Long levelId) {
        logger.debug("Fetching topics for level ID: {}", levelId);
        return topicRepository.findByLevelIdOrderByOrderIndexAsc(levelId);
    }

    /**
     * Get only active topics for a specific level.
     * Requirements: 2.3, 2.5
     */
    public List<VocabularyTopic> getActiveTopicsByLevel(Long levelId) {
        logger.debug("Fetching active topics for level ID: {}", levelId);
        return topicRepository.findByLevelIdAndIsActiveTrueOrderByOrderIndexAsc(levelId);
    }

    /**
     * Get topic by ID.
     */
    public VocabularyTopic getTopicById(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ đề với ID: " + id));
    }

    // ==================== Vocabulary Management ====================

    /**
     * Create a new vocabulary entry with validation.
     * Requirements: 3.1, 3.2, 3.3
     * Property 6: Vocabulary Uniqueness Constraint
     */
    public Vocabulary createVocabulary(CreateVocabularyRequest request) {
        logger.info("Creating vocabulary: {} for topic ID: {}", request.getWord(), request.getTopicId());

        // Validate level exists
        VocabularyLevel level = levelRepository.findById(request.getLevelId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + request.getLevelId()));

        // Validate topic exists
        VocabularyTopic topic = topicRepository.findById(request.getTopicId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chủ đề với ID: " + request.getTopicId()));

        // Check uniqueness: word + topic + level
        if (vocabularyRepository.existsByWordAndTopicIdAndLevelId(
                request.getWord(), request.getTopicId(), request.getLevelId())) {
            throw new IllegalArgumentException("Từ vựng đã tồn tại trong chủ đề này");
        }

        // Validate image required for CAP1 and CAP2
        if (("CAP1".equals(level.getCode()) || "CAP2".equals(level.getCode())) 
                && (request.getImageUrl() == null || request.getImageUrl().trim().isEmpty())) {
            throw new IllegalArgumentException("Hình ảnh bắt buộc cho cấp độ " + level.getCode());
        }

        Vocabulary vocabulary = new Vocabulary();
        vocabulary.setWord(request.getWord());
        vocabulary.setPhonetic(request.getPhonetic());
        vocabulary.setMeaningVi(request.getMeaningVi());
        vocabulary.setImageUrl(request.getImageUrl());
        vocabulary.setAudioUrl(request.getAudioUrl());
        vocabulary.setLevel(level);
        vocabulary.setTopic(topic);
        vocabulary.setBaseDifficulty(request.getBaseDifficulty());
        vocabulary.setStatus(VocabularyStatus.DRAFT);
        vocabulary.setCreatedAt(LocalDateTime.now());

        Vocabulary saved = vocabularyRepository.save(vocabulary);
        logger.info("Created vocabulary with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Update an existing vocabulary entry.
     * Requirements: 3.1
     * Property 10: Vocabulary Update Isolation
     */
    public Vocabulary updateVocabulary(Long id, UpdateVocabularyRequest request) {
        logger.info("Updating vocabulary ID: {}", id);

        Vocabulary vocabulary = vocabularyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy từ vựng với ID: " + id));

        if (request.getWord() != null) {
            // Check uniqueness if word is being changed
            if (!request.getWord().equals(vocabulary.getWord())) {
                if (vocabularyRepository.existsByWordAndTopicIdAndLevelId(
                        request.getWord(), vocabulary.getTopic().getId(), vocabulary.getLevel().getId())) {
                    throw new IllegalArgumentException("Từ vựng đã tồn tại trong chủ đề này");
                }
            }
            vocabulary.setWord(request.getWord());
        }

        if (request.getPhonetic() != null) {
            vocabulary.setPhonetic(request.getPhonetic());
        }
        if (request.getMeaningVi() != null) {
            vocabulary.setMeaningVi(request.getMeaningVi());
        }
        if (request.getImageUrl() != null) {
            vocabulary.setImageUrl(request.getImageUrl());
        }
        if (request.getAudioUrl() != null) {
            vocabulary.setAudioUrl(request.getAudioUrl());
        }
        if (request.getBaseDifficulty() != null) {
            vocabulary.setBaseDifficulty(request.getBaseDifficulty());
        }

        // Validate image required for CAP1 and CAP2
        String levelCode = vocabulary.getLevel().getCode();
        if (("CAP1".equals(levelCode) || "CAP2".equals(levelCode)) 
                && (vocabulary.getImageUrl() == null || vocabulary.getImageUrl().trim().isEmpty())) {
            throw new IllegalArgumentException("Hình ảnh bắt buộc cho cấp độ " + levelCode);
        }

        vocabulary.setUpdatedAt(LocalDateTime.now());
        Vocabulary updated = vocabularyRepository.save(vocabulary);
        logger.info("Updated vocabulary ID: {}", id);
        return updated;
    }

    /**
     * Update vocabulary status following workflow.
     * Requirements: 3.4, 4.1
     * Property 7: Vocabulary Status Workflow
     */
    public Vocabulary updateVocabularyStatus(Long id, VocabularyStatus newStatus) {
        logger.info("Updating vocabulary ID {} status to: {}", id, newStatus);

        Vocabulary vocabulary = vocabularyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy từ vựng với ID: " + id));

        VocabularyStatus currentStatus = vocabulary.getStatus();

        // Validate status transition
        if (!isValidStatusTransition(currentStatus, newStatus)) {
            throw new IllegalArgumentException(
                    String.format("Không thể chuyển trạng thái từ %s sang %s", currentStatus, newStatus));
        }

        vocabulary.setStatus(newStatus);
        vocabulary.setUpdatedAt(LocalDateTime.now());
        Vocabulary updated = vocabularyRepository.save(vocabulary);

        logger.info("Updated vocabulary ID {} status from {} to {}", id, currentStatus, newStatus);
        return updated;
    }

    /**
     * Validate status transition according to workflow.
     * Valid transitions: DRAFT→REVIEW, REVIEW→ACTIVE, ACTIVE→ARCHIVED
     */
    private boolean isValidStatusTransition(VocabularyStatus current, VocabularyStatus next) {
        if (current == next) {
            return true; // Same status is allowed
        }

        switch (current) {
            case DRAFT:
                return next == VocabularyStatus.REVIEW;
            case REVIEW:
                return next == VocabularyStatus.ACTIVE || next == VocabularyStatus.DRAFT;
            case ACTIVE:
                return next == VocabularyStatus.ARCHIVED;
            case ARCHIVED:
                return false; // Cannot transition from ARCHIVED
            default:
                return false;
        }
    }

    /**
     * Get vocabularies with pagination and filtering.
     * Requirements: 3.5
     */
    public Page<Vocabulary> getVocabularies(VocabularyFilterRequest filter, Pageable pageable) {
        logger.debug("Fetching vocabularies with filter: {}", filter);

        if (filter.getLevelId() != null && filter.getTopicId() != null && filter.getStatus() != null) {
            return vocabularyRepository.findByLevelIdAndTopicIdAndStatus(
                    filter.getLevelId(), filter.getTopicId(), filter.getStatus(), pageable);
        } else if (filter.getLevelId() != null && filter.getTopicId() != null) {
            return vocabularyRepository.findByLevelIdAndTopicId(
                    filter.getLevelId(), filter.getTopicId(), pageable);
        } else if (filter.getLevelId() != null && filter.getStatus() != null) {
            return vocabularyRepository.findByLevelIdAndStatus(
                    filter.getLevelId(), filter.getStatus(), pageable);
        } else if (filter.getTopicId() != null && filter.getStatus() != null) {
            return vocabularyRepository.findByTopicIdAndStatus(
                    filter.getTopicId(), filter.getStatus(), pageable);
        } else if (filter.getLevelId() != null) {
            return vocabularyRepository.findByLevelId(filter.getLevelId(), pageable);
        } else if (filter.getTopicId() != null) {
            return vocabularyRepository.findByTopicId(filter.getTopicId(), pageable);
        } else if (filter.getStatus() != null) {
            return vocabularyRepository.findByStatus(filter.getStatus(), pageable);
        } else {
            return vocabularyRepository.findAll(pageable);
        }
    }

    /**
     * Get vocabulary by ID.
     */
    public Vocabulary getVocabularyById(Long id) {
        return vocabularyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy từ vựng với ID: " + id));
    }

    /**
     * Delete a vocabulary entry.
     * Requirements: 3.1
     */
    public void deleteVocabulary(Long id) {
        logger.info("Deleting vocabulary ID: {}", id);

        Vocabulary vocabulary = vocabularyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy từ vựng với ID: " + id));

        // Check if vocabulary is being used by students
        long userCount = userVocabularyRepository.countByVocabularyId(id);
        if (userCount > 0) {
            throw new IllegalArgumentException(
                    "Không thể xóa từ vựng này vì đã có " + userCount + " học sinh đang học. " +
                    "Hãy chuyển sang trạng thái ARCHIVED thay vì xóa.");
        }

        vocabularyRepository.delete(vocabulary);
        logger.info("Deleted vocabulary ID: {}", id);
    }

    /**
     * Convert VocabularyLevel to DTO.
     */
    public VocabularyLevelDTO convertLevelToDTO(VocabularyLevel level) {
        VocabularyLevelDTO dto = new VocabularyLevelDTO();
        dto.setId(level.getId());
        dto.setCode(level.getCode());
        dto.setName(level.getName());
        dto.setDescription(level.getDescription());
        dto.setOrderIndex(level.getOrderIndex());
        dto.setIsActive(level.getIsActive());
        
        // Count topics and vocabularies
        Long topicCount = topicRepository.countByLevelId(level.getId());
        Long vocabularyCount = vocabularyRepository.countByLevelIdAndStatus(level.getId(), VocabularyStatus.ACTIVE);
        dto.setTopicCount(topicCount != null ? topicCount.intValue() : 0);
        dto.setVocabularyCount(vocabularyCount != null ? vocabularyCount.intValue() : 0);
        
        return dto;
    }

    /**
     * Convert VocabularyTopic to DTO.
     */
    public VocabularyTopicDTO convertTopicToDTO(VocabularyTopic topic) {
        VocabularyTopicDTO dto = new VocabularyTopicDTO();
        dto.setId(topic.getId());
        dto.setName(topic.getName());
        dto.setDescription(topic.getDescription());
        dto.setImageUrl(topic.getImageUrl());
        dto.setOrderIndex(topic.getOrderIndex());
        dto.setIsActive(topic.getIsActive());
        dto.setLevelId(topic.getLevel().getId());
        dto.setLevelName(topic.getLevel().getName());
        
        // Count vocabularies
        Long vocabularyCount = vocabularyRepository.countByTopicIdAndStatus(topic.getId(), VocabularyStatus.ACTIVE);
        dto.setVocabularyCount(vocabularyCount != null ? vocabularyCount.intValue() : 0);
        
        return dto;
    }

    /**
     * Convert Vocabulary to DTO.
     */
    public VocabularyDTO convertVocabularyToDTO(Vocabulary vocabulary) {
        VocabularyDTO dto = new VocabularyDTO();
        dto.setId(vocabulary.getId());
        dto.setWord(vocabulary.getWord());
        dto.setPhonetic(vocabulary.getPhonetic());
        dto.setMeaningVi(vocabulary.getMeaningVi());
        dto.setImageUrl(vocabulary.getImageUrl());
        dto.setAudioUrl(vocabulary.getAudioUrl());
        dto.setLevelId(vocabulary.getLevel().getId());
        dto.setLevelName(vocabulary.getLevel().getName());
        dto.setTopicId(vocabulary.getTopic().getId());
        dto.setTopicName(vocabulary.getTopic().getName());
        dto.setBaseDifficulty(vocabulary.getBaseDifficulty());
        dto.setStatus(vocabulary.getStatus());
        dto.setCreatedAt(vocabulary.getCreatedAt());
        dto.setUpdatedAt(vocabulary.getUpdatedAt());
        return dto;
    }

    // ==================== Practice Type Management ====================

    /**
     * Get all practice types.
     * Requirements: 15.1
     */
    public List<PracticeType> getAllPracticeTypes() {
        logger.debug("Fetching all practice types");
        return practiceTypeRepository.findAllByOrderByNameAsc();
    }

    /**
     * Get active practice types.
     * Requirements: 15.3
     */
    public List<PracticeType> getActivePracticeTypes() {
        logger.debug("Fetching active practice types");
        return practiceTypeRepository.findByIsActiveTrue();
    }

    /**
     * Get practice type by ID.
     */
    public PracticeType getPracticeTypeById(Long id) {
        return practiceTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy loại bài tập với ID: " + id));
    }

    /**
     * Create a new practice type.
     * Requirements: 15.2
     */
    public PracticeType createPracticeType(CreatePracticeTypeRequest request) {
        logger.info("Creating practice type: {}", request.getCode());

        // Check if code already exists
        if (practiceTypeRepository.existsByCode(request.getCode())) {
            throw new IllegalArgumentException("Mã loại bài tập đã tồn tại: " + request.getCode());
        }

        PracticeType practiceType = new PracticeType();
        practiceType.setCode(request.getCode());
        practiceType.setName(request.getName());
        practiceType.setDescription(request.getDescription());
        practiceType.setIsActive(true);

        PracticeType saved = practiceTypeRepository.save(practiceType);
        logger.info("Created practice type with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Update an existing practice type.
     * Requirements: 15.2
     */
    public PracticeType updatePracticeType(Long id, CreatePracticeTypeRequest request) {
        logger.info("Updating practice type ID: {}", id);

        PracticeType practiceType = practiceTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy loại bài tập với ID: " + id));

        // Update name and description (code cannot be changed)
        if (request.getName() != null) {
            practiceType.setName(request.getName());
        }
        if (request.getDescription() != null) {
            practiceType.setDescription(request.getDescription());
        }

        PracticeType updated = practiceTypeRepository.save(practiceType);
        logger.info("Updated practice type ID: {}", id);
        return updated;
    }

    /**
     * Toggle practice type active status.
     * Requirements: 15.3
     */
    public PracticeType togglePracticeTypeStatus(Long id) {
        logger.info("Toggling status for practice type ID: {}", id);

        PracticeType practiceType = practiceTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy loại bài tập với ID: " + id));

        practiceType.setIsActive(!practiceType.getIsActive());
        PracticeType updated = practiceTypeRepository.save(practiceType);

        logger.info("Toggled practice type ID {} to isActive: {}", id, updated.getIsActive());
        return updated;
    }

    /**
     * Convert PracticeType to DTO.
     */
    public PracticeTypeDTO convertPracticeTypeToDTO(PracticeType practiceType) {
        PracticeTypeDTO dto = new PracticeTypeDTO();
        dto.setId(practiceType.getId());
        dto.setCode(practiceType.getCode());
        dto.setName(practiceType.getName());
        dto.setDescription(practiceType.getDescription());
        dto.setIsActive(practiceType.getIsActive());
        dto.setCreatedAt(practiceType.getCreatedAt());
        dto.setUpdatedAt(practiceType.getUpdatedAt());
        
        // Count templates
        Long templateCount = practiceTemplateRepository.countByPracticeTypeId(practiceType.getId());
        dto.setTemplateCount(templateCount != null ? templateCount.intValue() : 0);
        
        return dto;
    }

    // ==================== Practice Template Management ====================

    /**
     * Get all practice templates.
     * Requirements: 16.1
     */
    public List<PracticeTemplate> getAllPracticeTemplates() {
        logger.debug("Fetching all practice templates");
        return practiceTemplateRepository.findAll();
    }

    /**
     * Get practice template by ID.
     */
    public PracticeTemplate getPracticeTemplateById(Long id) {
        return practiceTemplateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mẫu bài tập với ID: " + id));
    }

    /**
     * Create a new practice template.
     * Requirements: 16.1, 16.2
     */
    public PracticeTemplate createPracticeTemplate(CreatePracticeTemplateRequest request) {
        logger.info("Creating practice template for type ID: {} and level ID: {}", 
                request.getPracticeTypeId(), request.getLevelId());

        PracticeType practiceType = practiceTypeRepository.findById(request.getPracticeTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy loại bài tập với ID: " + request.getPracticeTypeId()));

        VocabularyLevel level = levelRepository.findById(request.getLevelId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy cấp độ với ID: " + request.getLevelId()));

        PracticeTemplate template = new PracticeTemplate();
        template.setPracticeType(practiceType);
        template.setLevel(level);
        template.setMinDifficulty(request.getMinDifficulty());
        template.setMaxDifficulty(request.getMaxDifficulty());
        template.setConfigJson(request.getConfigJson());
        template.setIsActive(true);

        PracticeTemplate saved = practiceTemplateRepository.save(template);
        logger.info("Created practice template with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Update an existing practice template.
     * Requirements: 16.2
     */
    public PracticeTemplate updatePracticeTemplate(Long id, UpdatePracticeTemplateRequest request) {
        logger.info("Updating practice template ID: {}", id);

        PracticeTemplate template = practiceTemplateRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mẫu bài tập với ID: " + id));

        if (request.getMinDifficulty() != null) {
            template.setMinDifficulty(request.getMinDifficulty());
        }
        if (request.getMaxDifficulty() != null) {
            template.setMaxDifficulty(request.getMaxDifficulty());
        }
        if (request.getConfigJson() != null) {
            template.setConfigJson(request.getConfigJson());
        }
        if (request.getIsActive() != null) {
            template.setIsActive(request.getIsActive());
        }

        PracticeTemplate updated = practiceTemplateRepository.save(template);
        logger.info("Updated practice template ID: {}", id);
        return updated;
    }

    /**
     * Convert PracticeTemplate to DTO.
     */
    public PracticeTemplateDTO convertPracticeTemplateToDTO(PracticeTemplate template) {
        PracticeTemplateDTO dto = new PracticeTemplateDTO();
        dto.setId(template.getId());
        dto.setPracticeTypeId(template.getPracticeType().getId());
        dto.setPracticeTypeCode(template.getPracticeType().getCode());
        dto.setPracticeTypeName(template.getPracticeType().getName());
        dto.setLevelId(template.getLevel().getId());
        dto.setLevelCode(template.getLevel().getCode());
        dto.setLevelName(template.getLevel().getName());
        dto.setMinDifficulty(template.getMinDifficulty());
        dto.setMaxDifficulty(template.getMaxDifficulty());
        dto.setConfigJson(template.getConfigJson());
        dto.setIsActive(template.getIsActive());
        dto.setCreatedAt(template.getCreatedAt());
        dto.setUpdatedAt(template.getUpdatedAt());
        return dto;
    }

    // ==================== Statistics Methods ====================

    /**
     * Get overall vocabulary statistics.
     * Requirements: 18.1, 18.4
     */
    public VocabularyStatisticsDTO getStatistics(Long levelId, Long topicId) {
        logger.info("Getting vocabulary statistics - levelId: {}, topicId: {}", levelId, topicId);

        VocabularyStatisticsDTO stats = new VocabularyStatisticsDTO();

        // Total vocabularies
        stats.setTotalWords(vocabularyRepository.count());
        
        // Count by status
        stats.setDraftCount(vocabularyRepository.countByStatus(VocabularyStatus.DRAFT));
        stats.setReviewCount(vocabularyRepository.countByStatus(VocabularyStatus.REVIEW));
        stats.setActiveCount(vocabularyRepository.countByStatus(VocabularyStatus.ACTIVE));
        stats.setArchivedCount(vocabularyRepository.countByStatus(VocabularyStatus.ARCHIVED));

        // Vocabulary by level
        java.util.Map<String, Long> byLevel = new java.util.HashMap<>();
        for (VocabularyLevel level : levelRepository.findAll()) {
            Long count = vocabularyRepository.countByLevelId(level.getId());
            byLevel.put(level.getName(), count);
        }
        stats.setVocabularyByLevel(byLevel);

        // Vocabulary by status
        java.util.Map<String, Long> byStatus = new java.util.HashMap<>();
        for (VocabularyStatus status : VocabularyStatus.values()) {
            Long count = vocabularyRepository.countByStatus(status);
            byStatus.put(status.name(), count);
        }
        stats.setVocabularyByStatus(byStatus);

        // Total learners and reviews from UserVocabulary
        List<UserVocabulary> allUserVocabs = userVocabularyRepository.findAll();
        stats.setTotalLearners((long) allUserVocabs.stream()
                .map(uv -> uv.getUser().getId())
                .distinct()
                .count());
        
        long totalReviews = allUserVocabs.stream()
                .mapToLong(UserVocabulary::getReviewCount)
                .sum();
        stats.setTotalReviews(totalReviews);

        // Average correct rate
        long totalCorrect = allUserVocabs.stream()
                .mapToLong(UserVocabulary::getCorrectCount)
                .sum();
        stats.setAverageCorrectRate(totalReviews > 0 ? (double) totalCorrect / totalReviews * 100 : 0.0);

        return stats;
    }

    /**
     * Get most difficult words (highest wrong rate).
     * Requirements: 18.1
     */
    public List<VocabularyStatisticsDTO.DifficultWordDTO> getDifficultWords(Long levelId, Long topicId, int limit) {
        logger.info("Getting difficult words - levelId: {}, topicId: {}, limit: {}", levelId, topicId, limit);

        List<Object[]> results = vocabularyRepository.findMostDifficultVocabularies(
                levelId, topicId, org.springframework.data.domain.PageRequest.of(0, limit));

        return results.stream()
                .map(row -> {
                    Vocabulary vocab = (Vocabulary) row[0];
                    Long wrongTotal = ((Number) row[1]).longValue();
                    Long reviewTotal = ((Number) row[2]).longValue();
                    
                    return new VocabularyStatisticsDTO.DifficultWordDTO(
                            vocab.getId(),
                            vocab.getWord(),
                            vocab.getMeaningVi(),
                            vocab.getLevel().getName(),
                            vocab.getTopic().getName(),
                            wrongTotal,
                            reviewTotal  // This becomes totalAttempts in the DTO
                    );
                })
                .filter(dto -> dto.getTotalAttempts() > 0) // Only include words that have been reviewed
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * Get topic statistics.
     * Requirements: 18.2, 18.3
     */
    public List<VocabularyStatisticsDTO.TopicStatDTO> getTopicStatistics(Long levelId) {
        logger.info("Getting topic statistics - levelId: {}", levelId);

        List<VocabularyTopic> topics;
        if (levelId != null) {
            topics = topicRepository.findByLevelId(levelId);
        } else {
            topics = topicRepository.findAll();
        }

        return topics.stream()
                .map(topic -> {
                    VocabularyStatisticsDTO.TopicStatDTO stat = new VocabularyStatisticsDTO.TopicStatDTO();
                    stat.setTopicId(topic.getId());
                    stat.setTopicName(topic.getName());
                    stat.setLevelName(topic.getLevel().getName());
                    stat.setTotalWords(vocabularyRepository.countByTopicIdAndStatus(topic.getId(), VocabularyStatus.ACTIVE));

                    // Get user vocabulary stats for this topic
                    List<UserVocabulary> topicUserVocabs = userVocabularyRepository.findAll().stream()
                            .filter(uv -> uv.getVocabulary().getTopic().getId().equals(topic.getId()))
                            .collect(java.util.stream.Collectors.toList());

                    // Count learned words (words that have been reviewed at least once)
                    long learnedWords = topicUserVocabs.stream()
                            .filter(uv -> uv.getReviewCount() > 0)
                            .map(uv -> uv.getVocabulary().getId())
                            .distinct()
                            .count();
                    stat.setLearnedWords(learnedWords);

                    stat.setTotalLearners((long) topicUserVocabs.stream()
                            .map(uv -> uv.getUser().getId())
                            .distinct()
                            .count());

                    long totalReviews = topicUserVocabs.stream()
                            .mapToLong(UserVocabulary::getReviewCount)
                            .sum();
                    stat.setTotalReviews(totalReviews);

                    long totalWrong = topicUserVocabs.stream()
                            .mapToLong(UserVocabulary::getWrongCount)
                            .sum();
                    stat.setAverageWrongRate(totalReviews > 0 ? (double) totalWrong / totalReviews * 100 : 0.0);

                    double avgDifficulty = topicUserVocabs.stream()
                            .mapToInt(UserVocabulary::getUserDifficulty)
                            .average()
                            .orElse(0.0);
                    stat.setAverageDifficulty(avgDifficulty);

                    return stat;
                })
                .collect(java.util.stream.Collectors.toList());
    }
}
