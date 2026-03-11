package com.smartlearning.service;

import com.smartlearning.dto.ProgressChartDTO;
import com.smartlearning.dto.StudentProfileDTO;
import com.smartlearning.dto.TestResultDTO;
import com.smartlearning.entity.Student;
import com.smartlearning.entity.TestSubmission;
import com.smartlearning.repository.StudentRepository;
import com.smartlearning.repository.TestSubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentProfileService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private TestSubmissionRepository testSubmissionRepository;

    // ==================== PROFILE DATA AGGREGATION ====================

    /**
     * Get complete student profile with all metrics
     * Requirements: 4.1, 4.2, 4.3, 4.5
     */
    public StudentProfileDTO getStudentProfile(Long studentId, Long classroomId) {
        // Fetch student with test submissions
        Student student = studentRepository.findByIdWithTestSubmissions(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Verify student is in the classroom
        if (student.getClassroom() == null || !student.getClassroom().getId().equals(classroomId)) {
            throw new RuntimeException("Student is not in this classroom");
        }

        // Get all test submissions
        List<TestSubmission> allSubmissions = testSubmissionRepository.findByStudentId(studentId);
        
        // Filter graded submissions
        List<TestSubmission> gradedSubmissions = allSubmissions.stream()
                .filter(s -> s.getStatus() == TestSubmission.SubmissionStatus.GRADED && s.getScore() != null)
                .sorted(Comparator.comparing(TestSubmission::getSubmittedAt).reversed())
                .collect(Collectors.toList());

        // Get recent test results (last 10)
        List<TestResultDTO> recentTests = getRecentTestResults(gradedSubmissions);

        // Calculate average score
        Double avgScore = calculateAverageScore(gradedSubmissions);

        // Analyze weak topics
        List<String> weakTopics = analyzeWeakTopics(studentId);

        // Get progress chart (default to "all" period)
        ProgressChartDTO progressChart = getProgressChart(studentId, "all");

        // Build and return profile DTO
        return new StudentProfileDTO(
                student.getId(),
                student.getFullName(),
                student.getStudentCode(),
                student.getTotalXP(),
                student.getLevel(),
                student.getStreak(),
                avgScore,
                recentTests,
                weakTopics,
                progressChart
        );
    }

    /**
     * Get recent test results with scores
     */
    private List<TestResultDTO> getRecentTestResults(List<TestSubmission> gradedSubmissions) {
        return gradedSubmissions.stream()
                .limit(10)
                .map(submission -> new TestResultDTO(
                        submission.getTest().getId(),
                        submission.getTest().getTitle(),
                        submission.getScore().doubleValue(),
                        submission.getSubmittedAt(),
                        submission.getTest().getSubject().getName()
                ))
                .collect(Collectors.toList());
    }

    /**
     * Calculate average score across all tests
     */
    private Double calculateAverageScore(List<TestSubmission> gradedSubmissions) {
        if (gradedSubmissions.isEmpty()) {
            return 0.0;
        }

        double average = gradedSubmissions.stream()
                .mapToInt(TestSubmission::getScore)
                .average()
                .orElse(0.0);

        return Math.round(average * 100.0) / 100.0;
    }

    // ==================== WEAK TOPICS ANALYSIS ====================

    /**
     * Analyze weak topics based on test results
     * Identify topics with score < 60%
     * Sort by frequency and severity
     * Requirements: 4.4
     */
    public List<String> analyzeWeakTopics(Long studentId) {
        // Get all graded submissions
        List<TestSubmission> submissions = testSubmissionRepository.findByStudentId(studentId);
        
        List<TestSubmission> gradedSubmissions = submissions.stream()
                .filter(s -> s.getStatus() == TestSubmission.SubmissionStatus.GRADED && s.getScore() != null)
                .collect(Collectors.toList());

        if (gradedSubmissions.isEmpty()) {
            return new ArrayList<>();
        }

        // Map to track topic performance: topic name -> list of scores
        Map<String, List<Integer>> topicScores = new HashMap<>();

        for (TestSubmission submission : gradedSubmissions) {
            String topicName = submission.getTest().getSubject().getName();
            topicScores.computeIfAbsent(topicName, k -> new ArrayList<>()).add(submission.getScore());
        }

        // Analyze weak topics (average score < 60)
        List<WeakTopicAnalysis> weakTopicsList = new ArrayList<>();

        for (Map.Entry<String, List<Integer>> entry : topicScores.entrySet()) {
            String topicName = entry.getKey();
            List<Integer> scores = entry.getValue();

            double avgScore = scores.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);

            // Consider weak if average score < 60
            if (avgScore < 60.0) {
                int frequency = scores.size();
                double severity = 60.0 - avgScore; // Higher severity = lower score

                weakTopicsList.add(new WeakTopicAnalysis(topicName, avgScore, frequency, severity));
            }
        }

        // Sort by severity (descending) then frequency (descending)
        weakTopicsList.sort(Comparator
                .comparing(WeakTopicAnalysis::getSeverity).reversed()
                .thenComparing(WeakTopicAnalysis::getFrequency).reversed());

        // Return topic names
        return weakTopicsList.stream()
                .map(WeakTopicAnalysis::getTopicName)
                .collect(Collectors.toList());
    }

    // Helper class for weak topic analysis
    private static class WeakTopicAnalysis {
        private final String topicName;
        private final int frequency;
        private final double severity;

        public WeakTopicAnalysis(String topicName, double avgScore, int frequency, double severity) {
            this.topicName = topicName;
            this.frequency = frequency;
            this.severity = severity;
        }

        public String getTopicName() {
            return topicName;
        }

        public int getFrequency() {
            return frequency;
        }

        public double getSeverity() {
            return severity;
        }
    }

    // ==================== PROGRESS TRACKING ====================

    /**
     * Get progress chart for time-based data
     * Support week/month/all time periods
     * Return data points for chart visualization
     * Requirements: 4.2
     */
    public ProgressChartDTO getProgressChart(Long studentId, String period) {
        // Get all graded submissions
        List<TestSubmission> submissions = testSubmissionRepository.findByStudentId(studentId);
        
        List<TestSubmission> gradedSubmissions = submissions.stream()
                .filter(s -> s.getStatus() == TestSubmission.SubmissionStatus.GRADED 
                        && s.getScore() != null 
                        && s.getSubmittedAt() != null)
                .sorted(Comparator.comparing(TestSubmission::getSubmittedAt))
                .collect(Collectors.toList());

        // Filter by period
        LocalDateTime startDate = getStartDateForPeriod(period);
        if (startDate != null) {
            gradedSubmissions = gradedSubmissions.stream()
                    .filter(s -> s.getSubmittedAt().isAfter(startDate))
                    .collect(Collectors.toList());
        }

        if (gradedSubmissions.isEmpty()) {
            return new ProgressChartDTO(new ArrayList<>(), new ArrayList<>(), period);
        }

        // Group submissions by date and calculate average score per day
        Map<String, List<Integer>> scoresByDate = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

        for (TestSubmission submission : gradedSubmissions) {
            String dateLabel = submission.getSubmittedAt().format(formatter);
            scoresByDate.computeIfAbsent(dateLabel, k -> new ArrayList<>()).add(submission.getScore());
        }

        // Calculate average scores for each date
        List<String> labels = new ArrayList<>();
        List<Double> scores = new ArrayList<>();

        for (Map.Entry<String, List<Integer>> entry : scoresByDate.entrySet()) {
            labels.add(entry.getKey());
            double avgScore = entry.getValue().stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);
            scores.add(Math.round(avgScore * 100.0) / 100.0);
        }

        return new ProgressChartDTO(labels, scores, period);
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
}
