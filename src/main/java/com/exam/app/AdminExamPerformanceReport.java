
package com.exam.app;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;

import java.util.List;

public class AdminExamPerformanceReport {

    public static void main(String[] args) {

        ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
        ExamDAO examDAO = new ExamDAO();

        try {
            List<Exam> exams = examDAO.getAllExams();
            List<ExamAttempt> attempts = attemptDAO.getAllAttempts();

            System.out.println("\n========== EXAM PERFORMANCE SUMMARY ==========");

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
                        ? (double) totalScore / totalAttempts : 0;

                System.out.println("\nExam: " + exam.getExamName());
                System.out.println("Total Marks: " + exam.getTotalMarks());
                System.out.println("Total Attempts: " + totalAttempts);
                System.out.printf("Average Score: %.2f%n", averageScore);
                System.out.println("Highest Score: " + highestScore);
                System.out.println("Passed Students: " + passedStudents);
                System.out.println("Failed Students: "
                        + (totalAttempts - passedStudents));
            }

        } catch (Exception e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
}
