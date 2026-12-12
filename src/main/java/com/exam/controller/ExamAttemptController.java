
package com.exam.controller;

import com.exam.dto.ExamAttemptResponse;
import com.exam.dto.StartExamRequest;
import com.exam.dto.StudentAnswerRequest;
import com.exam.model.ExamAttempt;
import com.exam.model.StudentAnswer;
import com.exam.security.AppUserPrincipal;
import com.exam.service.ExamAttemptService;
import com.exam.service.ExamResultService;
import com.exam.service.StudentExamService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    // Start a new exam using the logged-in student's identity.
    @PostMapping("/start")
    public ResponseEntity<?> startExam(
            @RequestBody StartExamRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        int studentId = principal.getUserId();

        int attemptId = attemptService.startExam(
                studentId, request.examId());

        if (attemptId == -3) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("This exam is currently unavailable. Please check its scheduled start and end times.");
        }

        if (attemptId <= 0) {
            return ResponseEntity.badRequest()
                    .body("Unable to start examination. Check the exam ID.");
        }

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(attempt));
    }

    // Get attempt details only when the attempt belongs to this student.
    @GetMapping("/{attemptId}")
    public ResponseEntity<?> getAttempt(
            @PathVariable int attemptId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        return ResponseEntity.ok(toResponse(attempt));
    }

    // Get questions only for this student's active attempt.
    @GetMapping("/{attemptId}/questions")
    public ResponseEntity<?> getAttemptQuestions(
            @PathVariable int attemptId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            String message = "ABANDONED".equalsIgnoreCase(attempt.getStatus())
                    ? "This examination attempt was abandoned and cannot be resumed."
                    : "This examination has already been submitted.";

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(message);
        }

        if (resultService.autoSubmitIfTimeExpired(attemptId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Examination time expired. Your exam was automatically submitted.");
        }

        return ResponseEntity.ok(
                studentExamService.getExamQuestions(
                        attempt.getExamId()));
    }

    // Save an answer only for the logged-in student's attempt.
    @PostMapping("/answers")
    public ResponseEntity<?> submitAnswer(
            @RequestBody StudentAnswerRequest request,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        if (request.selectedOption() == null ||
                request.selectedOption().trim().length() != 1) {

            return ResponseEntity.badRequest()
                    .body("Please select a valid answer.");
        }

        ExamAttempt attempt =
                attemptService.getAttemptById(request.attemptId());

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        char selectedOption = Character.toUpperCase(
                request.selectedOption().trim().charAt(0));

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
                Map.of("message", "Answer saved successfully."));
    }

    // Get remaining time only for the owner's attempt.
    @GetMapping("/{attemptId}/time")
    public ResponseEntity<?> getRemainingTime(
            @PathVariable int attemptId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        long remainingSeconds =
                attemptService.getRemainingSeconds(attemptId);

        return ResponseEntity.ok(
                Map.of("remainingSeconds", remainingSeconds));
    }

    // Update heartbeat only for the owner's active attempt.
    @PostMapping("/{attemptId}/heartbeat")
    public ResponseEntity<?> heartbeat(
            @PathVariable int attemptId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            String message = "ABANDONED".equalsIgnoreCase(attempt.getStatus())
                    ? "This examination attempt was abandoned due to inactivity and cannot be resumed."
                    : "This examination has already been submitted.";

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(message);
        }

        if (resultService.autoSubmitIfTimeExpired(attemptId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Examination time expired. Your exam was automatically submitted.");
        }

        boolean updated =
                attemptService.updateLastActivity(attemptId);

        if (!updated) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This examination is no longer active.");
        }

        return ResponseEntity.ok(
                Map.of("message", "Activity updated successfully."));
    }

    // Abandon only the logged-in student's own attempt.
    @PostMapping("/{attemptId}/exit")
    public ResponseEntity<?> exitExam(
            @PathVariable int attemptId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            String message = "ABANDONED".equalsIgnoreCase(attempt.getStatus())
                    ? "This examination attempt has already been abandoned."
                    : "This examination has already been submitted.";

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(message);
        }

        if (resultService.autoSubmitIfTimeExpired(attemptId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Examination time expired. Your exam was automatically submitted.");
        }

        boolean abandoned =
                attemptService.abandonAttempt(attemptId);

        if (!abandoned) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This examination is already completed or inactive.");
        }

        return ResponseEntity.ok(
                Map.of(
                        "message", "Examination abandoned successfully.",
                        "status", "ABANDONED"
                ));
    }

    // Submit only the logged-in student's own attempt.
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<?> submitExam(
            @PathVariable int attemptId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        ExamAttempt attempt =
                attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.notFound().build();
        }

        if (!ownsAttempt(attempt, principal)) {
            return forbidden();
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This examination has already been submitted or is no longer active.");
        }

        try {
            int score = resultService.evaluateExam(attemptId);

            return ResponseEntity.ok(
                    Map.of(
                            "attemptId", attemptId,
                            "score", score,
                            "status", "SUBMITTED"
                    ));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("This examination has already been submitted or is no longer active.");
        }
    }

    // Students can see only their own examination history.
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getStudentAttempts(
            @PathVariable int studentId,
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        if (studentId != principal.getUserId()) {
            return forbidden();
        }

        List<ExamAttempt> attempts =
                attemptService.getAttemptsByStudentId(
                        principal.getUserId());

        List<ExamAttemptResponse> responses =
                new ArrayList<>();

        for (ExamAttempt attempt : attempts) {
            responses.add(toResponse(attempt));
        }

        return ResponseEntity.ok(responses);
    }

    // Check whether the attempt belongs to the logged-in student.
    private boolean ownsAttempt(
            ExamAttempt attempt,
            AppUserPrincipal principal) {

        return principal != null &&
                attempt.getStudentId() == principal.getUserId();
    }

    private ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("You are not allowed to access another student's examination data.");
    }

    // Convert ExamAttempt into API response.
    private ExamAttemptResponse toResponse(
            ExamAttempt attempt) throws SQLException {

        long remainingSeconds =
                attemptService.getRemainingSeconds(
                        attempt.getAttemptId());

        return new ExamAttemptResponse(
                attempt.getAttemptId(),
                attempt.getStudentId(),
                attempt.getExamId(),
                attempt.getStartedAt() == null
                        ? null : attempt.getStartedAt().toString(),
                attempt.getSubmittedAt() == null
                        ? null : attempt.getSubmittedAt().toString(),
                attempt.getScore(),
                attempt.getStatus(),
                remainingSeconds
        );
    }
}
