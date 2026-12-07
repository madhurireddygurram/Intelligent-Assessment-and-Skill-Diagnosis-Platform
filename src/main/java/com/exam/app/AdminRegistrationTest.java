package com.exam.app;

import com.exam.model.Admin;
import com.exam.service.AdminService;

import java.sql.SQLException;

public class AdminRegistrationTest {

    public static void main(String[] args) {

        AdminService adminService = new AdminService();

        Admin admin = new Admin(
                0,
                "System Admin",
                "admin@gmail.com",
                "admin123"
        );

        try {
            boolean registered = adminService.registerAdmin(admin);

            if (registered) {
                System.out.println("Admin Registered Successfully!");
                System.out.println("Generated Admin ID: " + admin.getAdminId());
            } else {
                System.out.println("Admin Registration Failed!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error!");
            e.printStackTrace();
        }
    }
}