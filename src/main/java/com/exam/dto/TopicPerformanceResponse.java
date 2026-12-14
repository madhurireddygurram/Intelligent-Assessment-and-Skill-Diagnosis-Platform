
package com.exam.dto;

public record TopicPerformanceResponse(
        String topic,
        long totalQuestions,
        long answeredQuestions,
        long correctAnswers,
        long incorrectAnswers,
        long unansweredQuestions,
        double accuracy
) {
}
