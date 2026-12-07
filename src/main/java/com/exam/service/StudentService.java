package com.exam.service;

import com.exam.dao.StudentDAO;
import com.exam.model.Student;

import java.sql.SQLException;

public class StudentService {

    private StudentDAO studentDAO = new StudentDAO();

    // 1. Register a student
    public boolean registerStudent(Student student) throws SQLException {

        if (student.getName() == null || student.getName().trim().isEmpty()) {
            System.out.println("Name cannot be empty.");
            return false;
        }

        if (student.getEmail() == null ||
                !student.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            System.out.println("Enter a valid email address.");
            return false;
        }

        if (student.getPassword() == null ||
                student.getPassword().length() < 6) {
            System.out.println("Password must contain at least 6 characters.");
            return false;
        }

        if (studentDAO.emailExists(student.getEmail())) {
            System.out.println("Email is already registered.");
            return false;
        }

        return studentDAO.registerStudent(student);
    }

    // 2. Login a student
    public Student loginStudent(String email, String password)
            throws SQLException {

        if (email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            System.out.println("Email and password are required.");
            return null;
        }

        return studentDAO.loginStudent(email, password);
    }
}