
package com.exam.dto;

public record AdminDashboardResponse(
        int totalStudents,
        int totalExams,
        int totalAttempts,
        int submittedAttempts,
        int inProgressAttempts
) {}
