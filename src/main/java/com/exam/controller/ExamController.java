
package com.exam.controller;

import jakarta.validation.Valid;

import com.exam.dto.ExamCreateRequest;
import com.exam.dto.ExamResponse;
import com.exam.model.Exam;
import com.exam.service.ExamService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService = new ExamService();

    // 1. Create Exam
    @PostMapping
    public ResponseEntity<?> createExam(
            @Valid @RequestBody ExamCreateRequest request)
            throws SQLException {

        Exam exam = new Exam(
                0,
                request.examName(),
                request.description(),
                request.durationMinutes(),
                request.totalMarks()
        );

        boolean created = examService.createExam(exam);

        if (!created) {
            return ResponseEntity.badRequest()
                    .body("Exam creation failed. Check the details.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(exam));
    }

    // 2. Get All Exams
    @GetMapping
    public ResponseEntity<List<ExamResponse>> getAllExams()
            throws SQLException {

        List<ExamResponse> exams = examService.getAllExams()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(exams);
    }

    // 3. Get Exam By ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getExamById(
            @PathVariable("id") int id)
            throws SQLException {

        Exam exam = examService.getExamById(id);

        if (exam == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Exam not found.");
        }

        return ResponseEntity.ok(toResponse(exam));
    }

    // Convert Exam to Response DTO
    private ExamResponse toResponse(Exam exam) {

        return new ExamResponse(
                exam.getExamId(),
                exam.getExamName(),
                exam.getDescription(),
                exam.getDurationMinutes(),
                exam.getTotalMarks()
        );
    }
}
