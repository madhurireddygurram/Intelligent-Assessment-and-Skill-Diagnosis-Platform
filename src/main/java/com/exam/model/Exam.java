
package com.exam.model;

import java.time.LocalDateTime;

public class Exam {

    private int examId;
    private String examName;
    private String description;
    private int durationMinutes;
    private int totalMarks;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean adaptiveEnabled;

    // Existing constructor
    public Exam(int examId, String examName, String description,
            int durationMinutes, int totalMarks) {

        this.examId = examId;
        this.examName = examName;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.totalMarks = totalMarks;
        this.adaptiveEnabled = false;
    }

    // Constructor with exam schedule
    public Exam(int examId, String examName, String description,
            int durationMinutes, int totalMarks,
            LocalDateTime startTime, LocalDateTime endTime) {

        this(examId, examName, description, durationMinutes, totalMarks);
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Constructor with adaptive setting
    public Exam(int examId, String examName, String description,
            int durationMinutes, int totalMarks,
            LocalDateTime startTime, LocalDateTime endTime,
            boolean adaptiveEnabled) {

        this(examId, examName, description, durationMinutes, totalMarks,
                startTime, endTime);
        this.adaptiveEnabled = adaptiveEnabled;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamName() {
        return examName;
    }

    public String getDescription() {
        return description;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public boolean isAdaptiveEnabled() {
        return adaptiveEnabled;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public void setAdaptiveEnabled(boolean adaptiveEnabled) {
        this.adaptiveEnabled = adaptiveEnabled;
    }

    @Override
    public String toString() {
        return "Exam ID: " + examId +
                "\nExam Name: " + examName +
                "\nDescription: " + description +
                "\nDuration: " + durationMinutes + " minutes" +
                "\nTotal Marks: " + totalMarks +
                "\nStart Time: " + startTime +
                "\nEnd Time: " + endTime +
                "\nAdaptive Enabled: " + adaptiveEnabled;
    }
}
