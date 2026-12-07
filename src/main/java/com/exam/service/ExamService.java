package com.exam.service;

import com.exam.dao.ExamDAO;
import com.exam.model.Exam;

import java.sql.SQLException;
import java.util.List;

public class ExamService {

    private ExamDAO examDAO = new ExamDAO();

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
}