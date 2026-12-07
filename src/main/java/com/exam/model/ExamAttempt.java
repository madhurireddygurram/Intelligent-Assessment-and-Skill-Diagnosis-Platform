package com.exam.model;

import java.time.LocalDateTime;

public class ExamAttempt {

    private int attemptId;
    private int studentId;
    private int examId;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private int score;
    private String status;

    // Constructor
    public ExamAttempt(int attemptId, int studentId, int examId,
                       LocalDateTime startedAt, LocalDateTime submittedAt,
                       int score, String status) {

        this.attemptId = attemptId;
        this.studentId = studentId;
        this.examId = examId;
        this.startedAt = startedAt;
        this.submittedAt = submittedAt;
        this.score = score;
        this.status = status;
    }

    // Getters
    public int getAttemptId() {
        return attemptId;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getExamId() {
        return examId;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public int getScore() {
        return score;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // toString()
    @Override
    public String toString() {
        return "Attempt ID: " + attemptId +
               "\nStudent ID: " + studentId +
               "\nExam ID: " + examId +
               "\nStarted At: " + startedAt +
               "\nSubmitted At: " + submittedAt +
               "\nScore: " + score +
               "\nStatus: " + status;
    }
}