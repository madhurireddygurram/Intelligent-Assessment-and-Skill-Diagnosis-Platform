
package com.exam.model;

public class Question {

    private int questionId;
    private int examId;
    private String questionText;
    private String topic;

    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;

    private char correctOption;
    private int marks;

    // Constructor
    public Question(int questionId, int examId, String questionText,
                    String topic,
                    String optionA, String optionB,
                    String optionC, String optionD,
                    char correctOption, int marks) {

        this.questionId = questionId;
        this.examId = examId;
        this.questionText = questionText;
        this.topic = topic;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.marks = marks;
    }

    // Getters
    public int getQuestionId() {
        return questionId;
    }

    public int getExamId() {
        return examId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getTopic() {
        return topic;
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public char getCorrectOption() {
        return correctOption;
    }

    public int getMarks() {
        return marks;
    }

    // Setters
    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public void setCorrectOption(char correctOption) {
        this.correctOption = correctOption;
    }

    public void setMarks(int marks) {
        this.marks = marks;
    }

    // toString()
    @Override
    public String toString() {
        return "Question ID: " + questionId +
               "\nQuestion: " + questionText +
               "\nTopic: " + topic +
               "\nOption A: " + optionA +
               "\nOption B: " + optionB +
               "\nOption C: " + optionC +
               "\nOption D: " + optionD +
               "\nMarks: " + marks;
    }
}
