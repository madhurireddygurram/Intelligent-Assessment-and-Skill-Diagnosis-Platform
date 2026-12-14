
package com.exam.controller;

import com.exam.dao.TopicAnalyticsDAO;
import com.exam.dto.TopicPerformanceResponse;
import com.exam.security.AppUserPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/api/student/analytics")
public class StudentTopicAnalyticsController {

    private final TopicAnalyticsDAO topicAnalyticsDAO =
            new TopicAnalyticsDAO();

    @GetMapping("/topics")
    public ResponseEntity<?> getStudentTopicPerformance(
            @AuthenticationPrincipal AppUserPrincipal principal)
            throws SQLException {

        if (principal == null ||
                !"STUDENT".equalsIgnoreCase(principal.getRole())) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Student access is required.");
        }

        List<TopicPerformanceResponse> performance =
                topicAnalyticsDAO.getStudentTopicPerformance(
                        principal.getUserId()
                );

        return ResponseEntity.ok(performance);
    }
}
