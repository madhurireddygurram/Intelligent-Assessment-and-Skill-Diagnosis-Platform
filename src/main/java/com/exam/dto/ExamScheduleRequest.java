
package com.exam.dto;

import java.time.LocalDateTime;

public record ExamScheduleRequest(
        LocalDateTime startTime,
        LocalDateTime endTime
) {}
