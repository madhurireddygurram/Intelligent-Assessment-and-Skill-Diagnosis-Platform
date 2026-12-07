
package com.exam.app;

import com.exam.model.Exam;
import com.exam.model.Question;
import com.exam.model.StudentAnswer;
import com.exam.service.ExamService;
import com.exam.service.ExamAttemptService;
import com.exam.service.StudentExamService;
import com.exam.service.ExamResultService;

import java.util.List;
import java.util.Scanner;

public class StudentExamWorkflowTest {

    public void startStudentExam(int studentId, int examId, Scanner sc) {

        ExamService examService = new ExamService();
        ExamAttemptService attemptService = new ExamAttemptService();
        StudentExamService studentExamService = new StudentExamService();
        ExamResultService resultService = new ExamResultService();

        try {

            System.out.println("\n========== AVAILABLE EXAMS ==========");

            List<Exam> exams = examService.getAllExams();

            for (Exam exam : exams) {
                System.out.println(exam);
                System.out.println("--------------------");
            }

            int attemptId = attemptService.startExam(studentId, examId);

            if (attemptId == -1) {
                System.out.println("Unable to start exam.");
                return;
            }

            System.out.println("\nExam Started Successfully!");
            System.out.println("Attempt ID: " + attemptId);

            List<Question> questions =
                    studentExamService.getExamQuestions(examId);

            if (questions.isEmpty()) {
                System.out.println("No questions available for this exam.");
                return;
            }

            for (Question question : questions) {

                System.out.println("\n" + question.getQuestionText());
                System.out.println("A. " + question.getOptionA());
                System.out.println("B. " + question.getOptionB());
                System.out.println("C. " + question.getOptionC());
                System.out.println("D. " + question.getOptionD());

                char selectedAnswer;

                while (true) {

                    System.out.print("Enter your answer (A/B/C/D): ");

                    if (!sc.hasNextLine()) {
                        System.out.println("Input ended. Exam cannot continue.");
                        return;
                    }

                    String input = sc.nextLine().trim().toUpperCase();

                    if (input.length() == 1 && "ABCD".contains(input)) {
                        selectedAnswer = input.charAt(0);
                        break;
                    }

                    System.out.println(
                            "Invalid choice! Please enter A, B, C or D."
                    );
                }

                StudentAnswer answer = new StudentAnswer(
                        0,
                        attemptId,
                        question.getQuestionId(),
                        selectedAnswer,
                        false
                );

                studentExamService.submitAnswer(answer);
            }

            int score = resultService.evaluateExam(attemptId);

            System.out.println("\n========== EXAMINATION RESULT ==========");
            System.out.println("Attempt ID: " + attemptId);
            System.out.println("Score: " + score);
            System.out.println("Exam Submitted Successfully!");
            System.out.println("========================================");

        } catch (Exception e) {
            System.out.println("Examination Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {
            new StudentExamWorkflowTest().startStudentExam(1, 1, sc);
        }
    }
}
