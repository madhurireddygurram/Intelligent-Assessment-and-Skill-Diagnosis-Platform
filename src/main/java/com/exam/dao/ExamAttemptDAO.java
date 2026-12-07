package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.ExamAttempt;

import java.sql.*;

public class ExamAttemptDAO {

    // Start a new exam attempt
    public int startExam(int studentId, int examId) throws SQLException {

        String sql = "INSERT INTO exam_attempts " +
                "(student_id, exam_id, status) VALUES (?, ?, 'IN_PROGRESS')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, studentId);
            ps.setInt(2, examId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }

        return -1;
    }

    // Get an attempt by ID
    public ExamAttempt getAttemptById(int attemptId) throws SQLException {

        String sql = "SELECT * FROM exam_attempts WHERE attempt_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, attemptId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new ExamAttempt(
                            rs.getInt("attempt_id"),
                            rs.getInt("student_id"),
                            rs.getInt("exam_id"),
                            rs.getTimestamp("started_at").toLocalDateTime(),
                            rs.getTimestamp("submitted_at") == null
                                    ? null
                                    : rs.getTimestamp("submitted_at").toLocalDateTime(),
                            rs.getInt("score"),
                            rs.getString("status")
                    );
                }
            }
        }

        return null;
    }

// Get all exam attempts of a student
public java.util.List<ExamAttempt> getAttemptsByStudentId(int studentId)
        throws SQLException {

    java.util.List<ExamAttempt> attempts = new java.util.ArrayList<>();

    String sql = "SELECT * FROM exam_attempts " +
                 "WHERE student_id = ? ORDER BY started_at DESC";

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, studentId);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp started = rs.getTimestamp("started_at");
                Timestamp submitted = rs.getTimestamp("submitted_at");

                ExamAttempt attempt = new ExamAttempt(
                        rs.getInt("attempt_id"),
                        rs.getInt("student_id"),
                        rs.getInt("exam_id"),
                        started == null ? null : started.toLocalDateTime(),
                        submitted == null ? null : submitted.toLocalDateTime(),
                        rs.getInt("score"),
                        rs.getString("status")
                );

                attempts.add(attempt);
            }
        }
    }

    return attempts;
}


    // Get all examination attempts for admin
    public java.util.List<ExamAttempt> getAllAttempts()
            throws SQLException {

        java.util.List<ExamAttempt> attempts =
                new java.util.ArrayList<>();

        String sql = "SELECT * FROM exam_attempts ORDER BY started_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Timestamp started = rs.getTimestamp("started_at");
                Timestamp submitted = rs.getTimestamp("submitted_at");

                ExamAttempt attempt = new ExamAttempt(
                        rs.getInt("attempt_id"),
                        rs.getInt("student_id"),
                        rs.getInt("exam_id"),
                        started == null ? null : started.toLocalDateTime(),
                        submitted == null ? null : submitted.toLocalDateTime(),
                        rs.getInt("score"),
                        rs.getString("status")
                );

                attempts.add(attempt);
            }
        }

        return attempts;
    }


}