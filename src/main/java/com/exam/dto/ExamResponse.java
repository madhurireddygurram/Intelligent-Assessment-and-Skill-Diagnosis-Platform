
package com.exam.dto;

import java.time.LocalDateTime;

public record ExamResponse(
        int examId,
        String examName,
        String description,
        int durationMinutes,
        int totalMarks,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String availabilityStatus
) {}
