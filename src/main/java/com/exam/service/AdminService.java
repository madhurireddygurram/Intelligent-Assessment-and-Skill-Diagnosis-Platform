
package com.exam.service;

import com.exam.dao.AdminDAO;
import com.exam.model.Admin;
import com.exam.security.PasswordUtil;

import java.sql.SQLException;

public class AdminService {

    private AdminDAO adminDAO = new AdminDAO();

    // 1. Register an admin with a securely hashed password
    public boolean registerAdmin(Admin admin) throws SQLException {

        if (admin.getName() == null ||
                admin.getName().trim().isEmpty()) {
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

        // Convert the original password into a BCrypt hash.
        String hashedPassword =
                PasswordUtil.hashPassword(admin.getPassword());

        admin.setPassword(hashedPassword);

        return adminDAO.registerAdmin(admin);
    }

    // 2. Login an admin using secure password verification
    public Admin loginAdmin(String email, String password)
            throws SQLException {

        if (email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {
            System.out.println("Email and password are required.");
            return null;
        }

        // Find the admin using email.
        Admin admin = adminDAO.findAdminByEmail(email.trim());

        if (admin == null) {
            return null;
        }

        String storedPassword = admin.getPassword();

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

                boolean updated = adminDAO.updatePassword(
                        admin.getAdminId(),
                        newHash
                );

                if (!updated) {
                    throw new SQLException(
                            "Unable to upgrade the admin's password."
                    );
                }
            }
        }

        if (!passwordMatches) {
            return null;
        }

        // Never return the stored password or hash to the frontend.
        admin.setPassword("");

        return admin;
    }

    // Identify BCrypt password hashes
    private boolean isBCryptHash(String password) {

        return password != null &&
                (password.startsWith("$2a$") ||
                 password.startsWith("$2b$") ||
                 password.startsWith("$2y$"));
    }

    // Check whether admin email already exists
    public boolean emailExists(String email) throws SQLException {

        if (email == null || email.trim().isEmpty()) {
            return false;
        }

        return adminDAO.emailExists(email.trim());
    }
}
