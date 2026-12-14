
package com.exam.controller;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.StudentDAO;
import com.exam.dao.ExamDAO;
import com.exam.dao.TopicAnalyticsDAO;

import com.exam.dto.AdminResultResponse;
import com.exam.dto.ExamPerformanceResponse;
import com.exam.dto.TopicPerformanceResponse;

import com.exam.model.ExamAttempt;
import com.exam.model.Student;
import com.exam.model.Exam;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final ExamDAO examDAO = new ExamDAO();
    private final TopicAnalyticsDAO topicAnalyticsDAO =
            new TopicAnalyticsDAO();

    // 1. View all student results
    @GetMapping("/results")
    public ResponseEntity<List<AdminResultResponse>> getAllResults()
            throws SQLException {

        List<ExamAttempt> attempts = attemptDAO.getAllAttempts();

        List<AdminResultResponse> results = new ArrayList<>();

        for (ExamAttempt attempt : attempts) {

            Student student =
                    studentDAO.getStudentById(attempt.getStudentId());

            Exam exam =
                    examDAO.getExamById(attempt.getExamId());

            String studentName =
                    student == null ? "Unknown" : student.getName();

            String studentEmail =
                    student == null ? "Unknown" : student.getEmail();

            String examName =
                    exam == null ? "Unknown" : exam.getExamName();

            int totalMarks =
                    exam == null ? 0 : exam.getTotalMarks();

            Double percentage = null;

            String result = "ABANDONED".equalsIgnoreCase(attempt.getStatus())
                    ? "ABANDONED"
                    : "IN_PROGRESS";

            if ("SUBMITTED".equalsIgnoreCase(attempt.getStatus())) {

                result = "PENDING";

                if (totalMarks > 0) {

                    percentage =
                            attempt.getScore() * 100.0 / totalMarks;

                    result = percentage >= 40 ? "PASS" : "FAIL";
                }
            }

            results.add(new AdminResultResponse(
                    attempt.getAttemptId(),
                    attempt.getStudentId(),
                    studentName,
                    studentEmail,
                    attempt.getExamId(),
                    examName,
                    attempt.getScore(),
                    totalMarks,
                    percentage,
                    attempt.getStatus(),
                    result
            ));
        }

        return ResponseEntity.ok(results);
    }

    // 2. View performance summary of all examinations
    @GetMapping("/performance")
    public ResponseEntity<List<ExamPerformanceResponse>>
    getExamPerformance() throws SQLException {

        List<Exam> exams = examDAO.getAllExams();

        List<ExamAttempt> attempts = attemptDAO.getAllAttempts();

        List<ExamPerformanceResponse> summaries = new ArrayList<>();

        for (Exam exam : exams) {

            int totalAttempts = 0;
            int totalScore = 0;
            int highestScore = 0;
            int passedStudents = 0;

            for (ExamAttempt attempt : attempts) {

                if (attempt.getExamId() == exam.getExamId()
                        && "SUBMITTED".equalsIgnoreCase(attempt.getStatus())) {

                    totalAttempts++;

                    int score = attempt.getScore();

                    totalScore += score;

                    if (score > highestScore) {
                        highestScore = score;
                    }

                    if (score >= exam.getTotalMarks() * 0.40) {
                        passedStudents++;
                    }
                }
            }

            double averageScore = totalAttempts > 0
                    ? (double) totalScore / totalAttempts
                    : 0;

            int failedStudents = totalAttempts - passedStudents;

            summaries.add(new ExamPerformanceResponse(
                    exam.getExamId(),
                    exam.getExamName(),
                    exam.getTotalMarks(),
                    totalAttempts,
                    averageScore,
                    highestScore,
                    passedStudents,
                    failedStudents
            ));
        }

        return ResponseEntity.ok(summaries);
    }

    // 3. View topic-wise performance across submitted attempts
    @GetMapping("/topics")
    public ResponseEntity<List<TopicPerformanceResponse>>
    getTopicPerformance() throws SQLException {

        List<TopicPerformanceResponse> performance =
                topicAnalyticsDAO.getAdminTopicPerformance();

        return ResponseEntity.ok(performance);
    }
}
