package com.exam.app;

import com.exam.model.Admin;
import com.exam.service.AdminService;

import java.sql.SQLException;

public class AdminLoginTest {

    public static void main(String[] args) {

        AdminService adminService = new AdminService();

        String email = "admin@gmail.com";
        String password = "admin123";

        try {
            Admin admin = adminService.loginAdmin(email, password);

            if (admin != null) {

                System.out.println("Admin Login Successful!");
                System.out.println("--------------------------");
                System.out.println("Welcome, " + admin.getName());
                System.out.println("Admin ID: " + admin.getAdminId());
                System.out.println("Email: " + admin.getEmail());

            } else {
                System.out.println("Invalid Admin Email or Password!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error!");
            e.printStackTrace();
        }
    }
}