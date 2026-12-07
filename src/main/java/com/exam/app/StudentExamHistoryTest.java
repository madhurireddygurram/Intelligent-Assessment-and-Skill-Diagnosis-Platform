
package com.exam.app;

import com.exam.dao.ExamAttemptDAO;
import com.exam.model.ExamAttempt;

import java.util.List;

public class StudentExamHistoryTest {

    public void showHistory(int studentId) {

        try {
            ExamAttemptDAO dao = new ExamAttemptDAO();

            List<ExamAttempt> attempts =
                    dao.getAttemptsByStudentId(studentId);

            System.out.println("\nSTUDENT EXAM HISTORY");
            System.out.println("----------------------------");

            if (attempts.isEmpty()) {
                System.out.println("No exam history found.");
            } else {
                for (ExamAttempt attempt : attempts) {
                    System.out.println(attempt);
                    System.out.println("----------------------------");
                }
            }

        } catch (Exception e) {
            System.out.println("History Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new StudentExamHistoryTest().showHistory(1);
    }
}
