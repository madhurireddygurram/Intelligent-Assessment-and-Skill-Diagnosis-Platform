package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.model.StudentAnswer;

import java.sql.*;

public class StudentAnswerDAO {

    public boolean saveAnswer(StudentAnswer answer) throws SQLException {

        String sql = "INSERT INTO student_answers " +
                "(attempt_id, question_id, selected_option) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE selected_option = VALUES(selected_option)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, answer.getAttemptId());
            ps.setInt(2, answer.getQuestionId());
            ps.setString(3, String.valueOf(answer.getSelectedOption()));

            return ps.executeUpdate() > 0;
        }
    }
}