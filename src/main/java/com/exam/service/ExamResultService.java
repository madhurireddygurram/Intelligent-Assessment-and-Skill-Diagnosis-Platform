
package com.exam.service;

import com.exam.db.DBConnection;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;
import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;

import java.sql.*;
import java.time.LocalDateTime;

public class ExamResultService {

    private ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
    private ExamDAO examDAO = new ExamDAO();

    // Existing examination evaluation method
    public int evaluateExam(int attemptId) throws SQLException {

        ExamAttempt attempt = attemptDAO.getAttemptById(attemptId);

        if (attempt == null) {
            throw new IllegalArgumentException("Invalid attempt ID.");
        }

        if (!"IN_PROGRESS".equals(attempt.getStatus())) {
            throw new IllegalStateException("Exam has already been submitted.");
        }

        String sql = """
                SELECT COALESCE(SUM(q.marks), 0) AS score
                FROM student_answers sa
                JOIN questions q ON sa.question_id = q.question_id
                WHERE sa.attempt_id = ?
                AND UPPER(sa.selected_option) = UPPER(q.correct_option)
                AND q.exam_id = ?
                """;

        String updateSql = """
                UPDATE exam_attempts
                SET score = ?, status = 'SUBMITTED',
                    submitted_at = CURRENT_TIMESTAMP
                WHERE attempt_id = ? AND status = 'IN_PROGRESS'
                """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int score;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, attemptId);
                    ps.setInt(2, attempt.getExamId());

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        score = rs.getInt("score");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, score);
                    ps.setInt(2, attemptId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Unable to submit exam.");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE student_answers sa " +
                        "JOIN questions q ON sa.question_id = q.question_id " +
                        "SET sa.is_correct = " +
                        "(UPPER(sa.selected_option) = UPPER(q.correct_option)) " +
                        "WHERE sa.attempt_id = ?")) {

                    ps.setInt(1, attemptId);
                    ps.executeUpdate();
                }

                con.commit();
                return score;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Automatically submit an examination after its deadline
    public boolean autoSubmitIfTimeExpired(int attemptId)
            throws SQLException {

        ExamAttempt attempt = attemptDAO.getAttemptById(attemptId);

        if (attempt == null) {
            throw new IllegalArgumentException("Invalid attempt ID.");
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return false;
        }

        Exam exam = examDAO.getExamById(attempt.getExamId());

        if (exam == null || attempt.getStartedAt() == null) {
            throw new IllegalStateException(
                    "Exam or examination start time not found."
            );
        }

        LocalDateTime deadline = attempt.getStartedAt()
                .plusMinutes(exam.getDurationMinutes());

        if (LocalDateTime.now().isBefore(deadline)) {
            return false;
        }

        evaluateExam(attemptId);

        System.out.println("Examination time expired!");
        System.out.println("Your examination was automatically submitted.");

        return true;
    }
}
