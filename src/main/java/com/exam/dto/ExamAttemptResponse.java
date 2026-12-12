
package com.exam.dto;

public record ExamAttemptResponse(
        int attemptId,
        int studentId,
        int examId,
        String startedAt,
        String submittedAt,
        Integer score,
        String status,
        long remainingSeconds
) {}
