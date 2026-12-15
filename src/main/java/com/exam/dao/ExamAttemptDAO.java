
package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.ExamAttempt;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExamAttemptDAO {

    // Existing method retained for compatibility.
    public int startExam(int studentId, int examId) throws SQLException {

        String checkStudentSQL =
                "SELECT student_id FROM students WHERE student_id = ?";

        String insertSQL =
                "INSERT INTO exam_attempts " +
                "(student_id, exam_id, status, last_activity_at) " +
                "VALUES (?, ?, 'IN_PROGRESS', CURRENT_TIMESTAMP)";

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps =
                         con.prepareStatement(checkStudentSQL)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return -1;
                    }
                }
            }

            try (PreparedStatement ps =
                         con.prepareStatement(
                                 insertSQL,
                                 Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, studentId);
                ps.setInt(2, examId);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            return keys.getInt(1);
                        }
                    }
                }
            }
        }

        return -1;
    }

    // Creates an attempt and assigns verified questions in one transaction.
    public int startExam(
            int studentId,
            int examId,
            List<Integer> questionIds) throws SQLException {

        if (studentId <= 0 || examId <= 0 ||
                questionIds == null || questionIds.isEmpty()) {
            return -1;
        }

        Set<Integer> uniqueQuestionIds = new HashSet<>();

        for (Integer questionId : questionIds) {
            if (questionId == null || questionId <= 0 ||
                    !uniqueQuestionIds.add(questionId)) {
                throw new SQLException(
                        "Invalid or duplicate question ID in selection."
                );
            }
        }

        String checkStudentSQL =
                "SELECT student_id FROM students WHERE student_id = ?";

        String verifyQuestionsSQL =
                "SELECT COUNT(*) FROM questions " +
                "WHERE exam_id = ? AND question_id IN (%s)";

        String placeholders = String.join(
                ",",
                java.util.Collections.nCopies(questionIds.size(), "?")
        );

        verifyQuestionsSQL = String.format(
                verifyQuestionsSQL,
                placeholders
        );

        String insertAttemptSQL =
                "INSERT INTO exam_attempts " +
                "(student_id, exam_id, status, last_activity_at) " +
                "VALUES (?, ?, 'IN_PROGRESS', CURRENT_TIMESTAMP)";

        String insertQuestionSQL =
                "INSERT INTO attempt_questions " +
                "(attempt_id, question_id, display_order) " +
                "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Verify that the student exists.
                try (PreparedStatement ps =
                             con.prepareStatement(checkStudentSQL)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                    }
                }

                // Verify every selected question belongs to this exam.
                try (PreparedStatement ps =
                             con.prepareStatement(verifyQuestionsSQL)) {

                    ps.setInt(1, examId);

                    for (int i = 0; i < questionIds.size(); i++) {
                        ps.setInt(i + 2, questionIds.get(i));
                    }

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() ||
                                rs.getInt(1) != questionIds.size()) {
                            throw new SQLException(
                                    "One or more selected questions " +
                                    "do not belong to this exam."
                            );
                        }
                    }
                }

                // Create the attempt.
                int attemptId;

                try (PreparedStatement ps =
                             con.prepareStatement(
                                     insertAttemptSQL,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, examId);

                    int rows = ps.executeUpdate();

                    if (rows == 0) {
                        throw new SQLException(
                                "Failed to create exam attempt."
                        );
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not retrieve attempt ID."
                            );
                        }

                        attemptId = keys.getInt(1);
                    }
                }

                // Save verified questions in display order.
                try (PreparedStatement ps =
                             con.prepareStatement(insertQuestionSQL)) {

                    int displayOrder = 1;

                    for (Integer questionId : questionIds) {

                        ps.setInt(1, attemptId);
                        ps.setInt(2, questionId);
                        ps.setInt(3, displayOrder++);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                return attemptId;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }

    public ExamAttempt getAttemptById(int attemptId) throws SQLException {

        String sql =
                "SELECT * FROM exam_attempts WHERE attempt_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attemptId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAttempt(rs);
                }
            }
        }

        return null;
    }

    public ExamAttempt getAttemptByStudentAndExam(
            int studentId, int examId) throws SQLException {

        String sql =
                "SELECT * FROM exam_attempts " +
                "WHERE student_id = ? AND exam_id = ? " +
                "ORDER BY started_at DESC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAttempt(rs);
                }
            }
        }

        return null;
    }

    public List<ExamAttempt> getAttemptsByStudentId(
            int studentId) throws SQLException {

        List<ExamAttempt> attempts = new ArrayList<>();

        String sql =
                "SELECT * FROM exam_attempts " +
                "WHERE student_id = ? ORDER BY started_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    attempts.add(mapAttempt(rs));
                }
            }
        }

        return attempts;
    }

    public List<ExamAttempt> getAllAttempts() throws SQLException {

        List<ExamAttempt> attempts = new ArrayList<>();

        String sql =
                "SELECT * FROM exam_attempts ORDER BY started_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                attempts.add(mapAttempt(rs));
            }
        }

        return attempts;
    }

    public boolean updateLastActivity(int attemptId) throws SQLException {

        String sql =
                "UPDATE exam_attempts " +
                "SET last_activity_at = CURRENT_TIMESTAMP " +
                "WHERE attempt_id = ? AND status = 'IN_PROGRESS'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attemptId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean abandonAttempt(int attemptId) throws SQLException {

        String sql =
                "UPDATE exam_attempts " +
                "SET status = 'ABANDONED', " +
                "submitted_at = CURRENT_TIMESTAMP " +
                "WHERE attempt_id = ? AND status = 'IN_PROGRESS'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attemptId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<ExamAttempt> getInactiveAttempts(
            int inactiveSeconds) throws SQLException {

        List<ExamAttempt> attempts = new ArrayList<>();

        String sql =
                "SELECT * FROM exam_attempts " +
                "WHERE status = 'IN_PROGRESS' " +
                "AND COALESCE(last_activity_at, started_at) < " +
                "DATE_SUB(CURRENT_TIMESTAMP, INTERVAL ? SECOND)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, inactiveSeconds);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    attempts.add(mapAttempt(rs));
                }
            }
        }

        return attempts;
    }

    public boolean abandonInactiveAttempt(
            int attemptId, int inactiveSeconds) throws SQLException {

        String sql =
                "UPDATE exam_attempts " +
                "SET status = 'ABANDONED', " +
                "submitted_at = CURRENT_TIMESTAMP " +
                "WHERE attempt_id = ? " +
                "AND status = 'IN_PROGRESS' " +
                "AND COALESCE(last_activity_at, started_at) < " +
                "DATE_SUB(CURRENT_TIMESTAMP, INTERVAL ? SECOND)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attemptId);
            ps.setInt(2, inactiveSeconds);

            return ps.executeUpdate() > 0;
        }
    }

    private ExamAttempt mapAttempt(ResultSet rs) throws SQLException {

        Timestamp started = rs.getTimestamp("started_at");
        Timestamp submitted = rs.getTimestamp("submitted_at");

        return new ExamAttempt(
                rs.getInt("attempt_id"),
                rs.getInt("student_id"),
                rs.getInt("exam_id"),
                started == null ? null : started.toLocalDateTime(),
                submitted == null ? null : submitted.toLocalDateTime(),
                rs.getInt("score"),
                rs.getString("status")
        );
    }
}
