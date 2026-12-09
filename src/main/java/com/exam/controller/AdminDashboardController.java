
package com.exam.controller;

import com.exam.dao.StudentDAO;
import com.exam.dao.ExamDAO;
import com.exam.dao.ExamAttemptDAO;

import com.exam.dto.AdminDashboardResponse;

import com.exam.model.ExamAttempt;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final StudentDAO studentDAO = new StudentDAO();
    private final ExamDAO examDAO = new ExamDAO();
    private final ExamAttemptDAO attemptDAO = new ExamAttemptDAO();

    @GetMapping("/summary")
    public ResponseEntity<AdminDashboardResponse> getDashboardSummary()
            throws SQLException {

        int totalStudents = studentDAO.getAllStudents().size();

        int totalExams = examDAO.getAllExams().size();

        List<ExamAttempt> attempts = attemptDAO.getAllAttempts();

        int totalAttempts = attempts.size();
        int submittedAttempts = 0;
        int inProgressAttempts = 0;

        for (ExamAttempt attempt : attempts) {

            if ("SUBMITTED".equalsIgnoreCase(attempt.getStatus())) {
                submittedAttempts++;
            }

            if ("IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
                inProgressAttempts++;
            }
        }

        AdminDashboardResponse response =
                new AdminDashboardResponse(
                        totalStudents,
                        totalExams,
                        totalAttempts,
                        submittedAttempts,
                        inProgressAttempts
                );

        return ResponseEntity.ok(response);
    }
}
