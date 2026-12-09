
package com.exam.controller;

import com.exam.dto.StartExamRequest;
import com.exam.dto.StudentAnswerRequest;
import com.exam.dto.ExamAttemptResponse;
import com.exam.dto.QuestionResponse;

import com.exam.model.ExamAttempt;
import com.exam.model.Question;
import com.exam.model.StudentAnswer;

import com.exam.service.ExamAttemptService;
import com.exam.service.StudentExamService;
import com.exam.service.ExamResultService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attempts")
public class ExamAttemptController {

    private final ExamAttemptService attemptService = new ExamAttemptService();
    private final StudentExamService studentExamService = new StudentExamService();
    private final ExamResultService resultService = new ExamResultService();

    // 1. Start an examination
    @PostMapping("/start")
    public ResponseEntity<?> startExam(
            @RequestBody StartExamRequest request) throws SQLException {

        int attemptId = attemptService.startExam(
                request.studentId(), request.examId());

        if (attemptId <= 0) {
            return ResponseEntity.badRequest()
                    .body("Unable to start examination. Check student ID and exam ID.");
        }

        ExamAttempt attempt = attemptService.getAttemptById(attemptId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(attempt));
    }

    // 2. Get examination attempt details
    @GetMapping("/{attemptId}")
    public ResponseEntity<?> getAttempt(
            @PathVariable("attemptId") int attemptId) throws SQLException {

        ExamAttempt attempt = attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Examination attempt not found.");
        }

        return ResponseEntity.ok(toResponse(attempt));
    }

    // 3. Get examination questions
    @GetMapping("/{attemptId}/questions")
    public ResponseEntity<?> getExamQuestions(
            @PathVariable("attemptId") int attemptId) throws SQLException {

        ExamAttempt attempt = attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Examination attempt not found.");
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return ResponseEntity.badRequest()
                    .body("This examination is no longer active.");
        }

        if (resultService.autoSubmitIfTimeExpired(attemptId)) {
            return ResponseEntity.badRequest()
                    .body("Examination time expired. Your exam was submitted.");
        }

        List<QuestionResponse> questions =
                studentExamService.getExamQuestions(attempt.getExamId())
                        .stream()
                        .map(this::toQuestionResponse)
                        .toList();

        return ResponseEntity.ok(questions);
    }

    // 4. Save or update a student's answer
    @PostMapping("/answers")
    public ResponseEntity<?> submitAnswer(
            @RequestBody StudentAnswerRequest request) throws SQLException {

        if (request.selectedOption() == null ||
                request.selectedOption().trim().length() != 1) {
            return ResponseEntity.badRequest()
                    .body("Select one valid option: A, B, C or D.");
        }

        char selectedOption =
                Character.toUpperCase(request.selectedOption().trim().charAt(0));

        if (selectedOption < 'A' || selectedOption > 'D') {
            return ResponseEntity.badRequest()
                    .body("Select one valid option: A, B, C or D.");
        }

        StudentAnswer answer = new StudentAnswer(
                0,
                request.attemptId(),
                request.questionId(),
                selectedOption,
                false
        );

        boolean saved = studentExamService.submitAnswer(answer);

        if (!saved) {
            return ResponseEntity.badRequest()
                    .body("Unable to save answer. Check the attempt, question and time.");
        }

        return ResponseEntity.ok("Answer saved successfully.");
    }

    // 5. Check remaining examination time
    @GetMapping("/{attemptId}/time")
    public ResponseEntity<?> getRemainingTime(
            @PathVariable("attemptId") int attemptId) throws SQLException {

        ExamAttempt attempt = attemptService.getAttemptById(attemptId);

        if (attempt == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Examination attempt not found.");
        }

        long remainingSeconds =
                attemptService.getRemainingSeconds(attemptId);

        return ResponseEntity.ok(Map.of(
                "attemptId", attemptId,
                "remainingSeconds", remainingSeconds
        ));
    }

    // 6. Submit examination and calculate result
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<?> submitExam(
            @PathVariable("attemptId") int attemptId) throws SQLException {

        try {
            int score = resultService.evaluateExam(attemptId);

            ExamAttempt attempt = attemptService.getAttemptById(attemptId);

            return ResponseEntity.ok(Map.of(
                    "message", "Examination submitted successfully.",
                    "attemptId", attemptId,
                    "score", score,
                    "status", attempt.getStatus()
            ));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 7. Get examination history of a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<ExamAttemptResponse>> getStudentAttempts(
            @PathVariable("studentId") int studentId) throws SQLException {

        List<ExamAttempt> attempts =
                attemptService.getAttemptsByStudentId(studentId);

        List<ExamAttemptResponse> responses = attempts.stream()
                .map(attempt -> {
                    long remainingSeconds = 0;

                    try {
                        remainingSeconds = attemptService.getRemainingSeconds(
                                attempt.getAttemptId());
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }

                    return new ExamAttemptResponse(
                            attempt.getAttemptId(),
                            attempt.getStudentId(),
                            attempt.getExamId(),
                            attempt.getStartedAt() == null
                                    ? null : attempt.getStartedAt().toString(),
                            attempt.getStatus(),
                            remainingSeconds
                    );
                })
                .toList();

        return ResponseEntity.ok(responses);
    }

    // Convert ExamAttempt to response DTO
    private ExamAttemptResponse toResponse(ExamAttempt attempt)
            throws SQLException {

        return new ExamAttemptResponse(
                attempt.getAttemptId(),
                attempt.getStudentId(),
                attempt.getExamId(),
                attempt.getStartedAt() == null
                        ? null : attempt.getStartedAt().toString(),
                attempt.getStatus(),
                attemptService.getRemainingSeconds(attempt.getAttemptId())
        );
    }

    // Convert Question to response DTO
    private QuestionResponse toQuestionResponse(Question question) {

        return new QuestionResponse(
                question.getQuestionId(),
                question.getExamId(),
                question.getQuestionText(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD(),
                question.getMarks()
        );
    }
}
