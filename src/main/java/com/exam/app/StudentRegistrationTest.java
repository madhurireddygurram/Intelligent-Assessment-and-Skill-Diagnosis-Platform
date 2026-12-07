
package com.exam.app;

import com.exam.model.Student;
import com.exam.service.StudentService;

import java.sql.SQLException;

public class StudentRegistrationTest {

    public static void main(String[] args) {

        StudentService studentService = new StudentService();

        Student student = new Student(
                0,
                "Test Student",
                "teststudent01@gmail.com",
                "test123"
        );

        try {

            boolean registered =
                    studentService.registerStudent(student);

            if (registered) {

                System.out.println(
                        "Student Registered Successfully!");

                System.out.println(
                        "Generated Student ID: "
                        + student.getStudentId());

            } else {

                System.out.println(
                        "Student Registration Failed!");
            }

        } catch (SQLException e) {

            System.out.println(
                    "Database Error: " + e.getMessage());
        }
    }
}
