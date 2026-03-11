package com.smartlearning.service;

import com.smartlearning.dto.DetailedAnswerDTO;
import com.smartlearning.entity.DetailedAnswer;
import com.smartlearning.entity.Question;
import com.smartlearning.entity.Subject;
import com.smartlearning.entity.Topic;
import com.smartlearning.exception.InvalidQuestionDataException;
import com.smartlearning.exception.QuestionNotFoundException;
import com.smartlearning.repository.DetailedAnswerRepository;
import com.smartlearning.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class DetailedAnswerServiceTest {

    @Mock
    private DetailedAnswerRepository detailedAnswerRepository;

    @Mock
    private QuestionRepository questionRepository;
    
    @Mock
    private com.smartlearning.util.QuestionSanitizer questionSanitizer;

    @InjectMocks
    private DetailedAnswerService detailedAnswerService;

    private Question mcqQuestion;
    private Question shortAnswerQuestion;
    private Subject subject;
    private Topic topic;

    @BeforeEach
    void setUp() {
        // Setup subject and topic
        subject = new Subject();
        subject.setId(1L);
        subject.setName("Toán học");

        topic = new Topic();
        topic.setId(1L);
        topic.setName("Đại số");
        topic.setSubject(subject);

        // Setup MCQ question
        mcqQuestion = new Question();
        mcqQuestion.setId(1L);
        mcqQuestion.setContent("2 + 2 = ?");
        mcqQuestion.setType(Question.QuestionType.MULTIPLE_CHOICE);
        mcqQuestion.setDifficulty(Question.Difficulty.EASY);
        mcqQuestion.setSubject(subject);
        
        // Setup sanitizer mock to return input as-is for testing (lenient to avoid unnecessary stubbing errors)
        lenient().when(questionSanitizer.sanitizeQuestionContent(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(questionSanitizer.sanitizeDetailedAnswer(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));
        mcqQuestion.setTopic(topic);

        // Setup Short Answer question
        shortAnswerQuestion = new Question();
        shortAnswerQuestion.setId(2L);
        shortAnswerQuestion.setContent("Giải thích định lý Pythagoras");
        shortAnswerQuestion.setType(Question.QuestionType.SHORT_ANSWER);
        shortAnswerQuestion.setDifficulty(Question.Difficulty.MEDIUM);
        shortAnswerQuestion.setSubject(subject);
        shortAnswerQuestion.setTopic(topic);
    }

    @Test
    void testCreateDetailedAnswerForMCQ_Success() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("4 là đáp án đúng vì 2 + 2 = 4");
        dto.setIncorrectExplanations("{\"3\": \"Sai vì 2 + 2 không bằng 3\", \"5\": \"Sai vì 2 + 2 không bằng 5\"}");
        dto.setExamples("Ví dụ: 2 quả táo + 2 quả táo = 4 quả táo");

        when(questionRepository.findById(1L)).thenReturn(Optional.of(mcqQuestion));
        when(detailedAnswerRepository.existsByQuestionId(1L)).thenReturn(false);
        when(detailedAnswerRepository.save(any(DetailedAnswer.class))).thenAnswer(invocation -> {
            DetailedAnswer saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        // Act
        DetailedAnswerDTO result = detailedAnswerService.createDetailedAnswerForMCQ(1L, dto);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getQuestionId());
        assertEquals("4 là đáp án đúng vì 2 + 2 = 4", result.getCorrectExplanation());
        assertNotNull(result.getIncorrectExplanations());
        assertEquals("Ví dụ: 2 quả táo + 2 quả táo = 4 quả táo", result.getExamples());

        verify(questionRepository, times(1)).findById(1L);
        verify(detailedAnswerRepository, times(1)).existsByQuestionId(1L);
        verify(detailedAnswerRepository, times(1)).save(any(DetailedAnswer.class));
    }

    @Test
    void testCreateDetailedAnswerForMCQ_QuestionNotFound() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("Test explanation");

        when(questionRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(QuestionNotFoundException.class, () -> {
            detailedAnswerService.createDetailedAnswerForMCQ(999L, dto);
        });

        verify(questionRepository, times(1)).findById(999L);
        verify(detailedAnswerRepository, never()).save(any());
    }

    @Test
    void testCreateDetailedAnswerForMCQ_NotMCQType() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("Test explanation");

        when(questionRepository.findById(2L)).thenReturn(Optional.of(shortAnswerQuestion));

        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            detailedAnswerService.createDetailedAnswerForMCQ(2L, dto);
        });

        verify(questionRepository, times(1)).findById(2L);
        verify(detailedAnswerRepository, never()).save(any());
    }

    @Test
    void testCreateDetailedAnswerForMCQ_AlreadyExists() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("Test explanation");

        when(questionRepository.findById(1L)).thenReturn(Optional.of(mcqQuestion));
        when(detailedAnswerRepository.existsByQuestionId(1L)).thenReturn(true);

        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            detailedAnswerService.createDetailedAnswerForMCQ(1L, dto);
        });

        verify(questionRepository, times(1)).findById(1L);
        verify(detailedAnswerRepository, times(1)).existsByQuestionId(1L);
        verify(detailedAnswerRepository, never()).save(any());
    }

    @Test
    void testCreateDetailedAnswerForMCQ_InvalidJSON() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("Test explanation");
        dto.setIncorrectExplanations("invalid json {");

        when(questionRepository.findById(1L)).thenReturn(Optional.of(mcqQuestion));
        when(detailedAnswerRepository.existsByQuestionId(1L)).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            detailedAnswerService.createDetailedAnswerForMCQ(1L, dto);
        });

        verify(questionRepository, times(1)).findById(1L);
        verify(detailedAnswerRepository, never()).save(any());
    }

    @Test
    void testCreateDetailedAnswerForShortAnswer_Success() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("Định lý Pythagoras nói rằng...");
        dto.setKeyPoints("[\"Tam giác vuông\", \"Cạnh huyền\", \"Công thức a² + b² = c²\"]");
        dto.setReasoningSteps("[\"Bước 1: Xác định tam giác vuông\", \"Bước 2: Áp dụng công thức\"]");
        dto.setScoringRubric("{\"keyPoints\": 3, \"reasoning\": 2, \"total\": 5}");

        when(questionRepository.findById(2L)).thenReturn(Optional.of(shortAnswerQuestion));
        when(detailedAnswerRepository.existsByQuestionId(2L)).thenReturn(false);
        when(detailedAnswerRepository.save(any(DetailedAnswer.class))).thenAnswer(invocation -> {
            DetailedAnswer saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        // Act
        DetailedAnswerDTO result = detailedAnswerService.createDetailedAnswerForShortAnswer(2L, dto);

        // Assert
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals(2L, result.getQuestionId());
        assertEquals("Định lý Pythagoras nói rằng...", result.getCorrectExplanation());
        assertNotNull(result.getKeyPoints());
        assertNotNull(result.getReasoningSteps());
        assertNotNull(result.getScoringRubric());

        verify(questionRepository, times(1)).findById(2L);
        verify(detailedAnswerRepository, times(1)).existsByQuestionId(2L);
        verify(detailedAnswerRepository, times(1)).save(any(DetailedAnswer.class));
    }

    @Test
    void testCreateDetailedAnswerForShortAnswer_NotShortAnswerType() {
        // Arrange
        DetailedAnswerDTO dto = new DetailedAnswerDTO();
        dto.setCorrectExplanation("Test explanation");

        when(questionRepository.findById(1L)).thenReturn(Optional.of(mcqQuestion));

        // Act & Assert
        assertThrows(InvalidQuestionDataException.class, () -> {
            detailedAnswerService.createDetailedAnswerForShortAnswer(1L, dto);
        });

        verify(questionRepository, times(1)).findById(1L);
        verify(detailedAnswerRepository, never()).save(any());
    }

    @Test
    void testUpdateDetailedAnswer_Success() {
        // Arrange
        DetailedAnswer existingAnswer = new DetailedAnswer();
        existingAnswer.setId(1L);
        existingAnswer.setQuestion(mcqQuestion);
        existingAnswer.setCorrectExplanation("Old explanation");

        DetailedAnswerDTO updateDto = new DetailedAnswerDTO();
        updateDto.setCorrectExplanation("New explanation");
        updateDto.setExamples("New examples");

        when(detailedAnswerRepository.findByQuestionId(1L)).thenReturn(Optional.of(existingAnswer));
        when(detailedAnswerRepository.save(any(DetailedAnswer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        DetailedAnswerDTO result = detailedAnswerService.updateDetailedAnswer(1L, updateDto);

        // Assert
        assertNotNull(result);
        assertEquals("New explanation", result.getCorrectExplanation());
        assertEquals("New examples", result.getExamples());

        verify(detailedAnswerRepository, times(1)).findByQuestionId(1L);
        verify(detailedAnswerRepository, times(1)).save(any(DetailedAnswer.class));
    }

    @Test
    void testUpdateDetailedAnswer_NotFound() {
        // Arrange
        DetailedAnswerDTO updateDto = new DetailedAnswerDTO();
        updateDto.setCorrectExplanation("New explanation");

        when(detailedAnswerRepository.findByQuestionId(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(QuestionNotFoundException.class, () -> {
            detailedAnswerService.updateDetailedAnswer(999L, updateDto);
        });

        verify(detailedAnswerRepository, times(1)).findByQuestionId(999L);
        verify(detailedAnswerRepository, never()).save(any());
    }

    @Test
    void testGetDetailedAnswer_Success() {
        // Arrange
        DetailedAnswer detailedAnswer = new DetailedAnswer();
        detailedAnswer.setId(1L);
        detailedAnswer.setQuestion(mcqQuestion);
        detailedAnswer.setCorrectExplanation("Test explanation");

        when(detailedAnswerRepository.findByQuestionId(1L)).thenReturn(Optional.of(detailedAnswer));

        // Act
        DetailedAnswerDTO result = detailedAnswerService.getDetailedAnswer(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(1L, result.getQuestionId());
        assertEquals("Test explanation", result.getCorrectExplanation());

        verify(detailedAnswerRepository, times(1)).findByQuestionId(1L);
    }

    @Test
    void testGetDetailedAnswer_NotFound() {
        // Arrange
        when(detailedAnswerRepository.findByQuestionId(999L)).thenReturn(Optional.empty());

        // Act
        DetailedAnswerDTO result = detailedAnswerService.getDetailedAnswer(999L);

        // Assert
        assertNull(result);

        verify(detailedAnswerRepository, times(1)).findByQuestionId(999L);
    }
}
