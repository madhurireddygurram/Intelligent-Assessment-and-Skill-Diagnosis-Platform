package com.exam.model;

public class Exam {

    private int examId;
    private String examName;
    private String description;
    private int durationMinutes;
    private int totalMarks;

    public Exam(int examId, String examName, String description,
            int durationMinutes, int totalMarks) {

    this.examId = examId;
    this.examName = examName;
    this.description = description;
    this.durationMinutes = durationMinutes;
    this.totalMarks = totalMarks;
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

@Override
public String toString() {
    return "Exam ID: " + examId +
           "\nExam Name: " + examName +
           "\nDescription: " + description +
           "\nDuration: " + durationMinutes + " minutes" +
           "\nTotal Marks: " + totalMarks;
}
}