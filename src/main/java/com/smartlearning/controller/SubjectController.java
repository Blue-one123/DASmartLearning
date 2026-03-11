package com.smartlearning.controller;

import com.smartlearning.dto.*;
import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Topic;
import com.smartlearning.repository.SubjectRepository;
import com.smartlearning.repository.TopicRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/subjects")
@PreAuthorize("hasAnyRole('TEACHER', 'SUPER_ADMIN')")
public class SubjectController {

    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;

    @Autowired
    public SubjectController(SubjectRepository subjectRepository, TopicRepository topicRepository) {
        this.subjectRepository = subjectRepository;
        this.topicRepository = topicRepository;
    }

    // ==================== SUBJECT ENDPOINTS ====================

    @GetMapping
    public ResponseEntity<ApiResponse<List<Subject>>> getAllSubjects() {
        List<Subject> subjects = subjectRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách môn học thành công", subjects));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Subject>> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        if (subjectRepository.findByName(request.getName()).isPresent()) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("Môn học đã tồn tại"));
        }
        
        Subject subject = new Subject();
        subject.setName(request.getName());
        subject.setCode(request.getCode());
        subject.setDescription(request.getDescription());
        subject.setIcon(request.getIcon());
        
        Subject saved = subjectRepository.save(subject);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo môn học thành công", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Subject>> updateSubject(
            @PathVariable Long id, 
            @Valid @RequestBody CreateSubjectRequest request) {
        
        Subject subject = subjectRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));
        
        subject.setName(request.getName());
        subject.setCode(request.getCode());
        subject.setDescription(request.getDescription());
        subject.setIcon(request.getIcon());
        
        Subject saved = subjectRepository.save(subject);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật môn học thành công", saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSubject(@PathVariable Long id) {
        Subject subject = subjectRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));
        
        subjectRepository.delete(subject);
        return ResponseEntity.ok(ApiResponse.success("Xóa môn học thành công", null));
    }

    // ==================== TOPIC ENDPOINTS ====================

    @GetMapping("/{subjectId}/topics")
    public ResponseEntity<ApiResponse<List<TopicDTO>>> getTopicsBySubject(@PathVariable Long subjectId) {
        List<Topic> topics = topicRepository.findBySubjectId(subjectId);
        List<TopicDTO> dtos = topics.stream()
            .map(t -> new TopicDTO(t.getId(), t.getName(), t.getDescription(), 
                t.getGrade(), t.getSubject().getId(), t.getSubject().getName()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chủ đề thành công", dtos));
    }

    @PostMapping("/topics")
    public ResponseEntity<ApiResponse<TopicDTO>> createTopic(@Valid @RequestBody CreateTopicRequest request) {
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));
        
        Topic topic = new Topic();
        topic.setName(request.getName());
        topic.setDescription(request.getDescription());
        topic.setSubject(subject);
        topic.setGrade(request.getGrade());
        
        Topic saved = topicRepository.save(topic);
        TopicDTO dto = new TopicDTO(saved.getId(), saved.getName(), saved.getDescription(),
            saved.getGrade(), subject.getId(), subject.getName());
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo chủ đề thành công", dto));
    }

    @PutMapping("/topics/{id}")
    public ResponseEntity<ApiResponse<TopicDTO>> updateTopic(
            @PathVariable Long id,
            @Valid @RequestBody CreateTopicRequest request) {
        
        Topic topic = topicRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chủ đề không tồn tại"));
        
        Subject subject = subjectRepository.findById(request.getSubjectId())
            .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));
        
        topic.setName(request.getName());
        topic.setDescription(request.getDescription());
        topic.setSubject(subject);
        topic.setGrade(request.getGrade());
        
        Topic saved = topicRepository.save(topic);
        TopicDTO dto = new TopicDTO(saved.getId(), saved.getName(), saved.getDescription(),
            saved.getGrade(), subject.getId(), subject.getName());
        
        return ResponseEntity.ok(ApiResponse.success("Cập nhật chủ đề thành công", dto));
    }

    @DeleteMapping("/topics/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTopic(@PathVariable Long id) {
        Topic topic = topicRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chủ đề không tồn tại"));
        
        topicRepository.delete(topic);
        return ResponseEntity.ok(ApiResponse.success("Xóa chủ đề thành công", null));
    }

    @GetMapping("/topics")
    public ResponseEntity<ApiResponse<List<TopicDTO>>> getAllTopics() {
        List<Topic> topics = topicRepository.findAll();
        List<TopicDTO> dtos = topics.stream()
            .map(t -> new TopicDTO(t.getId(), t.getName(), t.getDescription(),
                t.getGrade(), t.getSubject().getId(), t.getSubject().getName()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chủ đề thành công", dtos));
    }
}
