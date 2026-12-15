
package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.Exam;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ExamDAO {

    // Create a new exam with optional schedule and adaptive setting
    public boolean createExam(Exam exam) throws SQLException {

        String sql = "INSERT INTO exams " +
                "(exam_name, description, duration_minutes, total_marks, " +
                "start_time, end_time, adaptive_enabled) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, exam.getExamName());
            ps.setString(2, exam.getDescription());
            ps.setInt(3, exam.getDurationMinutes());
            ps.setInt(4, exam.getTotalMarks());

            ps.setTimestamp(5, exam.getStartTime() == null
                    ? null : Timestamp.valueOf(exam.getStartTime()));

            ps.setTimestamp(6, exam.getEndTime() == null
                    ? null : Timestamp.valueOf(exam.getEndTime()));

            ps.setBoolean(7, exam.isAdaptiveEnabled());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        exam.setExamId(rs.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    // View only active exams
    public List<Exam> getAllExams() throws SQLException {

        List<Exam> exams = new ArrayList<>();

        String sql = "SELECT * FROM exams " +
                     "WHERE is_active = 1 ORDER BY exam_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                exams.add(mapExam(rs));
            }
        }

        return exams;
    }

    // Find an active exam using ID
    public Exam getExamById(int examId) throws SQLException {

        String sql = "SELECT * FROM exams " +
                     "WHERE exam_id = ? AND is_active = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapExam(rs);
                }
            }
        }

        return null;
    }

    // Update an exam's availability schedule
    public boolean updateExamSchedule(
            int examId,
            LocalDateTime startTime,
            LocalDateTime endTime) throws SQLException {

        String sql = "UPDATE exams SET start_time = ?, end_time = ? " +
                     "WHERE exam_id = ? AND is_active = 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, startTime == null
                    ? null : Timestamp.valueOf(startTime));

            ps.setTimestamp(2, endTime == null
                    ? null : Timestamp.valueOf(endTime));

            ps.setInt(3, examId);

            return ps.executeUpdate() > 0;
        }
    }

    // Convert database record into Exam object
    private Exam mapExam(ResultSet rs) throws SQLException {

        Timestamp startTimestamp = rs.getTimestamp("start_time");
        Timestamp endTimestamp = rs.getTimestamp("end_time");

        LocalDateTime startTime = startTimestamp == null
                ? null : startTimestamp.toLocalDateTime();

        LocalDateTime endTime = endTimestamp == null
                ? null : endTimestamp.toLocalDateTime();

        return new Exam(
                rs.getInt("exam_id"),
                rs.getString("exam_name"),
                rs.getString("description"),
                rs.getInt("duration_minutes"),
                rs.getInt("total_marks"),
                startTime,
                endTime,
                rs.getBoolean("adaptive_enabled")
        );
    }
}
