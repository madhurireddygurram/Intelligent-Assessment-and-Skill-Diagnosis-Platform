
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
        String availabilityStatus,
        boolean adaptiveEnabled
) {
    // Keeps older eight-argument construction compatible
    public ExamResponse(
            int examId,
            String examName,
            String description,
            int durationMinutes,
            int totalMarks,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String availabilityStatus) {

        this(
                examId,
                examName,
                description,
                durationMinutes,
                totalMarks,
                startTime,
                endTime,
                availabilityStatus,
                false
        );
    }
}
