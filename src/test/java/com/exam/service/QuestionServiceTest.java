
package com.exam.service;

import com.exam.dao.QuestionDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Question;
import com.exam.model.Exam;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuestionServiceTest {

    private QuestionDAO questionDAO;
    private ExamDAO examDAO;
    private QuestionService questionService;

    @BeforeEach
    void setUp() {
        questionDAO = mock(QuestionDAO.class);
        examDAO = mock(ExamDAO.class);
        questionService = new QuestionService(questionDAO, examDAO);
    }

    @Test
    void shouldAddValidQuestion() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "Java Basics",
                "Programming language", "Database",
                "Operating system", "Browser", 'b', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Java basics", 30, 20));

        when(questionDAO.addQuestion(question)).thenReturn(true);

        boolean result = questionService.addQuestion(question);

        assertTrue(result);
        assertEquals('B', question.getCorrectOption());
        verify(questionDAO).addQuestion(question);
    }

    @Test
    void shouldRejectInvalidExamId() throws Exception {
        Question question = new Question(
                0, 0, "What is Java?",
                "Java Basics",
                "A", "B", "C", "D", 'A', 2
        );

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verifyNoInteractions(examDAO, questionDAO);
    }

    @Test
    void shouldRejectNonExistingExam() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "Java Basics",
                "A", "B", "C", "D", 'A', 2
        );

        when(examDAO.getExamById(1)).thenReturn(null);

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldRejectEmptyQuestionText() throws Exception {
        Question question = new Question(
                0, 1, "   ",
                "Java Basics",
                "A", "B", "C", "D", 'A', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldRejectMissingTopic() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "   ",
                "A", "B", "C", "D", 'A', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldRejectTopicLongerThan100Characters() throws Exception {
        String longTopic = "A".repeat(101);

        Question question = new Question(
                0, 1, "What is Java?",
                longTopic,
                "A", "B", "C", "D", 'A', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldTrimTopicBeforeSaving() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "  Java Basics  ",
                "A", "B", "C", "D", 'A', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        when(questionDAO.addQuestion(question)).thenReturn(true);

        boolean result = questionService.addQuestion(question);

        assertTrue(result);
        assertEquals("Java Basics", question.getTopic());
        verify(questionDAO).addQuestion(question);
    }

    @Test
    void shouldRejectInvalidCorrectOption() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "Java Basics",
                "A", "B", "C", "D", 'E', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldRejectZeroMarks() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "Java Basics",
                "A", "B", "C", "D", 'A', 0
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldRejectMissingOption() throws Exception {
        Question question = new Question(
                0, 1, "What is Java?",
                "Java Basics",
                "A", "B", "", "D", 'A', 2
        );

        when(examDAO.getExamById(1))
                .thenReturn(new Exam(1, "Java Test", "Basics", 30, 20));

        boolean result = questionService.addQuestion(question);

        assertFalse(result);
        verify(questionDAO, never()).addQuestion(any());
    }

    @Test
    void shouldReturnEmptyListForInvalidExamId() throws Exception {
        List<Question> questions =
                questionService.getQuestionsByExamId(0);

        assertTrue(questions.isEmpty());
        verifyNoInteractions(questionDAO);
    }

    @Test
    void shouldReturnQuestionsForValidExamId() throws Exception {
        List<Question> expectedQuestions = List.of(
                new Question(
                        1, 1, "What is Java?",
                        "Java Basics",
                        "Language", "Database", "OS", "Browser", 'A', 2
                )
        );

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(expectedQuestions);

        List<Question> actualQuestions =
                questionService.getQuestionsByExamId(1);

        assertEquals(1, actualQuestions.size());
        assertEquals("What is Java?",
                actualQuestions.get(0).getQuestionText());
        assertEquals("Java Basics",
                actualQuestions.get(0).getTopic());

        verify(questionDAO).getQuestionsByExamId(1);
    }
}
