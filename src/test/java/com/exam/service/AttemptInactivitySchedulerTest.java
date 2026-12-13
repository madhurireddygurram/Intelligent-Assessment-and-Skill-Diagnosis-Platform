
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.model.ExamAttempt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.*;

class AttemptInactivitySchedulerTest {

    private ExamAttemptDAO attemptDAO;
    private ExamResultService resultService;
    private AttemptInactivityScheduler scheduler;

    @BeforeEach
    void setUp() {

        attemptDAO = mock(ExamAttemptDAO.class);
        resultService = mock(ExamResultService.class);

        scheduler = new AttemptInactivityScheduler(
                attemptDAO,
                resultService
        );
    }

    private ExamAttempt createAttempt(int attemptId) {

        return new ExamAttempt(
                attemptId,
                5,
                1,
                LocalDateTime.now().minusMinutes(5),
                null,
                0,
                "IN_PROGRESS"
        );
    }

    // ---------------- INACTIVITY CHECK TESTS ----------------

    @Test
    void checkInactiveAttemptsRetrievesInactiveAttempts()
            throws SQLException {

        when(attemptDAO.getInactiveAttempts(60))
                .thenReturn(List.of());

        scheduler.checkInactiveAttempts();

        verify(attemptDAO).getInactiveAttempts(60);
        verifyNoInteractions(resultService);
    }

    @Test
    void checkInactiveAttemptsAutomaticallySubmitsExpiredExam()
            throws Exception {

        ExamAttempt attempt = createAttempt(10);

        when(attemptDAO.getInactiveAttempts(60))
                .thenReturn(List.of(attempt));

        when(resultService.autoSubmitIfTimeExpired(10))
                .thenReturn(true);

        scheduler.checkInactiveAttempts();

        verify(resultService).autoSubmitIfTimeExpired(10);

        verify(attemptDAO, never())
                .abandonInactiveAttempt(anyInt(), anyInt());
    }

    @Test
    void checkInactiveAttemptsAbandonsUnexpiredInactiveExam()
            throws Exception {

        ExamAttempt attempt = createAttempt(10);

        when(attemptDAO.getInactiveAttempts(60))
                .thenReturn(List.of(attempt));

        when(resultService.autoSubmitIfTimeExpired(10))
                .thenReturn(false);

        when(attemptDAO.abandonInactiveAttempt(10, 60))
                .thenReturn(true);

        scheduler.checkInactiveAttempts();

        verify(resultService).autoSubmitIfTimeExpired(10);

        verify(attemptDAO)
                .abandonInactiveAttempt(10, 60);
    }

    @Test
    void checkInactiveAttemptsDoesNotAbandonWhenDAORejects()
            throws Exception {

        ExamAttempt attempt = createAttempt(10);

        when(attemptDAO.getInactiveAttempts(60))
                .thenReturn(List.of(attempt));

        when(resultService.autoSubmitIfTimeExpired(10))
                .thenReturn(false);

        when(attemptDAO.abandonInactiveAttempt(10, 60))
                .thenReturn(false);

        scheduler.checkInactiveAttempts();

        verify(attemptDAO)
                .abandonInactiveAttempt(10, 60);
    }

    // ---------------- MULTIPLE ATTEMPT TESTS ----------------

    @Test
    void checkInactiveAttemptsProcessesMultipleAttempts()
            throws Exception {

        ExamAttempt firstAttempt = createAttempt(10);
        ExamAttempt secondAttempt = createAttempt(20);

        when(attemptDAO.getInactiveAttempts(60))
                .thenReturn(List.of(firstAttempt, secondAttempt));

        when(resultService.autoSubmitIfTimeExpired(10))
                .thenReturn(true);

        when(resultService.autoSubmitIfTimeExpired(20))
                .thenReturn(false);

        when(attemptDAO.abandonInactiveAttempt(20, 60))
                .thenReturn(true);

        scheduler.checkInactiveAttempts();

        verify(resultService).autoSubmitIfTimeExpired(10);
        verify(resultService).autoSubmitIfTimeExpired(20);

        verify(attemptDAO, never())
                .abandonInactiveAttempt(10, 60);

        verify(attemptDAO)
                .abandonInactiveAttempt(20, 60);
    }

    // ---------------- ERROR HANDLING TESTS ----------------

    @Test
    void checkInactiveAttemptsContinuesAfterIndividualAttemptError()
            throws Exception {

        ExamAttempt firstAttempt = createAttempt(10);
        ExamAttempt secondAttempt = createAttempt(20);

        when(attemptDAO.getInactiveAttempts(60))
                .thenReturn(List.of(firstAttempt, secondAttempt));

        when(resultService.autoSubmitIfTimeExpired(10))
                .thenThrow(new SQLException("Database error"));

        when(resultService.autoSubmitIfTimeExpired(20))
                .thenReturn(false);

        when(attemptDAO.abandonInactiveAttempt(20, 60))
                .thenReturn(true);

        assertDoesNotThrow(
                () -> scheduler.checkInactiveAttempts()
        );

        verify(resultService).autoSubmitIfTimeExpired(10);
        verify(resultService).autoSubmitIfTimeExpired(20);

        verify(attemptDAO)
                .abandonInactiveAttempt(20, 60);
    }

    @Test
    void checkInactiveAttemptsHandlesRetrievalError()
            throws Exception {

        when(attemptDAO.getInactiveAttempts(60))
                .thenThrow(new SQLException("Database unavailable"));

        assertDoesNotThrow(
                () -> scheduler.checkInactiveAttempts()
        );

        verify(attemptDAO).getInactiveAttempts(60);
        verifyNoInteractions(resultService);
    }
}
