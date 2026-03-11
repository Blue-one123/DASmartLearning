package com.smartlearning.config;

import com.smartlearning.entity.*;
import com.smartlearning.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.util.HtmlUtils;

import java.time.LocalDate;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            TeacherRepository teacherRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            TopicRepository topicRepository,
            PasswordEncoder passwordEncoder) {
        
        return args -> {
            try {
                // Check if data already exists
                long userCount = userRepository.count();
                long teacherCount = teacherRepository.count();
                
                if (userCount > 0) {
                    // Check if existing data is valid (has full_name and teachers exist)
                    boolean hasInvalidData = userRepository.findAll().stream()
                            .anyMatch(u -> u.getFullName() == null || u.getFullName().isEmpty());
                    
                    // Also check if teachers table has data
                    boolean missingTeachers = teacherCount == 0 && userCount > 0;
                    
                    if (hasInvalidData || missingTeachers) {
                        System.out.println("Found invalid data or missing teachers. Cleaning up...");
                        // Delete all data to start fresh
                        studentRepository.deleteAll();
                        teacherRepository.deleteAll();
                        userRepository.deleteAll();
                        subjectRepository.deleteAll();
                        System.out.println("Cleanup complete. Reloading data...");
                    } else {
                        System.out.println("Database already contains valid data. Skipping initialization.");
                        return;
                    }
                }

                System.out.println("Loading initial data...");

            // Create Admin User
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("111111"));
            admin.setFullName("Quản Trị Viên");
            admin.setEmail("admin@smartlearning.vn");
            admin.setPhone("0901234567");
            admin.setRole(User.Role.SUPER_ADMIN);
            admin.setIsActive(true);
            userRepository.save(admin);

            // Create Teacher 1 - Teacher extends User, so create Teacher directly
            Teacher teacher1 = new Teacher();
            teacher1.setUsername("teacher1");
            teacher1.setPassword(passwordEncoder.encode("111111"));
            teacher1.setFullName("Nguyễn Thị Lan");
            teacher1.setEmail("lan.nguyen@smartlearning.vn");
            teacher1.setPhone("0912345678");
            teacher1.setRole(User.Role.TEACHER);
            teacher1.setIsActive(true);
            teacher1.setSpecialization("Toán học");
            teacher1.setTeacherCode("GV001");
            teacherRepository.save(teacher1);

            // Create Teacher 2
            Teacher teacher2 = new Teacher();
            teacher2.setUsername("teacher2");
            teacher2.setPassword(passwordEncoder.encode("111111"));
            teacher2.setFullName("Trần Văn Minh");
            teacher2.setEmail("minh.tran@smartlearning.vn");
            teacher2.setPhone("0923456789");
            teacher2.setRole(User.Role.TEACHER);
            teacher2.setIsActive(true);
            teacher2.setSpecialization("Tiếng Việt");
            teacher2.setTeacherCode("GV002");
            teacherRepository.save(teacher2);

            // Create Student 1 - Student extends User, so create Student directly
            Student student1 = new Student();
            student1.setUsername("student1");
            student1.setPassword(passwordEncoder.encode("111111"));
            student1.setFullName("Lê Minh Anh");
            student1.setEmail("minhanh@email.com");
            student1.setRole(User.Role.STUDENT);
            student1.setIsActive(true);
            student1.setStudentCode("HS001");
            student1.setDateOfBirth(LocalDate.of(2015, 5, 10));
            student1.setGender("Nữ");
            student1.setLevel(3);
            student1.setStreak(7);
            studentRepository.save(student1);

            // Create Student 2
            Student student2 = new Student();
            student2.setUsername("student2");
            student2.setPassword(passwordEncoder.encode("111111"));
            student2.setFullName("Phạm Thị Hương");
            student2.setEmail("huong@email.com");
            student2.setRole(User.Role.STUDENT);
            student2.setIsActive(true);
            student2.setStudentCode("HS002");
            student2.setDateOfBirth(LocalDate.of(2015, 8, 20));
            student2.setGender("Nữ");
            student2.setLevel(4);
            student2.setStreak(10);
            studentRepository.save(student2);

            // Create Subjects
            Subject math = new Subject();
            math.setName("Toán học");
            math.setCode("MATH");
            math.setDescription("Môn Toán học");
            subjectRepository.save(math);

            Subject vietnamese = new Subject();
            vietnamese.setName("Tiếng Việt");
            vietnamese.setCode("VIET");
            vietnamese.setDescription("Môn Tiếng Việt");
            subjectRepository.save(vietnamese);

                System.out.println("Initial data loaded successfully!");
                System.out.println("Login credentials:");
                System.out.println("  Admin: admin / 111111");
                System.out.println("  Teacher: teacher1 / 111111");
                System.out.println("  Student: student1 / 111111");
                
            } catch (Exception e) {
                System.err.println("Error loading initial data: " + e.getMessage());
                e.printStackTrace();
                // Don't throw exception to allow application to start
                // User can manually load data later
            }
        };
    }
    
    /**
     * Fix HTML entities in existing question data
     * This runs after initDatabase to fix any encoded content
     */
    @Bean
    @Order(2)
    CommandLineRunner fixHtmlEntities(QuestionRepository questionRepository) {
        return args -> {
            try {
                System.out.println(">>> [FIX HTML] Starting HTML entities fix...");
                
                var questions = questionRepository.findAll();
                System.out.println(">>> [FIX HTML] Found " + questions.size() + " questions to check");
                int fixedCount = 0;
                
                for (Question q : questions) {
                    boolean modified = false;
                    
                    // Fix content - check for HTML entities
                    if (q.getContent() != null && (q.getContent().contains("&#") || q.getContent().contains("&amp;"))) {
                        String decoded = HtmlUtils.htmlUnescape(q.getContent());
                        if (!decoded.equals(q.getContent())) {
                            q.setContent(decoded);
                            modified = true;
                        }
                    }
                    
                    // Fix correct answer
                    if (q.getCorrectAnswer() != null && (q.getCorrectAnswer().contains("&#") || q.getCorrectAnswer().contains("&amp;"))) {
                        String decoded = HtmlUtils.htmlUnescape(q.getCorrectAnswer());
                        if (!decoded.equals(q.getCorrectAnswer())) {
                            q.setCorrectAnswer(decoded);
                            modified = true;
                        }
                    }
                    
                    if (modified) {
                        questionRepository.save(q);
                        fixedCount++;
                    }
                }
                
                System.out.println(">>> [FIX HTML] Fixed " + fixedCount + " questions");
                
            } catch (Exception e) {
                System.err.println(">>> [FIX HTML] Error: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}
