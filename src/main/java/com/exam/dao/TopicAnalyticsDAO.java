
package com.exam.dao;

import com.exam.db.DBConnection;
import com.exam.dto.TopicPerformanceResponse;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TopicAnalyticsDAO {

    public List<TopicPerformanceResponse> getAdminTopicPerformance()
            throws SQLException {

        List<TopicPerformanceResponse> performance = new ArrayList<>();

        String topicExpression =
                "COALESCE(NULLIF(TRIM(q.topic), ''), 'Uncategorized')";

        String sql =
                "SELECT " +
                topicExpression + " AS topic, " +
                "COUNT(*) AS total_questions, " +

                "SUM(CASE WHEN sa.selected_option IS NOT NULL " +
                "THEN 1 ELSE 0 END) AS answered_questions, " +

                "SUM(CASE WHEN sa.is_correct = 1 " +
                "THEN 1 ELSE 0 END) AS correct_answers, " +

                "SUM(CASE WHEN sa.selected_option IS NOT NULL " +
                "AND COALESCE(sa.is_correct, 0) = 0 " +
                "THEN 1 ELSE 0 END) AS incorrect_answers, " +

                "SUM(CASE WHEN sa.selected_option IS NULL " +
                "THEN 1 ELSE 0 END) AS unanswered_questions, " +

                "ROUND(SUM(CASE WHEN sa.is_correct = 1 " +
                "THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS accuracy " +

                "FROM exam_attempts ea " +
                "JOIN questions q ON q.exam_id = ea.exam_id " +

                "LEFT JOIN student_answers sa " +
                "ON sa.attempt_id = ea.attempt_id " +
                "AND sa.question_id = q.question_id " +

                "WHERE ea.status = 'SUBMITTED' " +

                "GROUP BY " + topicExpression + " " +
                "ORDER BY accuracy DESC, topic ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                performance.add(mapTopicPerformance(rs));
            }
        }

        return performance;
    }

    public List<TopicPerformanceResponse> getStudentTopicPerformance(
            int studentId) throws SQLException {

        List<TopicPerformanceResponse> performance = new ArrayList<>();

        String topicExpression =
                "COALESCE(NULLIF(TRIM(q.topic), ''), 'Uncategorized')";

        String sql =
                "SELECT " +
                topicExpression + " AS topic, " +
                "COUNT(*) AS total_questions, " +

                "SUM(CASE WHEN sa.selected_option IS NOT NULL " +
                "THEN 1 ELSE 0 END) AS answered_questions, " +

                "SUM(CASE WHEN sa.is_correct = 1 " +
                "THEN 1 ELSE 0 END) AS correct_answers, " +

                "SUM(CASE WHEN sa.selected_option IS NOT NULL " +
                "AND COALESCE(sa.is_correct, 0) = 0 " +
                "THEN 1 ELSE 0 END) AS incorrect_answers, " +

                "SUM(CASE WHEN sa.selected_option IS NULL " +
                "THEN 1 ELSE 0 END) AS unanswered_questions, " +

                "ROUND(SUM(CASE WHEN sa.is_correct = 1 " +
                "THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS accuracy " +

                "FROM exam_attempts ea " +
                "JOIN questions q ON q.exam_id = ea.exam_id " +

                "LEFT JOIN student_answers sa " +
                "ON sa.attempt_id = ea.attempt_id " +
                "AND sa.question_id = q.question_id " +

                "WHERE ea.status = 'SUBMITTED' " +
                "AND ea.student_id = ? " +

                "GROUP BY " + topicExpression + " " +
                "ORDER BY accuracy DESC, topic ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    performance.add(mapTopicPerformance(rs));
                }
            }
        }

        return performance;
    }

    private TopicPerformanceResponse mapTopicPerformance(ResultSet rs)
            throws SQLException {

        return new TopicPerformanceResponse(
                rs.getString("topic"),
                rs.getLong("total_questions"),
                rs.getLong("answered_questions"),
                rs.getLong("correct_answers"),
                rs.getLong("incorrect_answers"),
                rs.getLong("unanswered_questions"),
                rs.getDouble("accuracy")
        );
    }
}
