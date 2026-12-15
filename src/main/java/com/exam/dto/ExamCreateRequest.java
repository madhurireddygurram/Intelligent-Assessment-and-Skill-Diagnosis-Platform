
package com.exam.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExamCreateRequest(

        @NotBlank(message = "Exam name is required")
        @Size(max = 150, message = "Exam name cannot exceed 150 characters")
        String examName,

        String description,

        @NotNull(message = "Exam duration is required")
        @Min(value = 1, message = "Exam duration must be at least 1 minute")
        Integer durationMinutes,

        @NotNull(message = "Total marks are required")
        @Min(value = 1, message = "Total marks must be at least 1")
        Integer totalMarks,

        boolean adaptiveEnabled

) {
    // Keeps older four-argument construction compatible
    public ExamCreateRequest(
            String examName,
            String description,
            Integer durationMinutes,
            Integer totalMarks) {

        this(examName, description, durationMinutes, totalMarks, false);
    }
}
