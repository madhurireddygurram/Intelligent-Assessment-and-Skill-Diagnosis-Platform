
package com.exam.app;

import com.exam.dao.StudentDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Exam;

import java.util.List;
import java.util.Scanner;

public class AdminDashboard {

    public static void main(String[] args) {

        StudentDAO studentDAO = new StudentDAO();
        ExamDAO examDAO = new ExamDAO();

        try (Scanner sc = new Scanner(System.in)) {

            while (true) {

                System.out.println("\n========== ADMIN DASHBOARD ==========");
                System.out.println("1. View Total Students");
                System.out.println("2. View All Students");
                System.out.println("3. View Total Exams");
                System.out.println("4. View All Exams");
                System.out.println("5. Create New Exam");
                System.out.println("6. View All Student Results");
                System.out.println("7. View Exam Performance Summary");
                System.out.println("8. Exit");

                System.out.print("Enter your choice: ");

                if (!sc.hasNextInt()) {
                    System.out.println("Please enter a valid number.");
                    sc.nextLine();
                    continue;
                }

                int choice = sc.nextInt();
                sc.nextLine();

                try {

                    switch (choice) {

                        case 1:
                            System.out.println("Total Students: "
                                    + studentDAO.getAllStudents().size());
                            break;

                        case 2:
                            System.out.println("\n========== ALL STUDENTS ==========");

                            studentDAO.getAllStudents().forEach(student ->
                                    System.out.println(
                                            "ID: " + student.getStudentId()
                                            + " | Name: " + student.getName()
                                            + " | Email: " + student.getEmail()
                                    )
                            );
                            break;

                        case 3:
                            System.out.println("Total Exams: "
                                    + examDAO.getAllExams().size());
                            break;

                        case 4:
                            System.out.println("\n========== ALL EXAMS ==========");

                            List<Exam> exams = examDAO.getAllExams();

                            for (Exam exam : exams) {
                                System.out.println(
                                        "ID: " + exam.getExamId()
                                        + " | Name: " + exam.getExamName()
                                        + " | Total Marks: " + exam.getTotalMarks()
                                );
                            }
                            break;

                        case 5:
                            System.out.print("Enter Exam Name: ");
                            String name = sc.nextLine();

                            System.out.print("Enter Description: ");
                            String description = sc.nextLine();

                            System.out.print("Enter Duration (minutes): ");

                            if (!sc.hasNextInt()) {
                                System.out.println("Invalid duration.");
                                sc.nextLine();
                                break;
                            }

                            int duration = sc.nextInt();

                            System.out.print("Enter Total Marks: ");

                            if (!sc.hasNextInt()) {
                                System.out.println("Invalid marks.");
                                sc.nextLine();
                                break;
                            }

                            int marks = sc.nextInt();
                            sc.nextLine();

                            if (name.isBlank() || duration <= 0 || marks <= 0) {
                                System.out.println("Please enter valid exam details.");
                                break;
                            }

                            Exam exam = new Exam(
                                    0, name, description, duration, marks
                            );

                            if (examDAO.createExam(exam)) {
                                System.out.println("Exam created successfully!");
                            } else {
                                System.out.println("Exam creation failed.");
                            }
                            break;

                        case 6:
                            AdminResultsReport.main(new String[]{});
                            break;

                        case 7:
                            AdminExamPerformanceReport.main(new String[]{});
                            break;

                        case 8:
                            System.out.println("Exiting Admin Dashboard...");
                            return;

                        default:
                            System.out.println("Invalid choice. Try again.");
                    }

                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}
