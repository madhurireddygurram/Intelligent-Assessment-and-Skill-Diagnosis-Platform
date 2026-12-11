
package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.ExamAttempt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamAttemptDAO {

    public int startExam(int studentId, int examId) throws SQLException {

        String lockStudentSQL =
                "SELECT student_id FROM students WHERE student_id = ? FOR UPDATE";

        String checkAttemptSQL =
                "SELECT attempt_id FROM exam_attempts " +
                "WHERE student_id = ? AND exam_id = ? LIMIT 1";

        String insertSQL =
                "INSERT INTO exam_attempts " +
                "(student_id, exam_id, status, last_activity_at) " +
                "VALUES (?, ?, 'IN_PROGRESS', CURRENT_TIMESTAMP)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                             con.prepareStatement(lockStudentSQL)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(checkAttemptSQL)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, examId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return -2;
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

                    if (rows == 0) {
                        con.rollback();
                        return -1;
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int attemptId = keys.getInt(1);
                            con.commit();
                            return attemptId;
                        }
                    }
                }

                con.rollback();
                return -1;

            } catch (SQLException e) {
                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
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

    // Find inactive attempts.
    // If last_activity_at is NULL, use started_at instead.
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

    // Abandon only if the attempt is still inactive.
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
