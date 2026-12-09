
package com.exam.controller;

import jakarta.validation.Valid;

import com.exam.dto.AdminRegisterRequest;
import com.exam.dto.AdminLoginRequest;
import com.exam.dto.AdminResponse;

import com.exam.model.Admin;
import com.exam.service.AdminService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService = new AdminService();

    // 1. Register admin
    @PostMapping("/register")
    public ResponseEntity<?> registerAdmin(
            @Valid @RequestBody AdminRegisterRequest request)
            throws SQLException {

        Admin admin = new Admin(
                0,
                request.name(),
                request.email(),
                request.password()
        );

        boolean registered = adminService.registerAdmin(admin);

        if (!registered) {
            return ResponseEntity.badRequest()
                    .body("Admin registration failed. Check the details or email.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(admin));
    }

    // 2. Admin login
    @PostMapping("/login")
    public ResponseEntity<?> loginAdmin(
            @Valid @RequestBody AdminLoginRequest request)
            throws SQLException {

        Admin admin = adminService.loginAdmin(
                request.email(),
                request.password()
        );

        if (admin == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password.");
        }

        return ResponseEntity.ok(toResponse(admin));
    }

    // Convert Admin to Response DTO
    private AdminResponse toResponse(Admin admin) {

        return new AdminResponse(
                admin.getAdminId(),
                admin.getName(),
                admin.getEmail()
        );
    }
}
