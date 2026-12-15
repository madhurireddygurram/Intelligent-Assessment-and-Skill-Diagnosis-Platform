package com.exam.dto;

public record QuestionCreateRequest(
        int examId,
        String questionText,
        String topic,
        String optionA,
        String optionB,
        String optionC,
        String optionD,
        String correctOption,
        int marks,
        String difficulty
) {}