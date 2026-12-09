package com.exam.app;

import com.exam.model.Exam;
import com.exam.model.ExamAttempt;
import com.exam.model.Question;
import com.exam.model.StudentAnswer;

import com.exam.service.ExamService;
import com.exam.service.ExamAttemptService;
import com.exam.service.StudentExamService;
import com.exam.service.ExamResultService;

import java.util.List;
import java.util.Scanner;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

public class StudentExamWorkflowTest {

    private final BlockingQueue<String> inputQueue =
            new LinkedBlockingQueue<>();

    public void startStudentExam(int studentId, int examId, Scanner sc) {

        ExamService examService = new ExamService();
        ExamAttemptService attemptService = new ExamAttemptService();
        StudentExamService studentExamService = new StudentExamService();
        ExamResultService resultService = new ExamResultService();

        ScheduledExecutorService timer = null;
        ExecutorService inputExecutor = null;

        AtomicReference<String> latestInput = new AtomicReference<>();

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
                System.out.println("No questions available.");
                return;
            }

            // Read keyboard input in a separate thread.
            inputExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread thread = new Thread(r);
                thread.setDaemon(true);
                return thread;
            });

            inputExecutor.submit(() -> {
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        if (!sc.hasNextLine()) {
                            break;
                        }

                        inputQueue.put(sc.nextLine());

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            });

            // Start countdown scheduler.
            timer = Executors.newSingleThreadScheduledExecutor();

            long initialSeconds =
                    attemptService.getRemainingSeconds(attemptId);

            if (initialSeconds <= 0) {
                resultService.autoSubmitIfTimeExpired(attemptId);
                System.out.println("Exam time has expired.");
                return;
            }

            long deadline = System.nanoTime() +
                    TimeUnit.SECONDS.toNanos(initialSeconds);

            AtomicReference<Long> remainingSeconds =
                    new AtomicReference<>(initialSeconds);

            ScheduledFuture<?> countdown = timer.scheduleAtFixedRate(() -> {
                long remaining = Math.max(
                        0,
                        TimeUnit.NANOSECONDS.toSeconds(
                                deadline - System.nanoTime()
                        )
                );

                remainingSeconds.set(remaining);

            }, 0, 1, TimeUnit.SECONDS);

            boolean examFinished = false;

            for (Question question : questions) {

                if (examFinished) {
                    break;
                }

                System.out.println("\n\n" + question.getQuestionText());
                System.out.println("A. " + question.getOptionA());
                System.out.println("B. " + question.getOptionB());
                System.out.println("C. " + question.getOptionC());
                System.out.println("D. " + question.getOptionD());

                boolean answerSaved = false;

                while (!answerSaved) {

                    long remaining = remainingSeconds.get();

                    if (remaining <= 0) {
                        System.out.println(
                                "\nTime is up! Automatically submitting exam..."
                        );

                        resultService.autoSubmitIfTimeExpired(attemptId);
                        examFinished = true;
                        break;
                    }

                    long minutes = remaining / 60;
                    long seconds = remaining % 60;

                    System.out.printf(
                            "\rTime Remaining: %02d:%02d | Enter answer (A/B/C/D): ",
                            minutes,
                            seconds
                    );

                    System.out.flush();

                    String input = inputQueue.poll(
                            1,
                            TimeUnit.SECONDS
                    );

                    if (input == null) {
                        continue;
                    }

                    input = input.trim().toUpperCase();

                    if (input.length() != 1 ||
                            !"ABCD".contains(input)) {

                        System.out.println(
                                "\nInvalid choice! Enter A, B, C or D."
                        );

                        continue;
                    }

                    StudentAnswer answer = new StudentAnswer(
                            0,
                            attemptId,
                            question.getQuestionId(),
                            input.charAt(0),
                            false
                    );

                    answerSaved =
                            studentExamService.submitAnswer(answer);

                    if (!answerSaved) {

                        ExamAttempt attempt =
                                attemptService.getAttemptById(attemptId);

                        if (attempt == null ||
                                !"IN_PROGRESS".equalsIgnoreCase(
                                        attempt.getStatus())) {

                            examFinished = true;
                            break;
                        }

                        System.out.println(
                                "\nAnswer could not be saved."
                        );
                    }
                }
            }

            countdown.cancel(false);

            // Stop countdown and submit remaining exam.
            ExamAttempt attempt =
                    attemptService.getAttemptById(attemptId);

            if (attempt != null &&
                    "IN_PROGRESS".equalsIgnoreCase(attempt.getStatus())) {

                boolean autoSubmitted =
                        resultService.autoSubmitIfTimeExpired(attemptId);

                if (!autoSubmitted) {
                    resultService.evaluateExam(attemptId);
                }
            }

            // Display final result.
            attempt = attemptService.getAttemptById(attemptId);

            if (attempt != null) {

                System.out.println(
                        "\n\n========== EXAMINATION RESULT =========="
                );

                System.out.println("Attempt ID: " + attemptId);
                System.out.println("Score: " + attempt.getScore());
                System.out.println("Status: " + attempt.getStatus());

                System.out.println(
                        "Exam Submitted Successfully!"
                );

                System.out.println(
                        "========================================"
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "\nExamination Error: " + e.getMessage()
            );

        } finally {

            if (timer != null) {
                timer.shutdownNow();
            }

            if (inputExecutor != null) {
                inputExecutor.shutdownNow();
            }
        }
    }

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            new StudentExamWorkflowTest()
                    .startStudentExam(1, 1, sc);
        }
    }
}
