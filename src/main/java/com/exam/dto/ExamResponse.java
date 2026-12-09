
package com.exam.dto;

public record ExamResponse(
        int examId,
        String examName,
        String description,
        int durationMinutes,
        int totalMarks
) {}
