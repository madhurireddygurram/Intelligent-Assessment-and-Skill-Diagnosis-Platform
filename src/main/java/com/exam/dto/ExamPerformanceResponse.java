
package com.exam.dto;

public record ExamPerformanceResponse(
        int examId,
        String examName,
        int totalMarks,
        int totalAttempts,
        double averageScore,
        int highestScore,
        int passedStudents,
        int failedStudents
) {}
