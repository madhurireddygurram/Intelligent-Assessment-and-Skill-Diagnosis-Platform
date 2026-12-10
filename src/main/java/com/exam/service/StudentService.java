
package com.exam.service;

import com.exam.dao.StudentDAO;
import com.exam.model.Student;

import java.sql.SQLException;
import java.util.List;

public class StudentService {

    private StudentDAO studentDAO = new StudentDAO();

    // Register a student
    public boolean registerStudent(Student student) throws SQLException {

        if (student.getName() == null ||
                student.getName().trim().isEmpty()) {
            return false;
        }

        if (student.getEmail() == null ||
                !student.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            return false;
        }

        if (student.getPassword() == null ||
                student.getPassword().length() < 6) {
            return false;
        }

        if (studentDAO.emailExists(student.getEmail())) {
            return false;
        }

        return studentDAO.registerStudent(student);
    }

    // Login a student
    public Student loginStudent(String email, String password)
            throws SQLException {

        if (email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            return null;
        }

        return studentDAO.loginStudent(email, password);
    }

    // Check whether student email already exists
    public boolean emailExists(String email) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return studentDAO.emailExists(email.trim());
    }

    // Get all students
    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    // Get student by ID
    public Student getStudentById(int studentId) throws SQLException {

        if (studentId <= 0) {
            return null;
        }

        return studentDAO.getStudentById(studentId);
    }
}
