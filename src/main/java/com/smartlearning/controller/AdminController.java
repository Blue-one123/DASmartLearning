package com.smartlearning.controller;

import com.smartlearning.dto.ApiResponse;
import com.smartlearning.dto.QuestionListItemDTO;
import com.smartlearning.dto.UserDTO;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.Student;
import com.smartlearning.entity.Teacher;
import com.smartlearning.entity.User;
import com.smartlearning.repository.QuestionRepository;
import com.smartlearning.repository.StudentRepository;
import com.smartlearning.repository.TeacherRepository;
import com.smartlearning.repository.UserRepository;
import com.smartlearning.util.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {
    
    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Autowired
    private com.smartlearning.repository.ClassroomRepository classroomRepository;

    @Autowired
    public AdminController(UserRepository userRepository, TeacherRepository teacherRepository, StudentRepository studentRepository, QuestionRepository questionRepository, PasswordEncoder passwordEncoder, com.smartlearning.repository.ClassroomRepository classroomRepository) {
        this.userRepository = userRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.questionRepository = questionRepository;
        this.passwordEncoder = passwordEncoder;
        this.classroomRepository = classroomRepository;
    }
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        // Fetch all users including students and teachers
        List<Student> students = studentRepository.findAll();
        List<Teacher> teachers = teacherRepository.findAll();
        List<User> baseUsers = userRepository.findAll();
        
        // Combine all users into a single list
        List<User> allUsers = new ArrayList<>();
        
        // Add all students (cast to User)
        allUsers.addAll(students);
        
        // Add all teachers (cast to User)
        allUsers.addAll(teachers);
        
        // Add base users (SUPER_ADMIN, PARENT, etc.) - only if not already added as student/teacher
        for (User user : baseUsers) {
            boolean alreadyAdded = false;
            for (User addedUser : allUsers) {
                if (addedUser.getId().equals(user.getId())) {
                    alreadyAdded = true;
                    break;
                }
            }
            if (!alreadyAdded) {
                allUsers.add(user);
            }
        }
        
        // Convert to DTOs to avoid circular reference issues
        List<UserDTO> userDTOs = allUsers.stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách người dùng thành công", userDTOs));
    }
    
    @PostMapping("/teachers")
    public ResponseEntity<?> createTeacher(@RequestBody Teacher teacher) {
        if (userRepository.existsByUsername(teacher.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Username đã tồn tại"));
        }
        
        teacher.setPassword(passwordEncoder.encode(teacher.getPassword()));
        teacher.setRole(User.Role.TEACHER);
        teacher.setIsActive(true);
        
        Teacher savedTeacher = teacherRepository.save(teacher);
        UserDTO teacherDTO = UserMapper.toDTO(savedTeacher);
        return ResponseEntity.ok(ApiResponse.success("Tạo giáo viên thành công", teacherDTO));
    }
    
    @PostMapping("/students")
    public ResponseEntity<?> createStudent(@RequestBody Student student) {
        if (userRepository.existsByUsername(student.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Username đã tồn tại"));
        }
        
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        student.setRole(User.Role.STUDENT);
        student.setIsActive(true);
        
        Student savedStudent = studentRepository.save(student);
        UserDTO studentDTO = UserMapper.toDTO(savedStudent);
        return ResponseEntity.ok(ApiResponse.success("Tạo học sinh thành công", studentDTO));
    }
    
    @GetMapping("/teachers")
    public ResponseEntity<?> getAllTeachers() {
        List<Teacher> teachers = teacherRepository.findAll();
        List<UserDTO> teacherDTOs = teachers.stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách giáo viên thành công", teacherDTOs));
    }
    
    @GetMapping("/students")
    public ResponseEntity<?> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        List<UserDTO> studentDTOs = students.stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách học sinh thành công", studentDTOs));
    }
    
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userUpdate) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Người dùng không tồn tại"));
        }
        
        // Update basic fields
        if (userUpdate.getFullName() != null) {
            user.setFullName(userUpdate.getFullName());
        }
        if (userUpdate.getEmail() != null) {
            user.setEmail(userUpdate.getEmail());
        }
        if (userUpdate.getPhone() != null) {
            user.setPhone(userUpdate.getPhone());
        }
        if (userUpdate.getIsActive() != null) {
            user.setIsActive(userUpdate.getIsActive());
        }
        
        // Update password if provided
        if (userUpdate.getPassword() != null && !userUpdate.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userUpdate.getPassword()));
        }
        
        // Update Student-specific fields
        if (user instanceof Student && userUpdate instanceof Student) {
            Student student = (Student) user;
            Student studentUpdate = (Student) userUpdate;
            if (studentUpdate.getStudentCode() != null) {
                student.setStudentCode(studentUpdate.getStudentCode());
            }
            if (studentUpdate.getGender() != null) {
                student.setGender(studentUpdate.getGender());
            }
            if (studentUpdate.getDateOfBirth() != null) {
                student.setDateOfBirth(studentUpdate.getDateOfBirth());
            }
        }
        
        // Update Teacher-specific fields
        if (user instanceof Teacher && userUpdate instanceof Teacher) {
            Teacher teacher = (Teacher) user;
            Teacher teacherUpdate = (Teacher) userUpdate;
            if (teacherUpdate.getTeacherCode() != null) {
                teacher.setTeacherCode(teacherUpdate.getTeacherCode());
            }
            if (teacherUpdate.getSpecialization() != null) {
                teacher.setSpecialization(teacherUpdate.getSpecialization());
            }
        }
        
        User savedUser = userRepository.save(user);
        UserDTO userDTO = UserMapper.toDTO(savedUser);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật người dùng thành công", userDTO));
    }
    
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Người dùng không tồn tại"));
        }
        
        userRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa người dùng thành công", null));
    }
    
    /**
     * Get all questions from all teachers (Admin only)
     * GET /admin/questions/all
     */
    @GetMapping("/questions/all")
    public ResponseEntity<?> getAllQuestions() {
        List<Question> questions = questionRepository.findAll();
        
        List<QuestionListItemDTO> questionDTOs = questions.stream()
                .map(this::convertToListItemDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách câu hỏi thành công", questionDTOs));
    }
    
    /**
     * Convert Question entity to QuestionListItemDTO
     */
    private QuestionListItemDTO convertToListItemDTO(Question question) {
        QuestionListItemDTO dto = new QuestionListItemDTO();
        dto.setId(question.getId());
        
        // Use correct method names from Question entity
        String content = question.getContent();
        dto.setContentPreview(content != null && content.length() > 100 
            ? content.substring(0, 100) + "..." 
            : content);
        
        dto.setType(question.getType());
        dto.setDifficulty(question.getDifficulty());
        dto.setCognitiveLevel(question.getCognitiveLevel());
        dto.setPoints(question.getPoints());
        dto.setGrade(question.getGrade());
        dto.setIsUsedInTest(question.getIsUsedInTest());
        
        if (question.getTopic() != null) {
            dto.setTopicName(question.getTopic().getName());
            
            if (question.getTopic().getSubject() != null) {
                dto.setSubjectName(question.getTopic().getSubject().getName());
            }
        }
        
        if (question.getCreatedBy() != null) {
            dto.setCreatedById(question.getCreatedBy().getId());
            dto.setCreatedByName(question.getCreatedBy().getFullName());
        }
        
        dto.setCreatedAt(question.getCreatedAt());
        dto.setLastModified(question.getLastModified());
        
        return dto;
    }
    
    /**
     * Get all classrooms from all teachers (Admin only)
     * GET /admin/classrooms
     */
    @GetMapping("/classrooms")
    public ResponseEntity<?> getAllClassrooms() {
        List<com.smartlearning.entity.Classroom> classrooms = classroomRepository.findAll();
        
        List<com.smartlearning.dto.ClassroomDTO> classroomDTOs = classrooms.stream()
                .map(this::convertToClassroomDTO)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách lớp học thành công", classroomDTOs));
    }
    
    /**
     * Delete a classroom (Admin only)
     * DELETE /admin/classrooms/{id}
     */
    @DeleteMapping("/classrooms/{id}")
    public ResponseEntity<?> deleteClassroom(@PathVariable Long id) {
        if (!classroomRepository.existsById(id)) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Lớp học không tồn tại"));
        }
        
        classroomRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa lớp học thành công", null));
    }
    
    /**
     * Convert Classroom entity to ClassroomDTO
     */
    private com.smartlearning.dto.ClassroomDTO convertToClassroomDTO(com.smartlearning.entity.Classroom classroom) {
        com.smartlearning.dto.ClassroomDTO dto = new com.smartlearning.dto.ClassroomDTO();
        dto.setId(classroom.getId());
        dto.setName(classroom.getName());
        dto.setClassCode(classroom.getClassCode());
        dto.setGrade(classroom.getGrade());
        dto.setSchoolYear(classroom.getSchoolYear());
        dto.setIsActive(classroom.getIsActive());
        dto.setCreatedAt(classroom.getCreatedAt());
        
        if (classroom.getTeacher() != null) {
            dto.setTeacherId(classroom.getTeacher().getId());
            dto.setTeacherName(classroom.getTeacher().getFullName());
        }
        
        if (classroom.getStudents() != null) {
            dto.setStudentCount(classroom.getStudents().size());
        }
        
        return dto;
    }
}
