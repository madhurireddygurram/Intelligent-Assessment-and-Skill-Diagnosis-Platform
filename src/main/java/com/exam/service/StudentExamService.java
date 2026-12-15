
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
    private ExamResultService resultService = new ExamResultService();

    // Existing method retained for compatibility.
    public List<Question> getExamQuestions(int examId)
            throws SQLException {

        List<Question> questions =
                questionDAO.getQuestionsByExamId(examId);

        hideCorrectAnswers(questions);

        return questions;
    }

    // Get questions assigned to this particular attempt.
    public List<Question> getAttemptQuestions(
            int attemptId, int examId) throws SQLException {

        List<Question> questions =
                questionDAO.getQuestionsByAttemptId(attemptId);

        // Older attempts may not have saved question assignments.
        if (questions.isEmpty()) {
            questions =
                    questionDAO.getQuestionsByExamId(examId);
        }

        hideCorrectAnswers(questions);

        return questions;
    }

    // Submit an answer.
    public boolean submitAnswer(StudentAnswer answer)
            throws SQLException {

        if (answer.getAttemptId() <= 0 ||
                answer.getQuestionId() <= 0) {
            return false;
        }

        char option =
                Character.toUpperCase(answer.getSelectedOption());

        if (option < 'A' || option > 'D') {
            System.out.println("Select a valid option.");
            return false;
        }

        ExamAttempt attempt =
                attemptDAO.getAttemptById(answer.getAttemptId());

        if (attempt == null ||
                !"IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {

            System.out.println("Exam attempt is not active.");
            return false;
        }

        // Check whether examination time has expired.
        boolean expired =
                resultService.autoSubmitIfTimeExpired(
                        answer.getAttemptId()
                );

        if (expired) {
            System.out.println(
                    "Time expired. Your exam has been submitted.");
            return false;
        }

        // Validate against this attempt's assigned questions.
        List<Question> questions =
                questionDAO.getQuestionsByAttemptId(
                        answer.getAttemptId());

        // Preserve compatibility with older attempts.
        if (questions.isEmpty()) {
            questions =
                    questionDAO.getQuestionsByExamId(
                            attempt.getExamId());
        }

        boolean questionExists = questions.stream()
                .anyMatch(q ->
                        q.getQuestionId() == answer.getQuestionId());

        if (!questionExists) {
            System.out.println(
                    "Question is not assigned to this examination attempt.");
            return false;
        }

        answer.setSelectedOption(option);

        return answerDAO.saveAnswer(answer);
    }

    private void hideCorrectAnswers(List<Question> questions) {

        for (Question question : questions) {
            question.setCorrectOption(' ');
        }
    }
}
