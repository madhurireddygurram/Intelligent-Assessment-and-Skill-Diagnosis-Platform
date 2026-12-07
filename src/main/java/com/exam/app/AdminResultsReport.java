
package com.exam.app;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.StudentDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.ExamAttempt;
import com.exam.model.Student;
import com.exam.model.Exam;

import java.util.List;

public class AdminResultsReport {

    public static void main(String[] args) {

        try {
            ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
            StudentDAO studentDAO = new StudentDAO();
            ExamDAO examDAO = new ExamDAO();

            List<ExamAttempt> attempts = attemptDAO.getAllAttempts();

            System.out.println("\n========== ADMIN RESULTS REPORT ==========");

            if (attempts.isEmpty()) {
                System.out.println("No examination attempts found.");
                return;
            }

            for (ExamAttempt attempt : attempts) {

                Student student = studentDAO.getStudentById(
                        attempt.getStudentId());

                Exam exam = examDAO.getExamById(
                        attempt.getExamId());

                System.out.println("\nAttempt ID: " + attempt.getAttemptId());

                System.out.println("Student: " +
                        (student == null ? "Unknown" : student.getName()));

                System.out.println("Exam: " +
                        (exam == null ? "Unknown" : exam.getExamName()));

                System.out.println("Score: " + attempt.getScore());

                System.out.println("Status: " + attempt.getStatus());

                if ("SUBMITTED".equalsIgnoreCase(attempt.getStatus())
                        && exam != null && exam.getTotalMarks() > 0) {

                    double percentage =
                            attempt.getScore() * 100.0 / exam.getTotalMarks();

                    System.out.printf("Percentage: %.2f%%%n", percentage);

                    System.out.println("Result: " +
                            (percentage >= 40 ? "PASS" : "FAIL"));
                }

                System.out.println("------------------------------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
