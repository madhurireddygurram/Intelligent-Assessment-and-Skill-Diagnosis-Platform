package com.exam.app;

import com.exam.model.Exam;
import com.exam.service.ExamService;

import java.sql.SQLException;

public class ExamCreationTest {

    public static void main(String[] args) {

        ExamService examService = new ExamService();

        Exam exam = new Exam(
                0,
                "Java Programming Test",
                "Basic Java and OOP concepts",
                30,
                20
        );

        try {
            boolean created = examService.createExam(exam);

            if (created) {
                System.out.println("Exam Created Successfully!");
                System.out.println("Exam ID: " + exam.getExamId());
            } else {
                System.out.println("Exam Creation Failed!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error!");
            e.printStackTrace();
        }
    }
}