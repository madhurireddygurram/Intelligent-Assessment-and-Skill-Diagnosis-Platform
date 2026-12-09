
package com.exam.dto;

public record QuestionResponse(
        int questionId,
        int examId,
        String questionText,
        String optionA,
        String optionB,
        String optionC,
        String optionD,
        int marks
) {}
