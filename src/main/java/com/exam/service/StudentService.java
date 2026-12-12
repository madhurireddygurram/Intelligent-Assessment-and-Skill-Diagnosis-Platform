
package com.exam.service;

import com.exam.dao.StudentDAO;
import com.exam.model.Student;
import com.exam.security.PasswordUtil;

import java.sql.SQLException;
import java.util.List;

public class StudentService {

    private StudentDAO studentDAO = new StudentDAO();

    // Register a student with a securely hashed password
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

        // Convert the original password into a BCrypt hash.
        String hashedPassword =
                PasswordUtil.hashPassword(student.getPassword());

        student.setPassword(hashedPassword);

        return studentDAO.registerStudent(student);
    }

    // Login a student using secure password verification
    public Student loginStudent(String email, String password)
            throws SQLException {

        if (email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            return null;
        }

        // Find the student using email.
        Student student =
                studentDAO.findStudentByEmail(email.trim());

        if (student == null) {
            return null;
        }

        String storedPassword = student.getPassword();

        boolean passwordMatches;

        // Check whether the stored password is already a BCrypt hash.
        if (isBCryptHash(storedPassword)) {

            passwordMatches =
                    PasswordUtil.verifyPassword(password, storedPassword);

        } else {

            // Support existing accounts with old plain-text passwords.
            passwordMatches = password.equals(storedPassword);

            // Upgrade the old password after successful verification.
            if (passwordMatches) {

                String newHash =
                        PasswordUtil.hashPassword(password);

                boolean updated = studentDAO.updatePassword(
                        student.getStudentId(),
                        newHash
                );

                if (!updated) {
                    throw new SQLException(
                            "Unable to upgrade the student's password."
                    );
                }
            }
        }

        if (!passwordMatches) {
            return null;
        }

        // Never return the stored password or hash to the frontend.
        student.setPassword("");

        return student;
    }

    // Identify BCrypt password hashes
    private boolean isBCryptHash(String password) {

        return password != null &&
                (password.startsWith("$2a$") ||
                 password.startsWith("$2b$") ||
                 password.startsWith("$2y$"));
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
