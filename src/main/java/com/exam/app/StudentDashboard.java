
package com.exam.app;

import com.exam.dao.ExamDAO;
import com.exam.model.Exam;

import java.util.List;
import java.util.Scanner;

public class StudentDashboard {

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            while (true) {

                System.out.println("\n========== STUDENT DASHBOARD ==========");
                System.out.println("1. View Available Exams");
                System.out.println("2. Start Exam");
                System.out.println("3. View Exam History");
                System.out.println("4. View Performance Report");
                System.out.println("5. Logout");

                System.out.print("Enter your choice: ");

                String menuInput = sc.nextLine().trim();
                int choice;

                try {
                    choice = Integer.parseInt(menuInput);
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }

                try {

                    switch (choice) {

                        case 1:
                            ExamDAO examDAO = new ExamDAO();
                            List<Exam> exams = examDAO.getAllExams();

                            System.out.println("\n========== AVAILABLE EXAMS ==========");

                            for (Exam exam : exams) {
                                System.out.println(
                                        "Exam ID: " + exam.getExamId()
                                        + " | Name: " + exam.getExamName()
                                        + " | Duration: " + exam.getDurationMinutes()
                                        + " minutes"
                                        + " | Marks: " + exam.getTotalMarks()
                                );
                            }
                            break;

                        case 2:
                            System.out.print("Enter Student ID: ");
                            int studentId = Integer.parseInt(sc.nextLine().trim());

                            System.out.print("Enter Exam ID: ");
                            int examId = Integer.parseInt(sc.nextLine().trim());

                            StudentExamWorkflowTest workflow =
                                    new StudentExamWorkflowTest();

                            workflow.startStudentExam(studentId, examId, sc);
                            break;

                        case 3:
                            System.out.print("Enter Student ID: ");
                            int historyStudentId =
                                    Integer.parseInt(sc.nextLine().trim());

                            StudentExamHistoryTest history =
                                    new StudentExamHistoryTest();

                            history.showHistory(historyStudentId);
                            break;

                        case 4:
                            System.out.print("Enter Student ID: ");
                            int reportStudentId =
                                    Integer.parseInt(sc.nextLine().trim());

                            StudentPerformanceReport report =
                                    new StudentPerformanceReport();

                            report.showReport(reportStudentId);
                            break;

                        case 5:
                            System.out.println("Logging out...");
                            return;

                        default:
                            System.out.println("Invalid choice. Try again.");
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid numeric ID.");
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }

        }
    }
}
