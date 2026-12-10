
package com.exam.controller;

import jakarta.validation.Valid;

import com.exam.dto.ExamCreateRequest;
import com.exam.dto.ExamResponse;
import com.exam.dto.ExamScheduleRequest;
import com.exam.model.Exam;
import com.exam.service.ExamService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService = new ExamService();

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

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

    // 2. Get All Active Exams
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

    // 4. Update or remove exam schedule
    @PutMapping("/{id}/schedule")
    public ResponseEntity<?> updateExamSchedule(
            @PathVariable("id") int id,
            @Valid @RequestBody ExamScheduleRequest request)
            throws SQLException {

        boolean updated = examService.updateExamSchedule(
                id,
                request.startTime(),
                request.endTime()
        );

        if (!updated) {
            return ResponseEntity.badRequest()
                    .body("Schedule update failed. Check the exam ID and dates. " +
                          "Both dates must be provided together, and end time " +
                          "must be after start time.");
        }

        Exam updatedExam = examService.getExamById(id);

        return ResponseEntity.ok(toResponse(updatedExam));
    }

    // Convert Exam to Response DTO
    private ExamResponse toResponse(Exam exam) {

        return new ExamResponse(
                exam.getExamId(),
                exam.getExamName(),
                exam.getDescription(),
                exam.getDurationMinutes(),
                exam.getTotalMarks(),
                exam.getStartTime(),
                exam.getEndTime(),
                getAvailabilityStatus(exam)
        );
    }

    // Determine exam availability using Indian Standard Time
    private String getAvailabilityStatus(Exam exam) {

        if (exam.getStartTime() == null &&
                exam.getEndTime() == null) {
            return "ALWAYS_AVAILABLE";
        }

        if (exam.getStartTime() == null ||
                exam.getEndTime() == null) {
            return "INVALID_SCHEDULE";
        }

        LocalDateTime now = LocalDateTime.now(INDIA_ZONE);

        if (now.isBefore(exam.getStartTime())) {
            return "UPCOMING";
        }

        if (now.isAfter(exam.getEndTime())) {
            return "EXPIRED";
        }

        return "AVAILABLE";
    }
}
