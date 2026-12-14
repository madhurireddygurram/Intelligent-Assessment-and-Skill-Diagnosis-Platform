
package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.Question;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuestionDAO {

    // Add a question
    public boolean addQuestion(Question question) throws SQLException {

        String sql = "INSERT INTO questions " +
                "(exam_id, question_text, topic, option_a, option_b, " +
                "option_c, option_d, correct_option, marks) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, question.getExamId());
            ps.setString(2, question.getQuestionText());
            ps.setString(3, question.getTopic());
            ps.setString(4, question.getOptionA());
            ps.setString(5, question.getOptionB());
            ps.setString(6, question.getOptionC());
            ps.setString(7, question.getOptionD());
            ps.setString(8, String.valueOf(question.getCorrectOption()));
            ps.setInt(9, question.getMarks());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        question.setQuestionId(rs.getInt(1));
                    }
                }
                return true;
            }
        }

        return false;
    }

    // Get all questions belonging to an exam
    public List<Question> getQuestionsByExamId(int examId)
            throws SQLException {

        List<Question> questions = new ArrayList<>();

        String sql = "SELECT question_id, exam_id, question_text, topic, " +
                "option_a, option_b, option_c, option_d, " +
                "correct_option, marks " +
                "FROM questions WHERE exam_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Question question = new Question(
                            rs.getInt("question_id"),
                            rs.getInt("exam_id"),
                            rs.getString("question_text"),
                            rs.getString("topic"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            rs.getString("correct_option").charAt(0),
                            rs.getInt("marks")
                    );

                    questions.add(question);
                }
            }
        }

        return questions;
    }
}
