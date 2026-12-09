
package com.exam.controller;

import com.exam.dto.StudentRegisterRequest;
import com.exam.dto.StudentLoginRequest;
import com.exam.dto.StudentResponse;

import com.exam.model.Student;
import com.exam.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService = new StudentService();

    // 1. Register Student
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(
            @Valid @RequestBody StudentRegisterRequest request)
            throws SQLException {

        Student student = new Student(
                0,
                request.name(),
                request.email(),
                request.password()
        );

        boolean registered = studentService.registerStudent(student);

        if (!registered) {
            return ResponseEntity.badRequest()
                    .body("Registration failed. Email may already exist or details are invalid.");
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
            @Valid @RequestBody StudentLoginRequest request)
            throws SQLException {

        Student student = studentService.loginStudent(
                request.email(),
                request.password()
        );

        if (student == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password.");
        }

        StudentResponse response = new StudentResponse(
                student.getStudentId(),
                student.getName(),
                student.getEmail()
        );

        return ResponseEntity.ok(response);
    }

    // 3. Get All Students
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

    // 4. Get Student By ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(
            @PathVariable("id") int id) throws SQLException {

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
