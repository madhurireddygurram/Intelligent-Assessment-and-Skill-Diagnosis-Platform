
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.db.ConnectionProvider;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ExamResultServiceTest {

    private ExamAttemptDAO attemptDAO;
    private ExamDAO examDAO;
    private ConnectionProvider connectionProvider;
    private ExamResultService service;

    private Connection connection;
    private PreparedStatement lockStatement;
    private PreparedStatement scoreStatement;
    private PreparedStatement updateAttemptStatement;
    private PreparedStatement updateAnswersStatement;

    private ResultSet lockResultSet;
    private ResultSet scoreResultSet;

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    @BeforeEach
    void setUp() throws SQLException {

        attemptDAO = mock(ExamAttemptDAO.class);
        examDAO = mock(ExamDAO.class);
        connectionProvider = mock(ConnectionProvider.class);

        connection = mock(Connection.class);

        lockStatement = mock(PreparedStatement.class);
        scoreStatement = mock(PreparedStatement.class);
        updateAttemptStatement = mock(PreparedStatement.class);
        updateAnswersStatement = mock(PreparedStatement.class);

        lockResultSet = mock(ResultSet.class);
        scoreResultSet = mock(ResultSet.class);

        service = new ExamResultService(
                attemptDAO,
                examDAO,
                connectionProvider
        );

        when(connectionProvider.getConnection())
                .thenReturn(connection);

        when(connection.prepareStatement(anyString()))
                .thenReturn(
                        lockStatement,
                        scoreStatement,
                        updateAttemptStatement,
                        updateAnswersStatement
                );

        when(lockStatement.executeQuery())
                .thenReturn(lockResultSet);

        when(scoreStatement.executeQuery())
                .thenReturn(scoreResultSet);

        when(lockResultSet.next()).thenReturn(true);
        when(lockResultSet.getInt("exam_id")).thenReturn(1);
        when(lockResultSet.getString("status"))
                .thenReturn("IN_PROGRESS");

        when(scoreResultSet.next()).thenReturn(true);
        when(scoreResultSet.getInt("score")).thenReturn(15);

        when(updateAttemptStatement.executeUpdate()).thenReturn(1);
        when(updateAnswersStatement.executeUpdate()).thenReturn(3);
    }

    private Exam createExam(int durationMinutes) {

        return new Exam(
                1,
                "Java Programming",
                "Java examination",
                durationMinutes,
                100
        );
    }

    private ExamAttempt createAttempt(
            int attemptId,
            LocalDateTime startedAt,
            String status) {

        return new ExamAttempt(
                attemptId,
                5,
                1,
                startedAt,
                null,
                0,
                status
        );
    }

    // ---------------- EVALUATION TESTS ----------------

    @Test
    void evaluateExamCalculatesAndReturnsScore()
            throws SQLException {

        int score = service.evaluateExam(10);

        assertEquals(15, score);

        verify(connection).commit();
        verify(connection).setAutoCommit(false);
        verify(connection).setAutoCommit(true);

        verify(updateAttemptStatement).setInt(1, 15);
        verify(updateAttemptStatement).setInt(2, 10);

        verify(updateAnswersStatement).setInt(1, 10);

        verify(connection, never()).rollback();
    }

    @Test
    void evaluateExamRejectsInvalidAttemptId()
            throws SQLException {

        when(lockResultSet.next()).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.evaluateExam(10)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).setAutoCommit(true);
    }

    @Test
    void evaluateExamRejectsAlreadySubmittedAttempt()
            throws SQLException {

        when(lockResultSet.getString("status"))
                .thenReturn("SUBMITTED");

        assertThrows(
                IllegalStateException.class,
                () -> service.evaluateExam(10)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).setAutoCommit(true);
    }

    @Test
    void evaluateExamRejectsAbandonedAttempt()
            throws SQLException {

        when(lockResultSet.getString("status"))
                .thenReturn("ABANDONED");

        assertThrows(
                IllegalStateException.class,
                () -> service.evaluateExam(10)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void evaluateExamRejectsWhenAttemptUpdateFails()
            throws SQLException {

        when(updateAttemptStatement.executeUpdate())
                .thenReturn(0);

        assertThrows(
                IllegalStateException.class,
                () -> service.evaluateExam(10)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void evaluateExamRollsBackWhenDatabaseFails()
            throws SQLException {

        when(scoreStatement.executeQuery())
                .thenThrow(new SQLException("Database error"));

        assertThrows(
                SQLException.class,
                () -> service.evaluateExam(10)
        );

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection).setAutoCommit(true);
    }

    // ---------------- AUTOMATIC SUBMISSION TESTS ----------------

    @Test
    void autoSubmitRejectsMissingAttempt()
            throws SQLException {

        when(attemptDAO.getAttemptById(10))
                .thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.autoSubmitIfTimeExpired(10)
        );

        verifyNoInteractions(examDAO);
    }

    @Test
    void autoSubmitRejectsAlreadySubmittedAttempt()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10,
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70),
                "SUBMITTED"
        );

        when(attemptDAO.getAttemptById(10))
                .thenReturn(attempt);

        assertFalse(service.autoSubmitIfTimeExpired(10));

        verifyNoInteractions(examDAO);
    }

    @Test
    void autoSubmitReturnsFalseWhenExamIsStillActive()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10,
                LocalDateTime.now(INDIA_ZONE).minusMinutes(5),
                "IN_PROGRESS"
        );

        when(attemptDAO.getAttemptById(10))
                .thenReturn(attempt);

        when(examDAO.getExamById(1))
                .thenReturn(createExam(60));

        assertFalse(service.autoSubmitIfTimeExpired(10));

    }

    @Test
    void autoSubmitReturnsTrueWhenDeadlineHasExpired()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10,
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70),
                "IN_PROGRESS"
        );

        when(attemptDAO.getAttemptById(10))
                .thenReturn(attempt);

        when(examDAO.getExamById(1))
                .thenReturn(createExam(60));

        ExamResultService spyService = spy(service);

        doReturn(15).when(spyService).evaluateExam(10);

        assertTrue(spyService.autoSubmitIfTimeExpired(10));

        verify(spyService).evaluateExam(10);
    }

    @Test
    void autoSubmitReturnsFalseWhenEvaluationIsAlreadyClosed()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10,
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70),
                "IN_PROGRESS"
        );

        when(attemptDAO.getAttemptById(10))
                .thenReturn(attempt);

        when(examDAO.getExamById(1))
                .thenReturn(createExam(60));

        ExamResultService spyService = spy(service);

        doThrow(new IllegalStateException("Already submitted"))
                .when(spyService).evaluateExam(10);

        assertFalse(spyService.autoSubmitIfTimeExpired(10));
    }

    @Test
    void autoSubmitRejectsMissingExam()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10,
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70),
                "IN_PROGRESS"
        );

        when(attemptDAO.getAttemptById(10))
                .thenReturn(attempt);

        when(examDAO.getExamById(1))
                .thenReturn(null);

        assertThrows(
                IllegalStateException.class,
                () -> service.autoSubmitIfTimeExpired(10)
        );
    }

    @Test
    void autoSubmitRejectsMissingStartTime()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10,
                null,
                "IN_PROGRESS"
        );

        when(attemptDAO.getAttemptById(10))
                .thenReturn(attempt);

        when(examDAO.getExamById(1))
                .thenReturn(createExam(60));

        assertThrows(
                IllegalStateException.class,
                () -> service.autoSubmitIfTimeExpired(10)
        );
    }
}
