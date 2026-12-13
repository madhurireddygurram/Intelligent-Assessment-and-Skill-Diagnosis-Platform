
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.model.ExamAttempt;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AttemptInactivityScheduler {

    private final ExamAttemptDAO attemptDAO;
    private final ExamResultService resultService;

    private static final int INACTIVITY_SECONDS = 60;

    // Default constructor used by the application.
    public AttemptInactivityScheduler() {
        this(
                new ExamAttemptDAO(),
                new ExamResultService()
        );
    }

    // Constructor used by unit tests.
    public AttemptInactivityScheduler(
            ExamAttemptDAO attemptDAO,
            ExamResultService resultService) {

        this.attemptDAO = attemptDAO;
        this.resultService = resultService;
    }

    @Scheduled(fixedRate = 15000)
    public void checkInactiveAttempts() {

        try {

            List<ExamAttempt> inactiveAttempts =
                    attemptDAO.getInactiveAttempts(INACTIVITY_SECONDS);

            for (ExamAttempt attempt : inactiveAttempts) {

                int attemptId = attempt.getAttemptId();

                try {

                    // If the exam timer has expired, submit the exam.
                    boolean autoSubmitted =
                            resultService.autoSubmitIfTimeExpired(attemptId);

                    if (autoSubmitted) {
                        System.out.println(
                                "Attempt " + attemptId +
                                " automatically submitted because time expired."
                        );
                        continue;
                    }

                    // Otherwise, abandon the inactive attempt.
                    boolean abandoned =
                            attemptDAO.abandonInactiveAttempt(
                                    attemptId,
                                    INACTIVITY_SECONDS
                            );

                    if (abandoned) {
                        System.out.println(
                                "Attempt " + attemptId +
                                " marked as ABANDONED due to inactivity."
                        );
                    }

                } catch (Exception e) {

                    System.err.println(
                            "Unable to process attempt " + attemptId +
                            ": " + e.getMessage()
                    );
                }
            }

        } catch (Exception e) {

            System.err.println(
                    "Inactivity checker error: " + e.getMessage()
            );
        }
    }
}
