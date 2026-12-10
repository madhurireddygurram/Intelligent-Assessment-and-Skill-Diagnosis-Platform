
package com.exam.controller;

import com.exam.dto.ExamAttemptResponse;
import com.exam.dto.StartExamRequest;
import com.exam.dto.StudentAnswerRequest;
import com.exam.model.ExamAttempt;
import com.exam.model.StudentAnswer;
import com.exam.service.ExamAttemptService;
import com.exam.service.ExamResultService;
import com.exam.service.StudentExamService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class ExamAttemptController {

    private final ExamAttemptService attemptService =
            new ExamAttemptService();

    private final StudentExamService studentExamService =
            new StudentExamService();

    private final ExamResultService resultService =
            new ExamResultService();

    // 1. Start an examination
    @PostMapping("/start")
    public ResponseEntity<?> startExam(
            @RequestBody StartExamRequest request) throws SQLException {

        int attemptId = attemptService.startExam(
                request.studentId(),
                request.examId()
        );

        if (attemptId == -2) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("This exam is currently unavailable. Please check its scheduled start and end times.");
        }

        if (attemptId <= 0) {
            return ResponseEntity.badRequest()
                    .body("Unable to start examination. Check student ID and exam ID.");
        }

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(attempt));
    }

    // 2. Get a particular examination attempt
    @GetMapping("/{attemptId}")
    public ResponseEntity<?> getAttempt(
            @PathVariable int attemptId) throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(attempt));
    }

    // 3. Get questions for an examination attempt
    @GetMapping("/{attemptId}/questions")
    public ResponseEntity<?> getAttemptQuestions(
            @PathVariable int attemptId) throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                studentExamService.getExamQuestions(
                        attempt.getExamId()
                )
        );
    }

    // 4. Save a student's answer
    @PostMapping("/answers")
    public ResponseEntity<?> submitAnswer(
            @RequestBody StudentAnswerRequest request)
            throws SQLException {

        if (request.selectedOption() == null ||
                request.selectedOption().trim().length() != 1) {

            return ResponseEntity.badRequest()
                    .body("Please select a valid answer.");
        }

        char selectedOption = Character.toUpperCase(
                request.selectedOption().trim().charAt(0)
        );

        StudentAnswer answer = new StudentAnswer(
                0,
                request.attemptId(),
                request.questionId(),
                selectedOption,
                false
        );

        boolean saved =
                studentExamService.submitAnswer(answer);

        if (!saved) {
            return ResponseEntity.badRequest()
                    .body("Unable to save answer. The attempt may be inactive or the selected answer may be invalid.");
        }

        return ResponseEntity.ok(
                Map.of("message", "Answer saved successfully.")
        );
    }

    // 5. Get remaining examination time
    @GetMapping("/{attemptId}/time")
    public ResponseEntity<?> getRemainingTime(
            @PathVariable int attemptId) throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        long remainingSeconds =
                attemptService.getRemainingSeconds(attemptId);

        return ResponseEntity.ok(
                Map.of("remainingSeconds", remainingSeconds)
        );
    }

    // 6. Submit an examination
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<?> submitExam(
            @PathVariable int attemptId) throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This examination has already been submitted.");
        }

        int score = resultService.evaluateExam(attemptId);

        return ResponseEntity.ok(
                Map.of(
                        "attemptId", attemptId,
                        "score", score,
                        "status", "SUBMITTED"
                )
        );
    }

    // 7. Get all examination attempts of a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getStudentAttempts(
            @PathVariable int studentId) throws SQLException {

        List<ExamAttempt> attempts =
                attemptService.getAttemptsByStudentId(studentId);

        List<ExamAttemptResponse> responses =
                new ArrayList<>();

        for (ExamAttempt attempt : attempts) {
            responses.add(toResponse(attempt));
        }

        return ResponseEntity.ok(responses);
    }

    // Convert ExamAttempt model into API response
    private ExamAttemptResponse toResponse(ExamAttempt attempt)
            throws SQLException {

        long remainingSeconds =
                attemptService.getRemainingSeconds(
                        attempt.getAttemptId()
                );

        return new ExamAttemptResponse(
                attempt.getAttemptId(),
                attempt.getStudentId(),
                attempt.getExamId(),
                attempt.getStartedAt() == null
                        ? null
                        : attempt.getStartedAt().toString(),
                attempt.getStatus(),
                remainingSeconds
        );
    }
}
