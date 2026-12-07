package com.exam.app;

import com.exam.model.Student;
import com.exam.service.StudentService;

import java.sql.SQLException;

public class StudentLoginTest {

    public static void main(String[] args) {

        StudentService studentService = new StudentService();

        String email = "teststudent01@gmail.com";
        String password = "test123";

        try {
            Student student = studentService.loginStudent(email, password);

            if (student != null) {
                System.out.println("Login Successful!");
                System.out.println("----------------------");
                System.out.println("Welcome, " + student.getName());
                System.out.println("Student ID: " + student.getStudentId());
                System.out.println("Email: " + student.getEmail());

            } else {
                System.out.println("Invalid Email or Password!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error!");
            e.printStackTrace();
        }
    }
}