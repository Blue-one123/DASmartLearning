package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.CreateLessonRequest;
import com.smartlearning.dto.LessonDTO;
import com.smartlearning.entity.Teacher;
import com.smartlearning.entity.User;
import com.smartlearning.repository.TeacherRepository;
import com.smartlearning.repository.UserRepository;
import com.smartlearning.service.LessonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lessons")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    /**
     * Create a new lesson - Teacher/Admin only
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<?> createLesson(
            @Valid @RequestBody CreateLessonRequest request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            LessonDTO lesson = lessonService.createLesson(request, teacherId);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Tạo bài giảng thành công", lesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Update a lesson - Teacher/Admin only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<?> updateLesson(
            @PathVariable Long id,
            @Valid @RequestBody CreateLessonRequest request,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            LessonDTO lesson = lessonService.updateLesson(id, request, teacherId);
            return ResponseEntity.ok(ApiResponse.success("Cập nhật bài giảng thành công", lesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Delete a lesson - Teacher/Admin only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<?> deleteLesson(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            lessonService.deleteLesson(id, teacherId);
            return ResponseEntity.ok(ApiResponse.success("Xóa bài giảng thành công", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Get lesson by ID - All authenticated users
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getLessonById(@PathVariable Long id) {
        try {
            LessonDTO lesson = lessonService.getLessonById(id);
            return ResponseEntity.ok(ApiResponse.success("Lấy bài giảng thành công", lesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }


    /**
     * Get all lessons with filters - Teacher/Admin only
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<?> getLessons(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());
            Page<LessonDTO> lessons = lessonService.getLessons(search, subjectId, topicId, creatorId, pageable);
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bài giảng thành công", lessons));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Get published lessons for students
     */
    @GetMapping("/published")
    public ResponseEntity<?> getPublishedLessons(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) String grade,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Pageable pageable = PageRequest.of(page, Math.min(size, 100));
            Page<LessonDTO> lessons = lessonService.getPublishedLessons(subjectId, topicId, grade, pageable);
            return ResponseEntity.ok(ApiResponse.success("Lấy danh sách bài giảng thành công", lessons));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Get popular lessons
     */
    @GetMapping("/popular")
    public ResponseEntity<?> getPopularLessons(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long subjectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, Math.min(size, 50));
            Page<LessonDTO> lessons = lessonService.getPopularLessons(search, subjectId, pageable);
            return ResponseEntity.ok(ApiResponse.success("Lấy bài giảng phổ biến thành công", lessons));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Increment view count when student watches a lesson
     */
    @PostMapping("/{id}/view")
    public ResponseEntity<?> incrementViewCount(@PathVariable Long id) {
        try {
            LessonDTO lesson = lessonService.incrementViewCount(id);
            return ResponseEntity.ok(ApiResponse.success("Đã cập nhật lượt xem", lesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    /**
     * Toggle publish status - Teacher/Admin only
     */
    @PostMapping("/{id}/toggle-publish")
    @PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
    public ResponseEntity<?> togglePublish(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long teacherId = getTeacherIdFromAuth(authentication);
            LessonDTO lesson = lessonService.togglePublish(id, teacherId);
            String message = lesson.getIsPublished() ? "Đã xuất bản bài giảng" : "Đã ẩn bài giảng";
            return ResponseEntity.ok(ApiResponse.success(message, lesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lỗi: " + e.getMessage()));
        }
    }

    private Long getTeacherIdFromAuth(Authentication authentication) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Teacher teacher = teacherRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        return teacher.getId();
    }
}
