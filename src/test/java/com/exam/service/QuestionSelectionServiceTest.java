
package com.exam.service;

import com.exam.dao.QuestionDAO;
import com.exam.dao.TopicAnalyticsDAO;
import com.exam.dto.TopicPerformanceResponse;
import com.exam.model.Exam;
import com.exam.model.Question;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class QuestionSelectionServiceTest {

    private QuestionDAO questionDAO;
    private TopicAnalyticsDAO topicAnalyticsDAO;
    private QuestionSelectionService service;

    @BeforeEach
    void setUp() {
        questionDAO = mock(QuestionDAO.class);
        topicAnalyticsDAO = mock(TopicAnalyticsDAO.class);

        service = new QuestionSelectionService(
                questionDAO,
                topicAnalyticsDAO
        );
    }

    private Exam createExam(boolean adaptive) {
        return new Exam(
                1, "Java Test", "Java examination",
                60, 100, null, null, adaptive
        );
    }

    private Question createQuestion(
            int id, String topic, String difficulty) {

        return new Question(
                id, 1, "Question " + id, topic,
                "A", "B", "C", "D",
                'A', 5, difficulty
        );
    }

    private List<Question> createQuestions(int count) {
        List<Question> questions = new ArrayList<>();

        for (int i = 1; i <= count; i++) {
            questions.add(
                    createQuestion(i, "Java Basics", "MEDIUM")
            );
        }

        return questions;
    }

    private TopicPerformanceResponse performance(
            String topic, double accuracy) {

        return new TopicPerformanceResponse(
                topic, 10, 10, 5, 5, 0, accuracy
        );
    }

    @Test
    void standardExamReturnsAllQuestions() throws SQLException {

        List<Question> questions = createQuestions(25);

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(questions);

        List<Integer> result =
                service.selectQuestionIds(5, createExam(false));

        assertEquals(25, result.size());

        verify(questionDAO).getQuestionsByExamId(1);
        verifyNoInteractions(topicAnalyticsDAO);
    }

    @Test
    void adaptiveFirstAttemptSelectsExactlyTwentyQuestions()
            throws SQLException {

        List<Question> questions = createQuestions(25);

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(questions);

        when(topicAnalyticsDAO
                .getStudentTopicPerformanceForExam(5, 1))
                .thenReturn(List.of());

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertEquals(20, result.size());
        assertEquals(20, new HashSet<>(result).size());

        assertTrue(
                result.stream().allMatch(
                        id -> questions.stream().anyMatch(
                                q -> q.getQuestionId() == id
                        )
                )
        );
    }

    @Test
    void adaptiveExamRejectsFewerThanTwentyQuestions()
            throws SQLException {

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(createQuestions(19));

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertTrue(result.isEmpty());

        verifyNoInteractions(topicAnalyticsDAO);
    }

    @Test
    void adaptiveExamReturnsEmptyWhenNoQuestionsExist()
            throws SQLException {

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(List.of());

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertTrue(result.isEmpty());

        verifyNoInteractions(topicAnalyticsDAO);
    }

    @Test
    void weakAndStrongTopicsReceivePreferredDifficulty()
            throws SQLException {

        List<Question> questions = new ArrayList<>();

        // 12 questions from a weak topic.
        for (int i = 1; i <= 12; i++) {
            questions.add(
                    createQuestion(i, "Java Basics", "EASY")
            );
        }

        // 8 questions from a strong topic.
        for (int i = 13; i <= 20; i++) {
            questions.add(
                    createQuestion(i, "OOP Concepts", "HARD")
            );
        }

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(questions);

        when(topicAnalyticsDAO
                .getStudentTopicPerformanceForExam(5, 1))
                .thenReturn(List.of(
                        performance("Java Basics", 30.0),
                        performance("OOP Concepts", 80.0)
                ));

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertEquals(20, result.size());

        Set<Integer> selected = new HashSet<>(result);

        long weakTopicCount = questions.stream()
                .filter(q -> q.getTopic().equals("Java Basics"))
                .filter(q -> selected.contains(q.getQuestionId()))
                .count();

        long strongTopicCount = questions.stream()
                .filter(q -> q.getTopic().equals("OOP Concepts"))
                .filter(q -> selected.contains(q.getQuestionId()))
                .count();

        assertEquals(12, weakTopicCount);
        assertEquals(8, strongTopicCount);

        assertTrue(
                questions.stream()
                        .filter(q -> selected.contains(q.getQuestionId()))
                        .filter(q -> q.getTopic().equals("Java Basics"))
                        .allMatch(q -> q.getDifficulty().equals("EASY"))
        );

        assertTrue(
                questions.stream()
                        .filter(q -> selected.contains(q.getQuestionId()))
                        .filter(q -> q.getTopic().equals("OOP Concepts"))
                        .allMatch(q -> q.getDifficulty().equals("HARD"))
        );
    }

    @Test
    void difficultyFallbackSelectsQuestionsWhenPreferredLevelUnavailable()
            throws SQLException {

        List<Question> questions = new ArrayList<>();

        // Weak topic expects EASY, but only MEDIUM is available.
        for (int i = 1; i <= 12; i++) {
            questions.add(
                    createQuestion(i, "Java Basics", "MEDIUM")
            );
        }

        // Strong topic has the preferred HARD questions.
        for (int i = 13; i <= 20; i++) {
            questions.add(
                    createQuestion(i, "OOP Concepts", "HARD")
            );
        }

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(questions);

        when(topicAnalyticsDAO
                .getStudentTopicPerformanceForExam(5, 1))
                .thenReturn(List.of(
                        performance("Java Basics", 20.0),
                        performance("OOP Concepts", 90.0)
                ));

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertEquals(20, result.size());
        assertEquals(20, new HashSet<>(result).size());
    }

    @Test
    void adaptiveSelectionDoesNotReturnDuplicateQuestionIds()
            throws SQLException {

        List<Question> questions = createQuestions(30);

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(questions);

        when(topicAnalyticsDAO
                .getStudentTopicPerformanceForExam(5, 1))
                .thenReturn(List.of(
                        performance("Java Basics", 35.0)
                ));

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertEquals(20, result.size());

        assertEquals(
                result.size(),
                new HashSet<>(result).size()
        );
    }

    @Test
    void topicMatchingIgnoresCaseAndExtraSpaces()
            throws SQLException {

        List<Question> questions = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            questions.add(
                    createQuestion(i, " Java Basics ", "EASY")
            );
        }

        for (int i = 13; i <= 20; i++) {
            questions.add(
                    createQuestion(i, "OOP Concepts", "HARD")
            );
        }

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(questions);

        when(topicAnalyticsDAO
                .getStudentTopicPerformanceForExam(5, 1))
                .thenReturn(List.of(
                        performance("java basics", 25.0),
                        performance("OOP Concepts", 85.0)
                ));

        List<Integer> result =
                service.selectQuestionIds(5, createExam(true));

        assertEquals(20, result.size());
        assertEquals(20, new HashSet<>(result).size());
    }

    @Test
    void adaptiveSelectionPropagatesDatabaseErrors() throws SQLException {

        when(questionDAO.getQuestionsByExamId(1))
                .thenReturn(createQuestions(20));

        when(topicAnalyticsDAO
                .getStudentTopicPerformanceForExam(5, 1))
                .thenThrow(new SQLException("Database unavailable"));

        assertThrows(
                SQLException.class,
                () -> service.selectQuestionIds(5, createExam(true))
        );
    }
}
