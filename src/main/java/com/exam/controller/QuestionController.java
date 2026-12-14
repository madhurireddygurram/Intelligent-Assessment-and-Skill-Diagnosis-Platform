
package com.exam.controller;

import com.exam.dto.QuestionCreateRequest;
import com.exam.dto.QuestionResponse;
import com.exam.model.Question;
import com.exam.service.QuestionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService =
            new QuestionService();

    // Add Question
    @PostMapping
    public ResponseEntity<?> addQuestion(
            @RequestBody QuestionCreateRequest request)
            throws SQLException {

        if (request.correctOption() == null ||
                request.correctOption().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Correct option is required.");
        }

        Question question = new Question(
                0,
                request.examId(),
                request.questionText(),
                request.topic(),
                request.optionA(),
                request.optionB(),
                request.optionC(),
                request.optionD(),
                request.correctOption().trim().charAt(0),
                request.marks()
        );

        boolean added = questionService.addQuestion(question);

        if (!added) {
            return ResponseEntity.badRequest()
                    .body("Question creation failed. Check the details.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Question added successfully. ID: "
                        + question.getQuestionId());
    }

    // Get Questions By Exam ID
    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<QuestionResponse>> getQuestionsByExamId(
            @PathVariable("examId") int examId)
            throws SQLException {

        List<QuestionResponse> questions =
                questionService.getQuestionsByExamId(examId)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(questions);
    }

    // Convert Question to safe response
    private QuestionResponse toResponse(Question question) {

        return new QuestionResponse(
                question.getQuestionId(),
                question.getExamId(),
                question.getQuestionText(),
                question.getTopic(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD(),
                question.getMarks()
        );
    }
}
