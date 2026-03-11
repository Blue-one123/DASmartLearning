package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Topic;
import com.smartlearning.repository.SubjectRepository;
import com.smartlearning.repository.TopicRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/public")
@Validated
public class PublicController {
    
    private final SubjectRepository subjectRepository;
    private final TopicRepository topicRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public PublicController(SubjectRepository subjectRepository, TopicRepository topicRepository, PasswordEncoder passwordEncoder) {
        this.subjectRepository = subjectRepository;
        this.topicRepository = topicRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @GetMapping("/subjects")
    public ResponseEntity<?> getAllSubjects() {
        List<Subject> subjects = subjectRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách môn học thành công", subjects));
    }
    
    @GetMapping("/subjects/{id}")
    public ResponseEntity<?> getSubjectById(@PathVariable @NotNull @Positive(message = "ID môn học phải là số dương") Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Môn học không tồn tại"));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin môn học thành công", subject));
    }
    
    @GetMapping("/subjects/{id}/topics")
    public ResponseEntity<?> getSubjectTopics(@PathVariable @NotNull @Positive(message = "ID môn học phải là số dương") Long id) {
        List<Topic> topics = topicRepository.findBySubjectId(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chủ đề thành công", topics));
    }
    
    @GetMapping("/topics")
    public ResponseEntity<?> getAllTopics() {
        List<Topic> topics = topicRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách chủ đề thành công", topics));
    }
    
    @GetMapping("/topics/{id}")
    public ResponseEntity<?> getTopicById(@PathVariable Long id) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Chủ đề không tồn tại"));
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin chủ đề thành công", topic));
    }
    
    @GetMapping("/test-password")
    public ResponseEntity<?> testPassword(@RequestParam String password) {
        String encoded = passwordEncoder.encode(password);
        return ResponseEntity.ok(ApiResponse.success("Password encoded", encoded));
    }
    
    @GetMapping("/verify-password")
    public ResponseEntity<?> verifyPassword(@RequestParam String raw, @RequestParam String encoded) {
        boolean matches = passwordEncoder.matches(raw, encoded);
        return ResponseEntity.ok(ApiResponse.success("Verification result", matches));
    }
}
