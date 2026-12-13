
package com.exam.service;

import com.exam.dao.ExamDAO;
import com.exam.model.Exam;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class ExamService {

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final ExamDAO examDAO;

    // Default constructor for normal application use
    public ExamService() {
        this(new ExamDAO());
    }

    // Constructor for automated testing
    public ExamService(ExamDAO examDAO) {
        this.examDAO = examDAO;
    }

    // Create exam
    public boolean createExam(Exam exam) throws SQLException {

        if (exam.getExamName() == null ||
                exam.getExamName().trim().isEmpty()) {
            System.out.println("Exam name cannot be empty.");
            return false;
        }

        if (exam.getDurationMinutes() <= 0) {
            System.out.println("Duration must be greater than zero.");
            return false;
        }

        if (exam.getTotalMarks() <= 0) {
            System.out.println("Total marks must be greater than zero.");
            return false;
        }

        if (!isValidSchedule(
                exam.getStartTime(), exam.getEndTime())) {
            System.out.println("End time must be after start time.");
            return false;
        }

        return examDAO.createExam(exam);
    }

    // Get all exams
    public List<Exam> getAllExams() throws SQLException {
        return examDAO.getAllExams();
    }

    // Get exam by ID
    public Exam getExamById(int examId) throws SQLException {

        if (examId <= 0) {
            return null;
        }

        return examDAO.getExamById(examId);
    }

    // Update exam schedule
    public boolean updateExamSchedule(
            int examId,
            LocalDateTime startTime,
            LocalDateTime endTime) throws SQLException {

        if (examId <= 0) {
            return false;
        }

        if (!isValidSchedule(startTime, endTime)) {
            return false;
        }

        return examDAO.updateExamSchedule(
                examId, startTime, endTime);
    }

    // Check whether schedule is valid
    private boolean isValidSchedule(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        // Both null means always available
        if (startTime == null && endTime == null) {
            return true;
        }

        // Both values must be provided together
        if (startTime == null || endTime == null) {
            return false;
        }

        return endTime.isAfter(startTime);
    }

    // Check whether student can access the exam now
    public boolean isExamAvailable(Exam exam) {

        if (exam == null) {
            return false;
        }

        // No schedule means always available
        if (exam.getStartTime() == null &&
                exam.getEndTime() == null) {
            return true;
        }

        if (exam.getStartTime() == null ||
                exam.getEndTime() == null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now(INDIA_ZONE);

        return !now.isBefore(exam.getStartTime()) &&
                !now.isAfter(exam.getEndTime());
    }
}
