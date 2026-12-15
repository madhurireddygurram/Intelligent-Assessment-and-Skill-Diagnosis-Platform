
package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.Exam;
import com.exam.model.ExamAttempt;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class ExamAttemptService {

    private final ExamAttemptDAO attemptDAO;
    private final ExamDAO examDAO;
    private final ExamService examService;
    private final QuestionSelectionService questionSelectionService;

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    // Application constructor.
    public ExamAttemptService() {
        this(
                new ExamAttemptDAO(),
                new ExamDAO(),
                new ExamService(),
                new QuestionSelectionService()
        );
    }

    // Existing constructor retained for compatibility with legacy tests.
    public ExamAttemptService(
            ExamAttemptDAO attemptDAO,
            ExamDAO examDAO,
            ExamService examService) {

        this(
                attemptDAO,
                examDAO,
                examService,
                null
        );
    }

    // Constructor for injecting dependencies and testing adaptive selection.
    public ExamAttemptService(
            ExamAttemptDAO attemptDAO,
            ExamDAO examDAO,
            ExamService examService,
            QuestionSelectionService questionSelectionService) {

        this.attemptDAO = attemptDAO;
        this.examDAO = examDAO;
        this.examService = examService;
        this.questionSelectionService = questionSelectionService;
    }

    // Start a new exam attempt.
    public int startExam(int studentId, int examId)
            throws SQLException {

        if (studentId <= 0 || examId <= 0) {
            return -1;
        }

        Exam exam = examDAO.getExamById(examId);

        if (exam == null) {
            return -1;
        }

        if (!examService.isExamAvailable(exam)) {
            return -3;
        }

        // Compatibility path for existing three-argument constructor.
        if (questionSelectionService == null) {
            return attemptDAO.startExam(studentId, examId);
        }

        List<Integer> questionIds =
                questionSelectionService.selectQuestionIds(
                        studentId,
                        exam
                );

        if (questionIds == null || questionIds.isEmpty()) {
            return exam.isAdaptiveEnabled() ? -2 : -1;
        }

        // Adaptive exams must contain exactly 20 selected questions.
        if (exam.isAdaptiveEnabled() && questionIds.size() != 20) {
            return -2;
        }

        // Create the attempt and assign questions transactionally.
        return attemptDAO.startExam(
                studentId,
                examId,
                questionIds
        );
    }

    public ExamAttempt getAttemptById(int attemptId)
            throws SQLException {

        return attemptDAO.getAttemptById(attemptId);
    }

    public List<ExamAttempt> getAttemptsByStudentId(int studentId)
            throws SQLException {

        return attemptDAO.getAttemptsByStudentId(studentId);
    }

    public ExamAttempt getAttemptByStudentAndExam(
            int studentId, int examId) throws SQLException {

        return attemptDAO.getAttemptByStudentAndExam(
                studentId,
                examId
        );
    }

    public boolean updateLastActivity(int attemptId)
            throws SQLException {

        if (attemptId <= 0) {
            return false;
        }

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return false;
        }

        if (isTimeExpired(attemptId)) {
            return false;
        }

        return attemptDAO.updateLastActivity(attemptId);
    }

    public boolean abandonAttempt(int attemptId)
            throws SQLException {

        if (attemptId <= 0) {
            return false;
        }

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return false;
        }

        if (isTimeExpired(attemptId)) {
            return false;
        }

        return attemptDAO.abandonAttempt(attemptId);
    }

    public LocalDateTime getExamDeadline(int attemptId)
            throws SQLException {

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null || attempt.getStartedAt() == null) {
            return null;
        }

        Exam exam =
                examDAO.getExamById(attempt.getExamId());

        if (exam == null) {
            return null;
        }

        LocalDateTime durationDeadline =
                attempt.getStartedAt().plusMinutes(
                        exam.getDurationMinutes());

        LocalDateTime examEndTime = exam.getEndTime();

        if (examEndTime != null &&
                examEndTime.isBefore(durationDeadline)) {

            return examEndTime;
        }

        return durationDeadline;
    }

    public long getRemainingSeconds(int attemptId)
            throws SQLException {

        ExamAttempt attempt =
                attemptDAO.getAttemptById(attemptId);

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {
            return 0;
        }

        LocalDateTime deadline =
                getExamDeadline(attemptId);

        if (deadline == null) {
            return 0;
        }

        LocalDateTime now =
                LocalDateTime.now(INDIA_ZONE);

        long remaining =
                Duration.between(now, deadline).getSeconds();

        return Math.max(0, remaining);
    }

    public boolean isTimeExpired(int attemptId)
            throws SQLException {

        return getRemainingSeconds(attemptId) <= 0;
    }
}
