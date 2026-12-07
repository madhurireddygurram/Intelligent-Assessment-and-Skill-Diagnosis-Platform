package com.exam.service;

import com.exam.dao.StudentAnswerDAO;
import com.exam.dao.ExamAttemptDAO;
import com.exam.dao.QuestionDAO;
import com.exam.model.ExamAttempt;
import com.exam.model.Question;
import com.exam.model.StudentAnswer;

import java.sql.SQLException;
import java.util.List;

public class StudentExamService {

    private StudentAnswerDAO answerDAO = new StudentAnswerDAO();
    private ExamAttemptDAO attemptDAO = new ExamAttemptDAO();
    private QuestionDAO questionDAO = new QuestionDAO();

    // Get questions without revealing correct answers
    public List<Question> getExamQuestions(int examId) throws SQLException {

        List<Question> questions = questionDAO.getQuestionsByExamId(examId);

        for (Question question : questions) {
            question.setCorrectOption(' ');
        }

        return questions;
    }

    // Submit an answer
    public boolean submitAnswer(StudentAnswer answer) throws SQLException {

        if (answer.getAttemptId() <= 0 ||
                answer.getQuestionId() <= 0) {
            return false;
        }

        char option = Character.toUpperCase(answer.getSelectedOption());

        if (option < 'A' || option > 'D') {
            System.out.println("Select a valid option.");
            return false;
        }

        ExamAttempt attempt = attemptDAO.getAttemptById(answer.getAttemptId());

        if (attempt == null || !"IN_PROGRESS".equals(attempt.getStatus())) {
            System.out.println("Exam attempt is not active.");
            return false;
        }

        List<Question> questions =
                questionDAO.getQuestionsByExamId(attempt.getExamId());

        boolean questionExists = questions.stream()
                .anyMatch(q -> q.getQuestionId() == answer.getQuestionId());

        if (!questionExists) {
            System.out.println("Question does not belong to this exam.");
            return false;
        }

        answer.setSelectedOption(option);

        return answerDAO.saveAnswer(answer);
    }
}