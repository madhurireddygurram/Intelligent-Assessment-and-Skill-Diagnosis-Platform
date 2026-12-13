
package com.exam.service;

import com.exam.dao.ExamDAO;
import com.exam.model.Exam;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExamServiceTest {

    private ExamDAO examDAO;
    private ExamService examService;

    @BeforeEach
    void setUp() {
        examDAO = mock(ExamDAO.class);
        examService = new ExamService(examDAO);
    }

    // 1. Create a valid exam
    @Test
    void shouldCreateValidExam() throws SQLException {

        Exam exam = new Exam(
                0, "Java Test", "Java programming",
                30, 20
        );

        when(examDAO.createExam(exam)).thenReturn(true);

        assertTrue(examService.createExam(exam));

        verify(examDAO).createExam(exam);
    }

    // 2. Reject empty exam name
    @Test
    void shouldRejectExamWithEmptyName() throws SQLException {

        Exam exam = new Exam(
                0, "   ", "Description", 30, 20
        );

        assertFalse(examService.createExam(exam));

        verify(examDAO, never()).createExam(any());
    }

    // 3. Reject null exam name
    @Test
    void shouldRejectExamWithNullName() throws SQLException {

        Exam exam = new Exam(
                0, null, "Description", 30, 20
        );

        assertFalse(examService.createExam(exam));

        verify(examDAO, never()).createExam(any());
    }

    // 4. Reject zero duration
    @Test
    void shouldRejectExamWithZeroDuration() throws SQLException {

        Exam exam = new Exam(
                0, "Java Test", "Description", 0, 20
        );

        assertFalse(examService.createExam(exam));
    }

    // 5. Reject negative duration
    @Test
    void shouldRejectExamWithNegativeDuration() throws SQLException {

        Exam exam = new Exam(
                0, "Java Test", "Description", -10, 20
        );

        assertFalse(examService.createExam(exam));
    }

    // 6. Reject zero total marks
    @Test
    void shouldRejectExamWithZeroMarks() throws SQLException {

        Exam exam = new Exam(
                0, "Java Test", "Description", 30, 0
        );

        assertFalse(examService.createExam(exam));
    }

    // 7. Reject invalid schedule
    @Test
    void shouldRejectExamWhenEndTimeIsBeforeStartTime()
            throws SQLException {

        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 20, 10, 0);

        Exam exam = new Exam(
                0, "Java Test", "Description",
                30, 20, start, end
        );

        assertFalse(examService.createExam(exam));
    }

    // 8. Reject incomplete schedule
    @Test
    void shouldRejectExamWithOnlyStartTime() throws SQLException {

        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 10, 0);

        Exam exam = new Exam(
                0, "Java Test", "Description",
                30, 20, start, null
        );

        assertFalse(examService.createExam(exam));
    }

    // 9. Allow exam without schedule
    @Test
    void shouldCreateExamWithoutSchedule() throws SQLException {

        Exam exam = new Exam(
                0, "Java Test", "Description", 30, 20
        );

        when(examDAO.createExam(exam)).thenReturn(true);

        assertTrue(examService.createExam(exam));
    }

    // 10. Retrieve all exams
    @Test
    void shouldReturnAllExams() throws SQLException {

        Exam exam1 = new Exam(
                1, "Java Test", "Java", 30, 20
        );

        Exam exam2 = new Exam(
                2, "Python Test", "Python", 30, 25
        );

        List<Exam> exams = Arrays.asList(exam1, exam2);

        when(examDAO.getAllExams()).thenReturn(exams);

        List<Exam> result = examService.getAllExams();

        assertEquals(2, result.size());
        assertEquals("Java Test", result.get(0).getExamName());
    }

    // 11. Return empty list when no exams exist
    @Test
    void shouldReturnEmptyListWhenNoExamsExist() throws SQLException {

        when(examDAO.getAllExams())
                .thenReturn(Collections.emptyList());

        assertTrue(examService.getAllExams().isEmpty());
    }

    // 12. Retrieve exam using valid ID
    @Test
    void shouldReturnExamForValidId() throws SQLException {

        Exam exam = new Exam(
                1, "Java Test", "Java", 30, 20
        );

        when(examDAO.getExamById(1)).thenReturn(exam);

        Exam result = examService.getExamById(1);

        assertNotNull(result);
        assertEquals("Java Test", result.getExamName());
    }

    // 13. Reject invalid exam ID
    @Test
    void shouldReturnNullForInvalidExamId() throws SQLException {

        assertNull(examService.getExamById(0));
        assertNull(examService.getExamById(-1));

        verify(examDAO, never()).getExamById(anyInt());
    }

    // 14. Update valid exam schedule
    @Test
    void shouldUpdateValidExamSchedule() throws SQLException {

        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 20, 11, 0);

        when(examDAO.updateExamSchedule(1, start, end))
                .thenReturn(true);

        assertTrue(
                examService.updateExamSchedule(1, start, end)
        );
    }

    // 15. Reject invalid exam schedule update
    @Test
    void shouldRejectInvalidExamScheduleUpdate() throws SQLException {

        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 20, 10, 0);

        assertFalse(
                examService.updateExamSchedule(1, start, end)
        );

        verify(examDAO, never())
                .updateExamSchedule(anyInt(), any(), any());
    }

    // 16. Reject invalid exam ID during schedule update
    @Test
    void shouldRejectInvalidExamIdDuringScheduleUpdate()
            throws SQLException {

        LocalDateTime start = LocalDateTime.of(2026, 12, 20, 10, 0);
        LocalDateTime end = LocalDateTime.of(2026, 12, 20, 11, 0);

        assertFalse(
                examService.updateExamSchedule(0, start, end)
        );
    }

    // 17. Exam without schedule is always available
    @Test
    void shouldTreatUnscheduledExamAsAvailable() {

        Exam exam = new Exam(
                1, "Java Test", "Java", 30, 20
        );

        assertTrue(examService.isExamAvailable(exam));
    }

    // 18. Null exam is not available
    @Test
    void shouldRejectNullExamAsUnavailable() {

        assertFalse(examService.isExamAvailable(null));
    }

    // 19. Exam with incomplete schedule is unavailable
    @Test
    void shouldTreatIncompleteScheduleAsUnavailable() {

        LocalDateTime start = LocalDateTime.now();

        Exam exam = new Exam(
                1, "Java Test", "Java",
                30, 20, start, null
        );

        assertFalse(examService.isExamAvailable(exam));
    }

    // 20. Exam is available inside its schedule
    @Test
    void shouldAllowExamDuringItsSchedule() {

        LocalDateTime start = LocalDateTime.now().minusMinutes(10);
        LocalDateTime end = LocalDateTime.now().plusMinutes(10);

        Exam exam = new Exam(
                1, "Java Test", "Java",
                30, 20, start, end
        );

        assertTrue(examService.isExamAvailable(exam));
    }

    // 21. Exam is unavailable before its schedule
    @Test
    void shouldRejectExamBeforeItsSchedule() {

        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = LocalDateTime.now().plusHours(2);

        Exam exam = new Exam(
                1, "Java Test", "Java",
                30, 20, start, end
        );

        assertFalse(examService.isExamAvailable(exam));
    }

    // 22. Exam is unavailable after its schedule
    @Test
    void shouldRejectExamAfterItsSchedule() {

        LocalDateTime start = LocalDateTime.now().minusHours(2);
        LocalDateTime end = LocalDateTime.now().minusHours(1);

        Exam exam = new Exam(
                1, "Java Test", "Java",
                30, 20, start, end
        );

        assertFalse(examService.isExamAvailable(exam));
    }
}
