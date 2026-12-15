
package com.exam.service;

import com.exam.db.ConnectionProvider;
import com.exam.db.DBConnection;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;
import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class ExamResultService {

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final ExamAttemptDAO attemptDAO;
    private final ExamDAO examDAO;
    private final ConnectionProvider connectionProvider;

    public ExamResultService() {
        this(
                new ExamAttemptDAO(),
                new ExamDAO(),
                DBConnection::getConnection
        );
    }

    public ExamResultService(
            ExamAttemptDAO attemptDAO,
            ExamDAO examDAO,
            ConnectionProvider connectionProvider) {

        this.attemptDAO = attemptDAO;
        this.examDAO = examDAO;
        this.connectionProvider = connectionProvider;
    }

    // Evaluate an examination and save its result.
    public int evaluateExam(int attemptId) throws SQLException {

        String lockSql = """
                SELECT student_id, exam_id, status
                FROM exam_attempts
                WHERE attempt_id = ?
                FOR UPDATE
                """;

        String sql = """
                SELECT COALESCE(SUM(q.marks), 0) AS score
                FROM student_answers sa
                JOIN questions q ON sa.question_id = q.question_id
                WHERE sa.attempt_id = ?
                AND UPPER(sa.selected_option) = UPPER(q.correct_option)
                AND q.exam_id = ?
                AND (
                    NOT EXISTS (
                        SELECT 1
                        FROM attempt_questions aqx
                        WHERE aqx.attempt_id = sa.attempt_id
                    )
                    OR EXISTS (
                        SELECT 1
                        FROM attempt_questions aq
                        WHERE aq.attempt_id = sa.attempt_id
                        AND aq.question_id = q.question_id
                    )
                )
                """;

        String updateSql = """
                UPDATE exam_attempts
                SET score = ?, status = 'SUBMITTED',
                    submitted_at = CURRENT_TIMESTAMP
                WHERE attempt_id = ? AND status = 'IN_PROGRESS'
                """;

        String updateCorrectnessSql = """
                UPDATE student_answers sa
                JOIN questions q
                    ON sa.question_id = q.question_id
                SET sa.is_correct =
                    (UPPER(sa.selected_option) = UPPER(q.correct_option))
                WHERE sa.attempt_id = ?
                AND (
                    NOT EXISTS (
                        SELECT 1
                        FROM attempt_questions aqx
                        WHERE aqx.attempt_id = sa.attempt_id
                    )
                    OR EXISTS (
                        SELECT 1
                        FROM attempt_questions aq
                        WHERE aq.attempt_id = sa.attempt_id
                        AND aq.question_id = q.question_id
                    )
                )
                """;

        try (Connection con = connectionProvider.getConnection()) {

            con.setAutoCommit(false);

            try {
                int examId;

                // Lock the attempt to prevent duplicate submissions.
                try (PreparedStatement lockPs =
                             con.prepareStatement(lockSql)) {

                    lockPs.setInt(1, attemptId);

                    try (ResultSet rs = lockPs.executeQuery()) {

                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Invalid attempt ID.");
                        }

                        examId = rs.getInt("exam_id");
                        String status = rs.getString("status");

                        if (!"IN_PROGRESS".equalsIgnoreCase(status)) {
                            throw new IllegalStateException(
                                    "Exam has already been submitted or closed.");
                        }
                    }
                }

                // Calculate score using only assigned questions.
                int score;

                try (PreparedStatement ps =
                             con.prepareStatement(sql)) {

                    ps.setInt(1, attemptId);
                    ps.setInt(2, examId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        score = rs.getInt("score");
                    }
                }

                // Save score and submit attempt.
                try (PreparedStatement ps =
                             con.prepareStatement(updateSql)) {

                    ps.setInt(1, score);
                    ps.setInt(2, attemptId);

                    if (ps.executeUpdate() != 1) {
                        throw new IllegalStateException(
                                "Exam has already been submitted or closed.");
                    }
                }

                // Update correctness only for assigned questions.
                try (PreparedStatement ps =
                             con.prepareStatement(updateCorrectnessSql)) {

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

    // Automatically submit an examination after its deadline.
    public boolean autoSubmitIfTimeExpired(int attemptId)
            throws SQLException {

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null) {
            throw new IllegalArgumentException("Invalid attempt ID.");
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return false;
        }

        Exam exam =
                examDAO.getExamById(attempt.getExamId());

        if (exam == null || attempt.getStartedAt() == null) {
            throw new IllegalStateException(
                    "Exam or examination start time not found."
            );
        }

        LocalDateTime durationDeadline =
                attempt.getStartedAt()
                        .plusMinutes(exam.getDurationMinutes());

        LocalDateTime deadline =
                (exam.getEndTime() != null &&
                        exam.getEndTime().isBefore(durationDeadline))
                        ? exam.getEndTime()
                        : durationDeadline;

        if (LocalDateTime.now(INDIA_ZONE).isBefore(deadline)) {
            return false;
        }

        try {
            evaluateExam(attemptId);

        } catch (IllegalStateException e) {
            return false;
        }

        System.out.println("Examination time expired!");
        System.out.println("Your examination was automatically submitted.");

        return true;
    }
}
