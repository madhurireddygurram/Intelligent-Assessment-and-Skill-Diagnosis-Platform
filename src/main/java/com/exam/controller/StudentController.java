
package com.exam.controller;

import com.exam.dto.StudentRegisterRequest;
import com.exam.dto.StudentLoginRequest;
import com.exam.dto.StudentResponse;
import com.exam.model.Student;
import com.exam.service.StudentService;
import com.exam.security.AppUserPrincipal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService = new StudentService();

    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    // 1. Register Student
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(
            @Valid @RequestBody StudentRegisterRequest request)
            throws SQLException {

        String trimmedName = request.name().trim();
        String trimmedEmail = request.email().trim();

        Student student = new Student(
                0,
                trimmedName,
                trimmedEmail,
                request.password()
        );

        boolean registered = studentService.registerStudent(student);

        if (!registered) {
            if (studentService.emailExists(trimmedEmail)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("This email is already registered. Please sign in or use another email.");
            }

            return ResponseEntity.badRequest()
                    .body("Please check your registration details. Password must be at least 6 characters.");
        }

        StudentResponse response = new StudentResponse(
                student.getStudentId(),
                student.getName(),
                student.getEmail()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Student Login
    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(
            @Valid @RequestBody StudentLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse)
            throws SQLException {

        String trimmedEmail = request.email().trim();

        Student student = studentService.loginStudent(
                trimmedEmail,
                request.password()
        );

        if (student == null) {
            if (!studentService.emailExists(trimmedEmail)) {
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
                student.getStudentId(),
                student.getName(),
                student.getEmail(),
                "STUDENT"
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

        StudentResponse response = new StudentResponse(
                student.getStudentId(),
                student.getName(),
                student.getEmail()
        );

        return ResponseEntity.ok(response);
    }

    // 3. Get All Students - Admin access only
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents()
            throws SQLException {

        List<StudentResponse> students =
                studentService.getAllStudents()
                        .stream()
                        .map(student -> new StudentResponse(
                                student.getStudentId(),
                                student.getName(),
                                student.getEmail()
                        ))
                        .toList();

        return ResponseEntity.ok(students);
    }

    // 4. Get Student By ID - Own profile or admin access
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(
            @PathVariable("id") int id,
            @org.springframework.security.core.annotation.AuthenticationPrincipal
                    AppUserPrincipal principal)
            throws SQLException {

        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Please log in first.");
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(principal.getRole());
        boolean isOwnProfile = principal.getUserId() == id;

        if (!isAdmin && !isOwnProfile) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You cannot access another student's profile.");
        }

        Student student = studentService.getStudentById(id);

        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Student not found.");
        }

        StudentResponse response = new StudentResponse(
                student.getStudentId(),
                student.getName(),
                student.getEmail()
        );

        return ResponseEntity.ok(response);
    }
}
