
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

    private static final String TOPIC_EXPRESSION =
            "COALESCE(NULLIF(TRIM(q.topic), ''), 'Uncategorized')";

    private static final String QUESTION_JOIN =
            "JOIN questions q ON q.exam_id = ea.exam_id " +
            "AND ( " +
            "    NOT EXISTS ( " +
            "        SELECT 1 FROM attempt_questions aqx " +
            "        WHERE aqx.attempt_id = ea.attempt_id " +
            "    ) " +
            "    OR EXISTS ( " +
            "        SELECT 1 FROM attempt_questions aq " +
            "        WHERE aq.attempt_id = ea.attempt_id " +
            "        AND aq.question_id = q.question_id " +
            "    ) " +
            ") ";

    public List<TopicPerformanceResponse> getAdminTopicPerformance()
            throws SQLException {

        String sql = buildPerformanceQuery(
                "WHERE ea.status = 'SUBMITTED' "
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return readPerformance(rs);
        }
    }

    public List<TopicPerformanceResponse> getStudentTopicPerformance(
            int studentId) throws SQLException {

        String sql = buildPerformanceQuery(
                "WHERE ea.status = 'SUBMITTED' " +
                "AND ea.student_id = ? "
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return readPerformance(rs);
            }
        }
    }

    // Performance for one student in one particular exam.
    // Used by adaptive question selection.
    public List<TopicPerformanceResponse> getStudentTopicPerformanceForExam(
            int studentId,
            int examId) throws SQLException {

        String sql = buildPerformanceQuery(
                "WHERE ea.status = 'SUBMITTED' " +
                "AND ea.student_id = ? " +
                "AND ea.exam_id = ? "
        );

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, examId);

            try (ResultSet rs = ps.executeQuery()) {
                return readPerformance(rs);
            }
        }
    }

    private String buildPerformanceQuery(String whereClause) {

        return
                "SELECT " +
                TOPIC_EXPRESSION + " AS topic, " +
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

                QUESTION_JOIN +

                "LEFT JOIN student_answers sa " +
                "ON sa.attempt_id = ea.attempt_id " +
                "AND sa.question_id = q.question_id " +

                whereClause +

                "GROUP BY " + TOPIC_EXPRESSION + " " +
                "ORDER BY accuracy DESC, topic ASC";
    }

    private List<TopicPerformanceResponse> readPerformance(
            ResultSet rs) throws SQLException {

        List<TopicPerformanceResponse> performance = new ArrayList<>();

        while (rs.next()) {
            performance.add(mapTopicPerformance(rs));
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
