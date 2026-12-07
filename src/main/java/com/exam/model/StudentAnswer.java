package com.exam.model;

public class StudentAnswer {

    private int answerId;
    private int attemptId;
    private int questionId;
    private char selectedOption;
    private boolean isCorrect;

    // Constructor
    public StudentAnswer(int answerId, int attemptId, int questionId,
                         char selectedOption, boolean isCorrect) {

        this.answerId = answerId;
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
        this.isCorrect = isCorrect;
    }

    // Getters
    public int getAnswerId() {
        return answerId;
    }

    public int getAttemptId() {
        return attemptId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public char getSelectedOption() {
        return selectedOption;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    // Setters
    public void setAnswerId(int answerId) {
        this.answerId = answerId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public void setSelectedOption(char selectedOption) {
        this.selectedOption = selectedOption;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    // toString()
    @Override
    public String toString() {
        return "Answer ID: " + answerId +
               "\nAttempt ID: " + attemptId +
               "\nQuestion ID: " + questionId +
               "\nSelected Option: " + selectedOption +
               "\nCorrect: " + isCorrect;
    }
}