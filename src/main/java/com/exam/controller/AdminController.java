
package com.exam.controller;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.exam.dto.AdminRegisterRequest;
import com.exam.dto.AdminLoginRequest;
import com.exam.dto.AdminResponse;

import com.exam.model.Admin;
import com.exam.service.AdminService;
import com.exam.security.AppUserPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService = new AdminService();

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    // 1. Register admin - restricted to authenticated admins
    @PostMapping("/register")
    public ResponseEntity<?> registerAdmin(
            @Valid @RequestBody AdminRegisterRequest request)
            throws SQLException {

        String trimmedName = request.name().trim();
        String trimmedEmail = request.email().trim();

        Admin admin = new Admin(
                0,
                trimmedName,
                trimmedEmail,
                request.password()
        );

        boolean registered = adminService.registerAdmin(admin);

        if (!registered) {
            if (adminService.emailExists(trimmedEmail)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("This email is already registered. Please sign in or use another email.");
            }

            return ResponseEntity.badRequest()
                    .body("Please check your registration details. Password must be at least 6 characters.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(admin));
    }

    // 2. Admin Login
    @PostMapping("/login")
    public ResponseEntity<?> loginAdmin(
            @Valid @RequestBody AdminLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse)
            throws SQLException {

        String trimmedEmail = request.email().trim();

        Admin admin = adminService.loginAdmin(
                trimmedEmail,
                request.password()
        );

        if (admin == null) {
            if (!adminService.emailExists(trimmedEmail)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("No account found with this email. Please register first.");
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Incorrect password. Please try again.");
        }

        // Prevent session fixation when an existing session is present.
        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }

        AppUserPrincipal principal = new AppUserPrincipal(
                admin.getAdminId(),
                admin.getName(),
                admin.getEmail(),
                "ADMIN"
        );

        Authentication authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        principal,
                        null,
                        principal.getAuthorities()
                );

        SecurityContext context =
                SecurityContextHolder.createEmptyContext();

        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        // Explicitly save authentication in the HTTP session.
        securityContextRepository.saveContext(
                context,
                httpRequest,
                httpResponse
        );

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
