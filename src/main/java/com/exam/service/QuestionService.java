package com.exam.service;

import com.exam.dao.QuestionDAO;
import com.exam.model.Question;
import com.exam.model.Exam;
import com.exam.dao.ExamDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

public class QuestionService {

    private final QuestionDAO questionDAO;
    private final ExamDAO examDAO;

    private static final Set<String> VALID_DIFFICULTIES =
            Set.of("EASY", "MEDIUM", "HARD");

    public QuestionService() {
        this(new QuestionDAO(), new ExamDAO());
    }

    public QuestionService(QuestionDAO questionDAO, ExamDAO examDAO) {
        this.questionDAO = questionDAO;
        this.examDAO = examDAO;
    }

    public boolean addQuestion(Question question) throws SQLException {

        if (question.getExamId() <= 0) {
            System.out.println("Invalid exam ID.");
            return false;
        }

        Exam exam = examDAO.getExamById(question.getExamId());

        if (exam == null) {
            System.out.println("Exam does not exist.");
            return false;
        }

        if (question.getQuestionText() == null ||
                question.getQuestionText().trim().isEmpty()) {
            System.out.println("Question cannot be empty.");
            return false;
        }

        if (question.getTopic() == null ||
                question.getTopic().trim().isEmpty()) {
            System.out.println("Question topic is required.");
            return false;
        }

        String topic = question.getTopic().trim();

        if (topic.length() > 100) {
            System.out.println("Topic cannot exceed 100 characters.");
            return false;
        }

        question.setTopic(topic);

        if (question.getOptionA() == null || question.getOptionA().trim().isEmpty() ||
                question.getOptionB() == null || question.getOptionB().trim().isEmpty() ||
                question.getOptionC() == null || question.getOptionC().trim().isEmpty() ||
                question.getOptionD() == null || question.getOptionD().trim().isEmpty()) {
            System.out.println("All four options are required.");
            return false;
        }

        char correct = Character.toUpperCase(question.getCorrectOption());

        if (correct < 'A' || correct > 'D') {
            System.out.println("Correct option must be A, B, C or D.");
            return false;
        }

        if (question.getMarks() <= 0) {
            System.out.println("Marks must be greater than zero.");
            return false;
        }

        question.setCorrectOption(correct);

        String difficulty = question.getDifficulty();

        if (difficulty == null || difficulty.trim().isEmpty()) {
            difficulty = "MEDIUM";
        }

        difficulty = difficulty.trim().toUpperCase();

        if (!VALID_DIFFICULTIES.contains(difficulty)) {
            System.out.println("Difficulty must be EASY, MEDIUM or HARD.");
            return false;
        }

        question.setDifficulty(difficulty);

        return questionDAO.addQuestion(question);
    }

    public List<Question> getQuestionsByExamId(int examId)
            throws SQLException {

        if (examId <= 0) {
            return List.of();
        }

        return questionDAO.getQuestionsByExamId(examId);
    }
}