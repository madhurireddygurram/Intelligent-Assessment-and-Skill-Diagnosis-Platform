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
    private String difficulty;

    // Keeps existing code compatible
    public Question(
            int questionId,
            int examId,
            String questionText,
            String topic,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            char correctOption,
            int marks) {

        this(
                questionId, examId, questionText, topic,
                optionA, optionB, optionC, optionD,
                correctOption, marks, "MEDIUM"
        );
    }

    public Question(
            int questionId,
            int examId,
            String questionText,
            String topic,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            char correctOption,
            int marks,
            String difficulty) {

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
        this.difficulty = difficulty == null ? "MEDIUM" : difficulty;
    }

    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }

    public int getExamId() { return examId; }
    public void setExamId(int examId) { this.examId = examId; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }

    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }

    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }

    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }

    public char getCorrectOption() { return correctOption; }
    public void setCorrectOption(char correctOption) { this.correctOption = correctOption; }

    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    @Override
    public String toString() {
        return "Question{" +
                "questionId=" + questionId +
                ", examId=" + examId +
                ", questionText='" + questionText + '\'' +
                ", topic='" + topic + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", marks=" + marks +
                '}';
    }
}