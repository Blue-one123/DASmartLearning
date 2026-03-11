package com.smartlearning.service;

import com.smartlearning.dto.*;
import com.smartlearning.entity.*;
import com.smartlearning.exception.InvalidQuestionDataException;
import com.smartlearning.exception.QuestionInUseException;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {
    
    @Mock
    private QuestionRepository questionRepository;
    
    @Mock
    private SubjectRepository subjectRepository;
    
    @Mock
    private TopicRepository topicRepository;
    
    @Mock
    private TeacherRepository teacherRepository;
    
    @Mock
    private DetailedAnswerRepository detailedAnswerRepository;
    
    @Mock
    private com.smartlearning.util.QuestionSanitizer questionSanitizer;
    
    @InjectMocks
    private QuestionService questionService;
    
    private Teacher teacher;
    private Subject subject;
    private Topic topic;
    
    @BeforeEach
    void setUp() {
        // Setup teacher
        teacher = new Teacher();
        teacher.setId(1L);
        teacher.setFullName("Nguyễn Văn A");
        
        // Setup subject
        subject = new Subject();
        subject.setId(1L);
        subject.setName("Toán học");
        
        // Setup topic
        topic = new Topic();
        topic.setId(1L);
        topic.setName("Đại số");
        topic.setSubject(subject);
        
        // Setup sanitizer mock to return input as-is for testing (lenient to avoid unnecessary stubbing errors)
        lenient().when(questionSanitizer.sanitizeQuestionContent(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(questionSanitizer.sanitizeOptionContent(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(questionSanitizer.sanitizeExplanation(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(questionSanitizer.sanitizeDetailedAnswer(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }
    
    @Test
    void testCreateMCQQuestion_Success() {
        // Arrange
        CreateQuestionRequest request = new CreateQuestionRequest();
        request.setContent("2 + 2 = ?");
        request.setType(Question.QuestionType.MULTIPLE_CHOICE);
        request.setSubjectId(1L);
        request.setTopicId(1L);
        request.setDifficulty(Question.Difficulty.EASY);
        request.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        request.setGrade("1");
        request.setPoints(1);
        request.setIsMultiSelect(false);
        
        List<QuestionOptionRequest> options = new ArrayList<>();
        options.add(new QuestionOptionRequest("3", false, null, 1, null));
        options.add(new QuestionOptionRequest("4", true, null, 2, null));
        options.add(new QuestionOptionRequest("5", false, null, 3, null));
        options.add(new QuestionOptionRequest("6", false, null, 4, null));
        request.setOptions(options);
        
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(topic));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        
        Question savedQuestion = new Question();
        savedQuestion.setId(1L);
        savedQuestion.setContent(request.getContent());
        savedQuestion.setType(request.getType());
        savedQuestion.setSubject(subject);
        savedQuestion.setTopic(topic);
        savedQuestion.setDifficulty(request.getDifficulty());
        savedQuestion.setCognitiveLevel(request.getCognitiveLevel());
        savedQuestion.setGrade(request.getGrade());
        savedQuestion.setPoints(request.getPoints());
        savedQuestion.setIsMultiSelect(request.getIsMultiSelect());
        savedQuestion.setIsUsedInTest(false);
        savedQuestion.setCreatedBy(teacher);
        savedQuestion.setCreatedAt(LocalDateTime.now());
        savedQuestion.setLastModified(LocalDateTime.now());
        savedQuestion.setOptions(new HashSet<>());
        
        when(questionRepository.save(any(Question.class))).thenReturn(savedQuestion);
        
        // Act
        QuestionResponseDTO result = questionService.createMCQQuestion(request, 1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("2 + 2 = ?", result.getContent());
        assertEquals(Question.QuestionType.MULTIPLE_CHOICE, result.getType());
        assertEquals(Question.Difficulty.EASY, result.getDifficulty());
        verify(questionRepository, times(1)).save(any(Question.class));
    }
    
    @Test
    void testCreateMCQQuestion_NoCorrectAnswer_ThrowsException() {
        // Arrange
        CreateQuestionRequest request = new CreateQuestionRequest();
        request.setContent("2 + 2 = ?");
        request.setType(Question.QuestionType.MULTIPLE_CHOICE);
        request.setSubjectId(1L);
        request.setDifficulty(Question.Difficulty.EASY);
        request.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        request.setGrade("1");
        request.setPoints(1);
        
        List<QuestionOptionRequest> options = new ArrayList<>();
        options.add(new QuestionOptionRequest("3", false, null, 1, null));
        options.add(new QuestionOptionRequest("4", false, null, 2, null));
        options.add(new QuestionOptionRequest("5", false, null, 3, null));
        options.add(new QuestionOptionRequest("6", false, null, 4, null));
        request.setOptions(options);
        
        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            questionService.createMCQQuestion(request, 1L);
        });
    }
    
    @Test
    void testCreateShortAnswerQuestion_Success() {
        // Arrange
        CreateQuestionRequest request = new CreateQuestionRequest();
        request.setContent("Giải thích định lý Pythagore");
        request.setType(Question.QuestionType.SHORT_ANSWER);
        request.setSubjectId(1L);
        request.setTopicId(1L);
        request.setDifficulty(Question.Difficulty.MEDIUM);
        request.setCognitiveLevel(Question.CognitiveLevel.UNDERSTAND);
        request.setGrade("5");
        request.setPoints(5);
        request.setCorrectAnswer("Trong tam giác vuông, bình phương cạnh huyền bằng tổng bình phương hai cạnh góc vuông");
        
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(topic));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        
        Question savedQuestion = new Question();
        savedQuestion.setId(1L);
        savedQuestion.setContent(request.getContent());
        savedQuestion.setType(request.getType());
        savedQuestion.setSubject(subject);
        savedQuestion.setTopic(topic);
        savedQuestion.setDifficulty(request.getDifficulty());
        savedQuestion.setCognitiveLevel(request.getCognitiveLevel());
        savedQuestion.setGrade(request.getGrade());
        savedQuestion.setPoints(request.getPoints());
        savedQuestion.setCorrectAnswer(request.getCorrectAnswer());
        savedQuestion.setIsUsedInTest(false);
        savedQuestion.setCreatedBy(teacher);
        savedQuestion.setCreatedAt(LocalDateTime.now());
        savedQuestion.setLastModified(LocalDateTime.now());
        
        when(questionRepository.save(any(Question.class))).thenReturn(savedQuestion);
        
        // Act
        QuestionResponseDTO result = questionService.createShortAnswerQuestion(request, 1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("Giải thích định lý Pythagore", result.getContent());
        assertEquals(Question.QuestionType.SHORT_ANSWER, result.getType());
        verify(questionRepository, times(1)).save(any(Question.class));
    }
    
    @Test
    void testCreateShortAnswerQuestion_NoCorrectAnswer_ThrowsException() {
        // Arrange
        CreateQuestionRequest request = new CreateQuestionRequest();
        request.setContent("Giải thích định lý Pythagore");
        request.setType(Question.QuestionType.SHORT_ANSWER);
        request.setSubjectId(1L);
        request.setDifficulty(Question.Difficulty.MEDIUM);
        request.setCognitiveLevel(Question.CognitiveLevel.UNDERSTAND);
        request.setGrade("5");
        request.setPoints(5);
        request.setCorrectAnswer(""); // Empty answer
        
        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            questionService.createShortAnswerQuestion(request, 1L);
        });
    }
    
    @Test
    void testUpdateQuestion_UsedInTest_ThrowsException() {
        // Arrange
        Question existingQuestion = new Question();
        existingQuestion.setId(1L);
        existingQuestion.setIsUsedInTest(true);
        existingQuestion.setCreatedBy(teacher);
        
        UpdateQuestionRequest request = new UpdateQuestionRequest();
        request.setContent("Updated content");
        request.setType(Question.QuestionType.MULTIPLE_CHOICE);
        request.setSubjectId(1L);
        request.setDifficulty(Question.Difficulty.EASY);
        request.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        request.setGrade("1");
        request.setPoints(1);
        
        when(questionRepository.findById(1L)).thenReturn(Optional.of(existingQuestion));
        
        // Act & Assert
        assertThrows(QuestionInUseException.class, () -> {
            questionService.updateQuestion(1L, request, 1L);
        });
    }
    
    @Test
    void testDeleteQuestion_UsedInTest_ThrowsException() {
        // Arrange
        Question existingQuestion = new Question();
        existingQuestion.setId(1L);
        existingQuestion.setIsUsedInTest(true);
        existingQuestion.setCreatedBy(teacher);
        
        when(questionRepository.findById(1L)).thenReturn(Optional.of(existingQuestion));
        
        // Act & Assert
        assertThrows(QuestionInUseException.class, () -> {
            questionService.deleteQuestion(1L, 1L);
        });
    }
    
    @Test
    void testDeleteQuestion_NotUsedInTest_Success() {
        // Arrange
        Question existingQuestion = new Question();
        existingQuestion.setId(1L);
        existingQuestion.setIsUsedInTest(false);
        existingQuestion.setCreatedBy(teacher);
        
        when(questionRepository.findById(1L)).thenReturn(Optional.of(existingQuestion));
        doNothing().when(questionRepository).delete(any(Question.class));
        
        // Act
        questionService.deleteQuestion(1L, 1L);
        
        // Assert
        verify(questionRepository, times(1)).delete(existingQuestion);
    }
    
    @Test
    void testDuplicateQuestion_Success() {
        // Arrange
        Question originalQuestion = new Question();
        originalQuestion.setId(1L);
        originalQuestion.setContent("Original question");
        originalQuestion.setType(Question.QuestionType.MULTIPLE_CHOICE);
        originalQuestion.setSubject(subject);
        originalQuestion.setTopic(topic);
        originalQuestion.setDifficulty(Question.Difficulty.EASY);
        originalQuestion.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        originalQuestion.setGrade("1");
        originalQuestion.setPoints(1);
        originalQuestion.setIsMultiSelect(false);
        originalQuestion.setIsUsedInTest(false);
        originalQuestion.setCreatedBy(teacher);
        originalQuestion.setOptions(new HashSet<>());
        
        Question duplicatedQuestion = new Question();
        duplicatedQuestion.setId(2L);
        duplicatedQuestion.setContent("Original question (Bản sao)");
        duplicatedQuestion.setType(originalQuestion.getType());
        duplicatedQuestion.setSubject(originalQuestion.getSubject());
        duplicatedQuestion.setTopic(originalQuestion.getTopic());
        duplicatedQuestion.setDifficulty(originalQuestion.getDifficulty());
        duplicatedQuestion.setCognitiveLevel(originalQuestion.getCognitiveLevel());
        duplicatedQuestion.setGrade(originalQuestion.getGrade());
        duplicatedQuestion.setPoints(originalQuestion.getPoints());
        duplicatedQuestion.setIsMultiSelect(originalQuestion.getIsMultiSelect());
        duplicatedQuestion.setIsUsedInTest(false);
        duplicatedQuestion.setCreatedBy(originalQuestion.getCreatedBy());
        duplicatedQuestion.setCreatedAt(LocalDateTime.now());
        duplicatedQuestion.setLastModified(LocalDateTime.now());
        duplicatedQuestion.setOptions(new HashSet<>());
        
        when(questionRepository.findById(1L)).thenReturn(Optional.of(originalQuestion));
        when(questionRepository.save(any(Question.class))).thenReturn(duplicatedQuestion);
        
        // Act
        QuestionResponseDTO result = questionService.duplicateQuestion(1L, 1L);
        
        // Assert
        assertNotNull(result);
        assertTrue(result.getContent().contains("(Bản sao)"));
        verify(questionRepository, times(1)).save(any(Question.class));
    }
    
    @Test
    void testGetQuestionById_Success() {
        // Arrange
        Question question = new Question();
        question.setId(1L);
        question.setContent("Test question");
        question.setType(Question.QuestionType.MULTIPLE_CHOICE);
        question.setSubject(subject);
        question.setTopic(topic);
        question.setDifficulty(Question.Difficulty.EASY);
        question.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        question.setGrade("1");
        question.setPoints(1);
        question.setIsMultiSelect(false);
        question.setIsUsedInTest(false);
        question.setCreatedBy(teacher);
        question.setCreatedAt(LocalDateTime.now());
        question.setLastModified(LocalDateTime.now());
        question.setOptions(new HashSet<>());
        
        when(questionRepository.findById(1L)).thenReturn(Optional.of(question));
        
        // Act
        QuestionResponseDTO result = questionService.getQuestionById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test question", result.getContent());
        verify(questionRepository, times(1)).findById(1L);
    }
    
    @Test
    void testGetQuestionById_NotFound_ThrowsException() {
        // Arrange
        when(questionRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(QuestionNotFoundException.class, () -> {
            questionService.getQuestionById(999L);
        });
    }
    
    @Test
    void testCreateMCQQuestion_TopicNotBelongToSubject_ThrowsException() {
        // Arrange
        Subject differentSubject = new Subject();
        differentSubject.setId(2L);
        differentSubject.setName("Tiếng Việt");
        
        Topic topicWithDifferentSubject = new Topic();
        topicWithDifferentSubject.setId(1L);
        topicWithDifferentSubject.setName("Ngữ pháp");
        topicWithDifferentSubject.setSubject(differentSubject);
        
        CreateQuestionRequest request = new CreateQuestionRequest();
        request.setContent("2 + 2 = ?");
        request.setType(Question.QuestionType.MULTIPLE_CHOICE);
        request.setSubjectId(1L); // Math subject
        request.setTopicId(1L); // Topic belongs to Vietnamese subject
        request.setDifficulty(Question.Difficulty.EASY);
        request.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        request.setGrade("1");
        request.setPoints(1);
        request.setIsMultiSelect(false);
        
        List<QuestionOptionRequest> options = new ArrayList<>();
        options.add(new QuestionOptionRequest("3", false, null, 1, null));
        options.add(new QuestionOptionRequest("4", true, null, 2, null));
        options.add(new QuestionOptionRequest("5", false, null, 3, null));
        options.add(new QuestionOptionRequest("6", false, null, 4, null));
        request.setOptions(options);
        
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(topicWithDifferentSubject));
        
        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            questionService.createMCQQuestion(request, 1L);
        });
    }
    
    @Test
    void testUpdateQuestion_TopicNotBelongToSubject_ThrowsException() {
        // Arrange
        Subject differentSubject = new Subject();
        differentSubject.setId(2L);
        differentSubject.setName("Tiếng Việt");
        
        Topic topicWithDifferentSubject = new Topic();
        topicWithDifferentSubject.setId(1L);
        topicWithDifferentSubject.setName("Ngữ pháp");
        topicWithDifferentSubject.setSubject(differentSubject);
        
        Question existingQuestion = new Question();
        existingQuestion.setId(1L);
        existingQuestion.setIsUsedInTest(false);
        existingQuestion.setCreatedBy(teacher);
        existingQuestion.setType(Question.QuestionType.MULTIPLE_CHOICE);
        existingQuestion.setOptions(new HashSet<>());
        
        UpdateQuestionRequest request = new UpdateQuestionRequest();
        request.setContent("Updated content");
        request.setType(Question.QuestionType.MULTIPLE_CHOICE);
        request.setSubjectId(1L); // Math subject
        request.setTopicId(1L); // Topic belongs to Vietnamese subject
        request.setDifficulty(Question.Difficulty.EASY);
        request.setCognitiveLevel(Question.CognitiveLevel.REMEMBER);
        request.setGrade("1");
        request.setPoints(1);
        request.setIsMultiSelect(false);
        
        List<QuestionOptionRequest> options = new ArrayList<>();
        options.add(new QuestionOptionRequest("3", false, null, 1, null));
        options.add(new QuestionOptionRequest("4", true, null, 2, null));
        options.add(new QuestionOptionRequest("5", false, null, 3, null));
        options.add(new QuestionOptionRequest("6", false, null, 4, null));
        request.setOptions(options);
        
        when(questionRepository.findById(1L)).thenReturn(Optional.of(existingQuestion));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(topicRepository.findById(1L)).thenReturn(Optional.of(topicWithDifferentSubject));
        
        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            questionService.updateQuestion(1L, request, 1L);
        });
    }
}
