package com.exam.service;

import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.ExamDAO;
import com.exam.model.ExamAttempt;

import java.sql.SQLException;

public class ExamAttemptService {

    private ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
    private ExamDAO examDAO = new ExamDAO();

    public int startExam(int studentId, int examId) throws SQLException {

        if (studentId <= 0 || examId <= 0) {
            System.out.println("Invalid student or exam ID.");
            return -1;
        }

        if (examDAO.getExamById(examId) == null) {
            System.out.println("Exam does not exist.");
            return -1;
        }

        return attemptDAO.startExam(studentId, examId);
    }

    public ExamAttempt getAttemptById(int attemptId) throws SQLException {
        return attemptDAO.getAttemptById(attemptId);
    }
}