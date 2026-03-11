package com.smartlearning.service;

import com.smartlearning.dto.CreateLessonRequest;
import com.smartlearning.dto.LessonDTO;
import com.smartlearning.entity.Lesson;
import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Teacher;
import com.smartlearning.entity.Topic;
import com.smartlearning.repository.LessonRepository;
import com.smartlearning.repository.SubjectRepository;
import com.smartlearning.repository.TeacherRepository;
import com.smartlearning.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    public LessonDTO createLesson(CreateLessonRequest request, Long teacherId) {
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));

        Topic topic = null;
        if (request.getTopicId() != null) {
            topic = topicRepository.findById(request.getTopicId())
                    .orElseThrow(() -> new RuntimeException("Chủ đề không tồn tại"));
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Giáo viên không tồn tại"));

        Lesson lesson = new Lesson();
        lesson.setTitle(request.getTitle());
        lesson.setDescription(request.getDescription());
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setThumbnailUrl(request.getThumbnailUrl());
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setSubject(subject);
        lesson.setTopic(topic);
        lesson.setCreatedBy(teacher);
        lesson.setGrade(request.getGrade());
        lesson.setOrderIndex(request.getOrderIndex());
        lesson.setIsPublished(request.getIsPublished() != null ? request.getIsPublished() : false);

        Lesson saved = lessonRepository.save(lesson);
        return convertToDTO(saved);
    }

    public LessonDTO updateLesson(Long lessonId, CreateLessonRequest request, Long teacherId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

        // Check ownership
        if (!lesson.getCreatedBy().getId().equals(teacherId)) {
            throw new RuntimeException("Bạn không có quyền sửa bài giảng này");
        }

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));

        Topic topic = null;
        if (request.getTopicId() != null) {
            topic = topicRepository.findById(request.getTopicId())
                    .orElseThrow(() -> new RuntimeException("Chủ đề không tồn tại"));
        }

        lesson.setTitle(request.getTitle());
        lesson.setDescription(request.getDescription());
        lesson.setVideoUrl(request.getVideoUrl());
        lesson.setThumbnailUrl(request.getThumbnailUrl());
        lesson.setDurationMinutes(request.getDurationMinutes());
        lesson.setSubject(subject);
        lesson.setTopic(topic);
        lesson.setGrade(request.getGrade());
        lesson.setOrderIndex(request.getOrderIndex());
        if (request.getIsPublished() != null) {
            lesson.setIsPublished(request.getIsPublished());
        }

        Lesson saved = lessonRepository.save(lesson);
        return convertToDTO(saved);
    }

    public void deleteLesson(Long lessonId, Long teacherId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

        if (!lesson.getCreatedBy().getId().equals(teacherId)) {
            throw new RuntimeException("Bạn không có quyền xóa bài giảng này");
        }

        lessonRepository.delete(lesson);
    }

    public LessonDTO getLessonById(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));
        return convertToDTO(lesson);
    }


    public LessonDTO incrementViewCount(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));
        lesson.setViewCount(lesson.getViewCount() + 1);
        Lesson saved = lessonRepository.save(lesson);
        return convertToDTO(saved);
    }

    public LessonDTO togglePublish(Long lessonId, Long teacherId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài giảng không tồn tại"));

        if (!lesson.getCreatedBy().getId().equals(teacherId)) {
            throw new RuntimeException("Bạn không có quyền thay đổi trạng thái bài giảng này");
        }

        lesson.setIsPublished(!lesson.getIsPublished());
        Lesson saved = lessonRepository.save(lesson);
        return convertToDTO(saved);
    }

    @Transactional(readOnly = true)
    public Page<LessonDTO> getLessons(String search, Long subjectId, Long topicId, Long creatorId, Pageable pageable) {
        Page<Lesson> lessons = lessonRepository.searchWithFilters(search, subjectId, topicId, creatorId, pageable);
        return lessons.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<LessonDTO> getPublishedLessons(Long subjectId, Long topicId, String grade, Pageable pageable) {
        Page<Lesson> lessons = lessonRepository.findPublishedWithFilters(subjectId, topicId, grade, pageable);
        return lessons.map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Page<LessonDTO> getPopularLessons(String search, Long subjectId, Pageable pageable) {
        Page<Lesson> lessons = lessonRepository.findPopularLessons(search, subjectId, pageable);
        return lessons.map(this::convertToDTO);
    }

    private LessonDTO convertToDTO(Lesson lesson) {
        LessonDTO dto = new LessonDTO();
        dto.setId(lesson.getId());
        dto.setTitle(lesson.getTitle());
        dto.setDescription(lesson.getDescription());
        dto.setVideoUrl(lesson.getVideoUrl());
        dto.setThumbnailUrl(lesson.getThumbnailUrl());
        dto.setDurationMinutes(lesson.getDurationMinutes());
        dto.setGrade(lesson.getGrade());
        dto.setOrderIndex(lesson.getOrderIndex());
        dto.setIsPublished(lesson.getIsPublished());
        dto.setViewCount(lesson.getViewCount());
        dto.setCreatedAt(lesson.getCreatedAt());
        dto.setUpdatedAt(lesson.getUpdatedAt());

        if (lesson.getSubject() != null) {
            dto.setSubjectId(lesson.getSubject().getId());
            dto.setSubjectName(lesson.getSubject().getName());
        }
        if (lesson.getTopic() != null) {
            dto.setTopicId(lesson.getTopic().getId());
            dto.setTopicName(lesson.getTopic().getName());
        }
        if (lesson.getCreatedBy() != null) {
            dto.setCreatedById(lesson.getCreatedBy().getId());
            dto.setCreatedByName(lesson.getCreatedBy().getFullName());
        }
        return dto;
    }
}
