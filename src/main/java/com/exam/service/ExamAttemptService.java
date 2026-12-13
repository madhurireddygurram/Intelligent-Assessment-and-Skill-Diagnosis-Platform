
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class ExamAttemptService {

    private final ExamAttemptDAO attemptDAO;
    private final ExamDAO examDAO;
    private final ExamService examService;

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    // Default constructor used by the application.
    public ExamAttemptService() {
        this(
                new ExamAttemptDAO(),
                new ExamDAO(),
                new ExamService()
        );
    }

    // Constructor used by unit tests to inject mock dependencies.
    public ExamAttemptService(
            ExamAttemptDAO attemptDAO,
            ExamDAO examDAO,
            ExamService examService) {

        this.attemptDAO = attemptDAO;
        this.examDAO = examDAO;
        this.examService = examService;
    }

    // Start a new exam attempt. Multiple attempts are allowed.
    public int startExam(int studentId, int examId)
            throws SQLException {

        if (studentId <= 0 || examId <= 0) {
            return -1;
        }

        Exam exam = examDAO.getExamById(examId);

        if (exam == null) {
            return -1;
        }

        if (!examService.isExamAvailable(exam)) {
            return -3;
        }

        return attemptDAO.startExam(studentId, examId);
    }

    // Get attempt by ID.
    public ExamAttempt getAttemptById(int attemptId)
            throws SQLException {

        return attemptDAO.getAttemptById(attemptId);
    }

    // Get all attempts belonging to a student.
    public List<ExamAttempt> getAttemptsByStudentId(int studentId)
            throws SQLException {

        return attemptDAO.getAttemptsByStudentId(studentId);
    }

    // Get a student's previous attempt for a particular exam.
    public ExamAttempt getAttemptByStudentAndExam(
            int studentId, int examId) throws SQLException {

        return attemptDAO.getAttemptByStudentAndExam(
                studentId, examId);
    }

    // Update heartbeat for an active attempt.
    public boolean updateLastActivity(int attemptId)
            throws SQLException {

        if (attemptId <= 0) {
            return false;
        }

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return false;
        }

        // Do not update activity if the exam time has expired.
        if (isTimeExpired(attemptId)) {
            return false;
        }

        return attemptDAO.updateLastActivity(attemptId);
    }

    // Abandon an active attempt.
    public boolean abandonAttempt(int attemptId)
            throws SQLException {

        if (attemptId <= 0) {
            return false;
        }

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return false;
        }

        // An expired attempt should be automatically submitted.
        if (isTimeExpired(attemptId)) {
            return false;
        }

        return attemptDAO.abandonAttempt(attemptId);
    }

    // Calculate the exam deadline.
    public LocalDateTime getExamDeadline(int attemptId)
            throws SQLException {

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null || attempt.getStartedAt() == null) {
            return null;
        }

        Exam exam =
                examDAO.getExamById(attempt.getExamId());

        if (exam == null) {
            return null;
        }

        LocalDateTime durationDeadline =
                attempt.getStartedAt().plusMinutes(
                        exam.getDurationMinutes());

        LocalDateTime examEndTime = exam.getEndTime();

        if (examEndTime != null &&
                examEndTime.isBefore(durationDeadline)) {

            return examEndTime;
        }

        return durationDeadline;
    }

    // Get remaining time in seconds.
    public long getRemainingSeconds(int attemptId)
            throws SQLException {

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return 0;
        }

        LocalDateTime deadline =
                getExamDeadline(attemptId);

        if (deadline == null) {
            return 0;
        }

        LocalDateTime now =
                LocalDateTime.now(INDIA_ZONE);

        long remaining =
                Duration.between(now, deadline).getSeconds();

        return Math.max(0, remaining);
    }

    // Check whether the exam time has expired.
    public boolean isTimeExpired(int attemptId)
            throws SQLException {

        return getRemainingSeconds(attemptId) <= 0;
    }
}
