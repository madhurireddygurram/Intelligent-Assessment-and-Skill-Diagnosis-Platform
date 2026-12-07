
package com.exam.app;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.ExamAttempt;
import com.exam.model.Exam;

import java.util.List;

public class StudentPerformanceReport {

    public void showReport(int studentId) {

        try {
            ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
            ExamDAO examDAO = new ExamDAO();

            List<ExamAttempt> attempts =
                    attemptDAO.getAttemptsByStudentId(studentId);

            int totalExams = 0;
            int totalMarks = 0;
            int highestScore = 0;
            int passed = 0;
            int failed = 0;

            System.out.println("\nSTUDENT PERFORMANCE REPORT");
            System.out.println("============================");

            for (ExamAttempt attempt : attempts) {

                if (!"SUBMITTED".equalsIgnoreCase(attempt.getStatus())) {
                    continue;
                }

                Exam exam = examDAO.getExamById(attempt.getExamId());

                if (exam == null || exam.getTotalMarks() <= 0) {
                    continue;
                }

                totalExams++;

                int score = attempt.getScore();
                totalMarks += score;

                if (score > highestScore) {
                    highestScore = score;
                }

                double percentage =
                        (score * 100.0) / exam.getTotalMarks();

                if (percentage >= 40) {
                    passed++;
                } else {
                    failed++;
                }
            }

            double average = totalExams == 0
                    ? 0 : (double) totalMarks / totalExams;

            double passPercentage = totalExams == 0
                    ? 0 : (passed * 100.0) / totalExams;

            System.out.println("Student ID: " + studentId);
            System.out.println("Total Exams: " + totalExams);
            System.out.println("Total Marks: " + totalMarks);
            System.out.printf("Average Score: %.2f%n", average);
            System.out.println("Highest Score: " + highestScore);
            System.out.println("Exams Passed: " + passed);
            System.out.println("Exams Failed: " + failed);
            System.out.printf("Pass Percentage: %.2f%%%n", passPercentage);

            System.out.println("============================");

        } catch (Exception e) {
            System.out.println("Report Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new StudentPerformanceReport().showReport(1);
    }
}
