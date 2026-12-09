
package com.exam.dto;

public record AdminResultResponse(
        int attemptId,
        int studentId,
        String studentName,
        String studentEmail,
        int examId,
        String examName,
        int score,
        int totalMarks,
        Double percentage,
        String status,
        String result
) {}
