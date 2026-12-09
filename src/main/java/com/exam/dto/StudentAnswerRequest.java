
package com.exam.dto;

public record StudentAnswerRequest(
        int attemptId,
        int questionId,
        String selectedOption
) {}
