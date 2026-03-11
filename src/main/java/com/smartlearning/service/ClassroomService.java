package com.smartlearning.service;

import com.smartlearning.dto.*;
import com.smartlearning.entity.Classroom;
import com.smartlearning.entity.Student;
import com.smartlearning.entity.Teacher;
import com.smartlearning.entity.TestSubmission;
import com.smartlearning.exception.ClassroomNotFoundException;
import com.smartlearning.exception.StudentNotInClassroomException;
import com.smartlearning.exception.UnauthorizedAccessException;
import com.smartlearning.repository.ClassroomRepository;
import com.smartlearning.repository.StudentRepository;
import com.smartlearning.repository.TeacherRepository;
import com.smartlearning.repository.TestSubmissionRepository;
import com.smartlearning.util.InputSanitizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClassroomService {

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TestSubmissionRepository testSubmissionRepository;

    @Autowired
    private InputSanitizer inputSanitizer;

    // ==================== CORE CRUD OPERATIONS ====================

    /**
     * Create a new classroom with unique class code
     */
    public ClassroomDTO createClassroom(CreateClassroomRequest request, Long teacherId) {
        // Fetch teacher
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy giáo viên"));

        // Generate unique class code
        String classCode = generateUniqueClassCode();

        // Create classroom entity
        Classroom classroom = new Classroom();
        classroom.setName(request.getName());
        classroom.setClassCode(classCode);
        classroom.setGrade(request.getGrade());
        classroom.setSchoolYear(request.getSchoolYear());
        classroom.setTeacher(teacher);
        classroom.setIsActive(true);

        // Save classroom
        Classroom savedClassroom = classroomRepository.save(classroom);

        // Convert to DTO
        return convertToDTO(savedClassroom);
    }

    /**
     * Get classroom detail with student count
     */
    public ClassroomDTO getClassroomDetail(Long classroomId, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch classroom with students
        Classroom classroom = classroomRepository.findByIdWithStudents(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));

        return convertToDTO(classroom);
    }

    /**
     * Get all classrooms for a teacher
     */
    public List<ClassroomDTO> getTeacherClassrooms(Long teacherId) {
        List<Classroom> classrooms = classroomRepository.findByTeacherId(teacherId);
        return classrooms.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get classrooms filtered by active status
     */
    public List<ClassroomDTO> getTeacherClassroomsByStatus(Long teacherId, Boolean isActive) {
        List<Classroom> classrooms = classroomRepository.findByTeacherIdAndIsActive(teacherId, isActive);
        return classrooms.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update classroom information
     */
    public ClassroomDTO updateClassroom(Long classroomId, UpdateClassroomRequest request, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch classroom
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));

        // Update fields
        classroom.setName(request.getName());
        classroom.setGrade(request.getGrade());
        classroom.setSchoolYear(request.getSchoolYear());

        // Save
        Classroom updatedClassroom = classroomRepository.save(classroom);

        return convertToDTO(updatedClassroom);
    }

    /**
     * Toggle classroom active status
     */
    public ClassroomDTO toggleClassroomStatus(Long classroomId, Boolean isActive, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch classroom
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));

        // Update status
        classroom.setIsActive(isActive);

        // Save
        Classroom updatedClassroom = classroomRepository.save(classroom);

        return convertToDTO(updatedClassroom);
    }

    // ==================== STUDENT MANAGEMENT ====================

    /**
     * Get all students in a classroom with sorting by XP
     */
    public List<StudentSummaryDTO> getClassroomStudents(Long classroomId, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch students sorted by XP
        List<Student> students = studentRepository.findByClassroomIdOrderByTotalXPDesc(classroomId);

        return students.stream()
                .map(this::convertToStudentSummaryDTO)
                .collect(Collectors.toList());
    }

    /**
     * Search students in a classroom
     */
    public List<StudentSummaryDTO> searchStudents(Long classroomId, String searchTerm, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Sanitize search term to prevent injection attacks
        String sanitizedSearch = inputSanitizer.sanitizeSearchQuery(searchTerm);
        
        // If search term becomes empty after sanitization, return empty list
        if (sanitizedSearch.isEmpty()) {
            return new ArrayList<>();
        }

        // Search students with sanitized term
        List<Student> students = studentRepository.searchInClassroom(classroomId, sanitizedSearch);

        return students.stream()
                .map(this::convertToStudentSummaryDTO)
                .collect(Collectors.toList());
    }

    /**
     * Remove student from classroom
     */
    public void removeStudentFromClassroom(Long classroomId, Long studentId, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch student
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy học sinh"));

        // Verify student is in the classroom
        if (student.getClassroom() == null || !student.getClassroom().getId().equals(classroomId)) {
            throw new StudentNotInClassroomException();
        }

        // Remove student from classroom
        student.setClassroom(null);
        studentRepository.save(student);
    }

    // ==================== STATISTICS AND LEADERBOARD ====================

    /**
     * Get classroom statistics
     */
    public ClassroomStatsDTO getClassroomStats(Long classroomId, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch classroom with students
        Classroom classroom = classroomRepository.findByIdWithStatistics(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));

        // Calculate statistics
        List<Student> students = new ArrayList<>(classroom.getStudents());
        int totalStudents = students.size();
        int totalTests = classroom.getTests().size();

        // Calculate average score and completion rate
        double avgScore = 0.0;
        int totalSubmissions = 0;
        int totalPossibleSubmissions = totalStudents * totalTests;
        List<Integer> allScores = new ArrayList<>();

        for (Student student : students) {
            List<TestSubmission> submissions = testSubmissionRepository.findByStudentId(student.getId());
            for (TestSubmission submission : submissions) {
                if (submission.getScore() != null && submission.getStatus() == TestSubmission.SubmissionStatus.GRADED) {
                    allScores.add(submission.getScore());
                    totalSubmissions++;
                }
            }
        }

        // Calculate average score
        if (!allScores.isEmpty()) {
            avgScore = allScores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        }

        // Calculate completion rate
        double completionRate = totalPossibleSubmissions > 0 
                ? (double) totalSubmissions / totalPossibleSubmissions * 100 
                : 0.0;

        // Calculate score distribution
        Map<String, Integer> scoreDistribution = calculateScoreDistribution(allScores);

        return new ClassroomStatsDTO(
                totalStudents,
                Math.round(avgScore * 100.0) / 100.0,
                totalTests,
                Math.round(completionRate * 100.0) / 100.0,
                scoreDistribution
        );
    }

    /**
     * Get classroom leaderboard with period filter
     */
    public List<LeaderboardDTO> getLeaderboard(Long classroomId, String period, Long teacherId) {
        // Verify ownership
        verifyClassroomOwnership(classroomId, teacherId);

        // Fetch students sorted by XP
        List<Student> students = studentRepository.findByClassroomIdOrderByTotalXPDesc(classroomId);

        // Filter by period if needed
        LocalDateTime startDate = getStartDateForPeriod(period);

        List<LeaderboardDTO> leaderboard = new ArrayList<>();
        int rank = 1;

        for (Student student : students) {
            // Get test submissions for the period
            List<TestSubmission> submissions = testSubmissionRepository.findByStudentId(student.getId());
            
            // Filter by period
            if (startDate != null) {
                submissions = submissions.stream()
                        .filter(s -> s.getSubmittedAt() != null && s.getSubmittedAt().isAfter(startDate))
                        .collect(Collectors.toList());
            }

            int testsCompleted = (int) submissions.stream()
                    .filter(s -> s.getStatus() == TestSubmission.SubmissionStatus.GRADED)
                    .count();

            LeaderboardDTO dto = new LeaderboardDTO(
                    rank++,
                    student.getId(),
                    student.getFullName(),
                    student.getTotalXP(),
                    student.getLevel(),
                    testsCompleted,
                    student.getAvatar()
            );

            leaderboard.add(dto);
        }

        return leaderboard;
    }

    // ==================== HELPER METHODS ====================

    /**
     * Generate unique 8-character uppercase class code
     */
    public String generateUniqueClassCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        String classCode;

        do {
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                code.append(characters.charAt(random.nextInt(characters.length())));
            }
            classCode = code.toString();
        } while (classroomRepository.findByClassCode(classCode).isPresent());

        return classCode;
    }

    /**
     * Verify that the teacher owns the classroom
     * Throws UnauthorizedAccessException if teacher doesn't own the classroom
     * Throws ClassroomNotFoundException if classroom doesn't exist
     */
    public void verifyClassroomOwnership(Long classroomId, Long teacherId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));

        if (!classroom.getTeacher().getId().equals(teacherId)) {
            throw new UnauthorizedAccessException("Bạn không có quyền truy cập lớp học này");
        }
    }

    // ==================== CONVERSION METHODS ====================

    /**
     * Convert Classroom entity to ClassroomDTO
     */
    private ClassroomDTO convertToDTO(Classroom classroom) {
        ClassroomDTO dto = new ClassroomDTO();
        dto.setId(classroom.getId());
        dto.setName(classroom.getName());
        dto.setClassCode(classroom.getClassCode());
        dto.setGrade(classroom.getGrade());
        dto.setSchoolYear(classroom.getSchoolYear());
        dto.setTeacherId(classroom.getTeacher().getId());
        dto.setTeacherName(classroom.getTeacher().getFullName());
        dto.setStudentCount(classroom.getStudents() != null ? classroom.getStudents().size() : 0);
        dto.setIsActive(classroom.getIsActive());
        dto.setCreatedAt(classroom.getCreatedAt());
        return dto;
    }

    /**
     * Convert Student entity to StudentSummaryDTO
     */
    private StudentSummaryDTO convertToStudentSummaryDTO(Student student) {
        // Calculate average score
        List<TestSubmission> submissions = testSubmissionRepository.findByStudentId(student.getId());
        double avgScore = submissions.stream()
                .filter(s -> s.getScore() != null && s.getStatus() == TestSubmission.SubmissionStatus.GRADED)
                .mapToInt(TestSubmission::getScore)
                .average()
                .orElse(0.0);

        return new StudentSummaryDTO(
                student.getId(),
                student.getFullName(),
                student.getStudentCode(),
                student.getTotalXP(),
                student.getLevel(),
                Math.round(avgScore * 100.0) / 100.0,
                student.getCreatedAt()
        );
    }

    /**
     * Calculate score distribution
     */
    private Map<String, Integer> calculateScoreDistribution(List<Integer> scores) {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        distribution.put("0-20", 0);
        distribution.put("21-40", 0);
        distribution.put("41-60", 0);
        distribution.put("61-80", 0);
        distribution.put("81-100", 0);

        for (Integer score : scores) {
            if (score <= 20) {
                distribution.put("0-20", distribution.get("0-20") + 1);
            } else if (score <= 40) {
                distribution.put("21-40", distribution.get("21-40") + 1);
            } else if (score <= 60) {
                distribution.put("41-60", distribution.get("41-60") + 1);
            } else if (score <= 80) {
                distribution.put("61-80", distribution.get("61-80") + 1);
            } else {
                distribution.put("81-100", distribution.get("81-100") + 1);
            }
        }

        return distribution;
    }

    /**
     * Get start date for period filter
     */
    private LocalDateTime getStartDateForPeriod(String period) {
        if (period == null || period.equalsIgnoreCase("all")) {
            return null;
        }

        LocalDateTime now = LocalDateTime.now();
        switch (period.toLowerCase()) {
            case "week":
                return now.minus(7, ChronoUnit.DAYS);
            case "month":
                return now.minus(30, ChronoUnit.DAYS);
            default:
                return null;
        }
    }
    
    /**
     * Get classrooms by teacher and grade (for publishing test to same grade classes)
     */
    public List<Classroom> getClassroomsByTeacherAndGrade(Long teacherId, String grade) {
        return classroomRepository.findByTeacherIdAndGradeAndIsActive(teacherId, grade, true);
    }
    
    /**
     * Get classroom by ID
     */
    public Classroom getClassroomById(Long classroomId) {
        return classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ClassroomNotFoundException(classroomId));
    }
}
