
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExamAttemptServiceTest {

    private ExamAttemptDAO attemptDAO;
    private ExamDAO examDAO;
    private ExamService examService;
    private ExamAttemptService service;

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    @BeforeEach
    void setUp() {
        attemptDAO = mock(ExamAttemptDAO.class);
        examDAO = mock(ExamDAO.class);
        examService = mock(ExamService.class);

        service = new ExamAttemptService(
                attemptDAO,
                examDAO,
                examService
        );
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

    // ---------------- START EXAM TESTS ----------------

    @Test
    void startExamRejectsInvalidStudentId() throws SQLException {
        assertEquals(-1, service.startExam(0, 1));

        verifyNoInteractions(attemptDAO, examDAO);
    }

    @Test
    void startExamRejectsInvalidExamId() throws SQLException {
        assertEquals(-1, service.startExam(5, 0));

        verifyNoInteractions(attemptDAO, examDAO);
    }

    @Test
    void startExamReturnsMinusOneWhenExamDoesNotExist()
            throws SQLException {

        when(examDAO.getExamById(1)).thenReturn(null);

        assertEquals(-1, service.startExam(5, 1));

        verify(attemptDAO, never()).startExam(anyInt(), anyInt());
    }

    @Test
    void startExamRejectsUnavailableExam() throws SQLException {
        Exam exam = createExam(60);

        when(examDAO.getExamById(1)).thenReturn(exam);
        when(examService.isExamAvailable(exam)).thenReturn(false);

        assertEquals(-3, service.startExam(5, 1));

        verify(attemptDAO, never()).startExam(anyInt(), anyInt());
    }

    @Test
    void startExamCreatesNewAttemptWhenExamIsAvailable()
            throws SQLException {

        Exam exam = createExam(60);

        when(examDAO.getExamById(1)).thenReturn(exam);
        when(examService.isExamAvailable(exam)).thenReturn(true);
        when(attemptDAO.startExam(5, 1)).thenReturn(25);

        assertEquals(25, service.startExam(5, 1));

        verify(attemptDAO).startExam(5, 1);
    }

    // ---------------- RETRIEVAL TESTS ----------------

    @Test
    void getAttemptByIdDelegatesToDAO() throws SQLException {
        ExamAttempt attempt = createAttempt(
                10, LocalDateTime.now(INDIA_ZONE), "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);

        assertEquals(attempt, service.getAttemptById(10));
    }

    @Test
    void getAttemptsByStudentIdDelegatesToDAO()
            throws SQLException {

        List<ExamAttempt> attempts = List.of(
                createAttempt(10, LocalDateTime.now(INDIA_ZONE),
                        "IN_PROGRESS")
        );

        when(attemptDAO.getAttemptsByStudentId(5))
                .thenReturn(attempts);

        assertEquals(attempts, service.getAttemptsByStudentId(5));
    }

    @Test
    void getAttemptByStudentAndExamDelegatesToDAO()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10, LocalDateTime.now(INDIA_ZONE), "IN_PROGRESS");

        when(attemptDAO.getAttemptByStudentAndExam(5, 1))
                .thenReturn(attempt);

        assertEquals(
                attempt,
                service.getAttemptByStudentAndExam(5, 1)
        );
    }

    // ---------------- ACTIVITY TESTS ----------------

    @Test
    void updateLastActivityRejectsInvalidAttemptId()
            throws SQLException {

        assertFalse(service.updateLastActivity(0));

        verifyNoInteractions(attemptDAO);
    }

    @Test
    void updateLastActivityRejectsMissingAttempt()
            throws SQLException {

        when(attemptDAO.getAttemptById(10)).thenReturn(null);

        assertFalse(service.updateLastActivity(10));

        verify(attemptDAO, never()).updateLastActivity(10);
    }

    @Test
    void updateLastActivityRejectsNonActiveAttempt()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10, LocalDateTime.now(INDIA_ZONE), "ABANDONED");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);

        assertFalse(service.updateLastActivity(10));

        verify(attemptDAO, never()).updateLastActivity(10);
    }

    @Test
    void updateLastActivityRejectsExpiredAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertFalse(service.updateLastActivity(10));

        verify(attemptDAO, never()).updateLastActivity(10);
    }

    @Test
    void updateLastActivitySucceedsForActiveAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(5);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));
        when(attemptDAO.updateLastActivity(10)).thenReturn(true);

        assertTrue(service.updateLastActivity(10));

        verify(attemptDAO).updateLastActivity(10);
    }

    // ---------------- ABANDONMENT TESTS ----------------

    @Test
    void abandonAttemptRejectsInvalidId() throws SQLException {
        assertFalse(service.abandonAttempt(0));

        verifyNoInteractions(attemptDAO);
    }

    @Test
    void abandonAttemptRejectsNonActiveAttempt()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10, LocalDateTime.now(INDIA_ZONE), "SUBMITTED");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);

        assertFalse(service.abandonAttempt(10));

        verify(attemptDAO, never()).abandonAttempt(10);
    }

    @Test
    void abandonAttemptRejectsExpiredAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertFalse(service.abandonAttempt(10));

        verify(attemptDAO, never()).abandonAttempt(10);
    }

    @Test
    void abandonAttemptSucceedsForActiveAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(5);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));
        when(attemptDAO.abandonAttempt(10)).thenReturn(true);

        assertTrue(service.abandonAttempt(10));

        verify(attemptDAO).abandonAttempt(10);
    }

    // ---------------- DEADLINE TESTS ----------------

    @Test
    void getExamDeadlineReturnsNullForMissingAttempt()
            throws SQLException {

        when(attemptDAO.getAttemptById(10)).thenReturn(null);

        assertNull(service.getExamDeadline(10));
    }

    @Test
    void getExamDeadlineReturnsNullWhenStartTimeIsMissing()
            throws SQLException {

        ExamAttempt attempt = createAttempt(10, null, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);

        assertNull(service.getExamDeadline(10));
    }

    @Test
    void getExamDeadlineReturnsNullWhenExamDoesNotExist()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10, LocalDateTime.now(INDIA_ZONE), "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(null);

        assertNull(service.getExamDeadline(10));
    }

    @Test
    void getExamDeadlineUsesExamDuration()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertEquals(
                startedAt.plusMinutes(60),
                service.getExamDeadline(10)
        );
    }

    @Test
    void getExamDeadlineUsesEarlierScheduledEndTime()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE);

        LocalDateTime scheduledEnd =
                startedAt.plusMinutes(30);

        Exam exam = createExam(60);
        exam.setEndTime(scheduledEnd);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(exam);

        assertEquals(scheduledEnd, service.getExamDeadline(10));
    }

    // ---------------- REMAINING TIME TESTS ----------------

    @Test
    void getRemainingSecondsReturnsZeroForMissingAttempt()
            throws SQLException {

        when(attemptDAO.getAttemptById(10)).thenReturn(null);

        assertEquals(0, service.getRemainingSeconds(10));
    }

    @Test
    void getRemainingSecondsReturnsZeroForNonActiveAttempt()
            throws SQLException {

        ExamAttempt attempt = createAttempt(
                10, LocalDateTime.now(INDIA_ZONE), "ABANDONED");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);

        assertEquals(0, service.getRemainingSeconds(10));
    }

    @Test
    void getRemainingSecondsReturnsPositiveValueForActiveAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(5);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertTrue(service.getRemainingSeconds(10) > 0);
    }

    @Test
    void getRemainingSecondsReturnsZeroAfterDeadline()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertEquals(0, service.getRemainingSeconds(10));
    }

    // ---------------- EXPIRY TESTS ----------------

    @Test
    void isTimeExpiredReturnsTrueForExpiredAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(70);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertTrue(service.isTimeExpired(10));
    }

    @Test
    void isTimeExpiredReturnsFalseForActiveAttempt()
            throws SQLException {

        LocalDateTime startedAt =
                LocalDateTime.now(INDIA_ZONE).minusMinutes(5);

        ExamAttempt attempt = createAttempt(
                10, startedAt, "IN_PROGRESS");

        when(attemptDAO.getAttemptById(10)).thenReturn(attempt);
        when(examDAO.getExamById(1)).thenReturn(createExam(60));

        assertFalse(service.isTimeExpired(10));
    }
}
