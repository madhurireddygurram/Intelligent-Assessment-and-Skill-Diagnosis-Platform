
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class ExamAttemptService {

    private final ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
    private final ExamDAO examDAO = new ExamDAO();

    public int startExam(int studentId, int examId) throws SQLException {
        if (studentId <= 0 || examId <= 0) {
            return -1;
        }

        if (examDAO.getExamById(examId) == null) {
            return -1;
        }

        return attemptDAO.startExam(studentId, examId);
    }

    public ExamAttempt getAttemptById(int attemptId) throws SQLException {
        if (attemptId <= 0) {
            return null;
        }
        return attemptDAO.getAttemptById(attemptId);
    }

    public List<ExamAttempt> getAttemptsByStudentId(int studentId)
            throws SQLException {
        if (studentId <= 0) {
            return List.of();
        }
        return attemptDAO.getAttemptsByStudentId(studentId);
    }

    public LocalDateTime getExamDeadline(int attemptId) throws SQLException {
        ExamAttempt attempt = attemptDAO.getAttemptById(attemptId);

        if (attempt == null || attempt.getStartedAt() == null) {
            return null;
        }

        Exam exam = examDAO.getExamById(attempt.getExamId());

        if (exam == null) {
            return null;
        }

        return attempt.getStartedAt().plusMinutes(exam.getDurationMinutes());
    }

    public long getRemainingSeconds(int attemptId) throws SQLException {
        ExamAttempt attempt = attemptDAO.getAttemptById(attemptId);

        if (attempt == null || attempt.getStartedAt() == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return 0;
        }

        LocalDateTime deadline = getExamDeadline(attemptId);

        if (deadline == null) {
            return 0;
        }

        long remainingSeconds =
                Duration.between(LocalDateTime.now(), deadline).getSeconds();

        return Math.max(0, remainingSeconds);
    }

    public boolean isTimeExpired(int attemptId) throws SQLException {
        return getRemainingSeconds(attemptId) <= 0;
    }
}
