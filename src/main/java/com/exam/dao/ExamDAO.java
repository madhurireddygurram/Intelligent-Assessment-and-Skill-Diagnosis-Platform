package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.Exam;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExamDAO {

    // Create a new exam
    public boolean createExam(Exam exam) throws SQLException {

        String sql = "INSERT INTO exams " +
                "(exam_name, description, duration_minutes, total_marks) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, exam.getExamName());
            ps.setString(2, exam.getDescription());
            ps.setInt(3, exam.getDurationMinutes());
            ps.setInt(4, exam.getTotalMarks());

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

    // View all available exams
    public List<Exam> getAllExams() throws SQLException {

        List<Exam> exams = new ArrayList<>();

        String sql = "SELECT * FROM exams ORDER BY exam_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Exam exam = new Exam(
                        rs.getInt("exam_id"),
                        rs.getString("exam_name"),
                        rs.getString("description"),
                        rs.getInt("duration_minutes"),
                        rs.getInt("total_marks")
                );

                exams.add(exam);
            }
        }

        return exams;
    }

    // Find exam using ID
    public Exam getExamById(int examId) throws SQLException {

        String sql = "SELECT * FROM exams WHERE exam_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Exam(
                            rs.getInt("exam_id"),
                            rs.getString("exam_name"),
                            rs.getString("description"),
                            rs.getInt("duration_minutes"),
                            rs.getInt("total_marks")
                    );
                }
            }
        }

        return null;
    }
}