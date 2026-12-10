package com.exam.service;

import com.exam.dao.AdminDAO;
import com.exam.model.Admin;

import java.sql.SQLException;

public class AdminService {

    private AdminDAO adminDAO = new AdminDAO();

    // 1. Register an admin
    public boolean registerAdmin(Admin admin) throws SQLException {

        if (admin.getName() == null || admin.getName().trim().isEmpty()) {
            System.out.println("Admin name cannot be empty.");
            return false;
        }

        if (admin.getEmail() == null ||
                !admin.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            System.out.println("Enter a valid email address.");
            return false;
        }

        if (admin.getPassword() == null ||
                admin.getPassword().length() < 6) {
            System.out.println("Password must contain at least 6 characters.");
            return false;
        }

        if (adminDAO.emailExists(admin.getEmail())) {
            System.out.println("Admin email is already registered.");
            return false;
        }

        return adminDAO.registerAdmin(admin);
    }

    // 2. Login an admin
    public Admin loginAdmin(String email, String password)
            throws SQLException {

        if (email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            System.out.println("Email and password are required.");
            return null;
        }

        return adminDAO.loginAdmin(email, password);
    }

    // Check whether admin email already exists
    public boolean emailExists(String email) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return adminDAO.emailExists(email.trim());
    }
}