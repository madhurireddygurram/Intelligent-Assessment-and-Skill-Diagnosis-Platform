
package com.exam.app;

import com.exam.model.Exam;
import com.exam.model.ExamAttempt;
import com.exam.model.Question;
import com.exam.model.StudentAnswer;

import com.exam.service.ExamService;
import com.exam.service.ExamAttemptService;
import com.exam.service.StudentExamService;
import com.exam.service.ExamResultService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class StudentExamWorkflowTest {

    private final BlockingQueue<String> inputQueue =
            new LinkedBlockingQueue<>();

    public void startStudentExam(int studentId, int examId, Scanner sc) {

        ExamService examService = new ExamService();
        ExamAttemptService attemptService = new ExamAttemptService();
        StudentExamService studentExamService = new StudentExamService();
        ExamResultService resultService = new ExamResultService();

        ScheduledExecutorService scheduler = null;
        ExecutorService inputExecutor = null;

        ScheduledFuture<?> countdown = null;
        ScheduledFuture<?> heartbeat = null;

        int attemptId = -1;
        boolean examFinished = false;

        inputQueue.clear();

        try {

            System.out.println("\n========== AVAILABLE EXAMS ==========");

            List<Exam> exams = examService.getAllExams();

            for (Exam exam : exams) {
                System.out.println(exam);
                System.out.println("--------------------");
            }

            // Start examination.
            attemptId = attemptService.startExam(studentId, examId);

            if (attemptId == -1) {
                System.out.println(
                        "Unable to start exam. Invalid student or exam."
                );
                return;
            }

            if (attemptId == -2) {
                System.out.println(
                        "You have already attempted this examination. Multiple attempts are not allowed."
                );
                return;
            }

            if (attemptId == -3) {
                System.out.println(
                        "This exam is currently unavailable due to its schedule."
                );
                return;
            }

            if (attemptId <= 0) {
                System.out.println("Unable to start examination.");
                return;
            }

            System.out.println("\nExam Started Successfully!");
            System.out.println("Attempt ID: " + attemptId);

            // Retrieve questions.
            List<Question> questions =
                    studentExamService.getExamQuestions(examId);

            if (questions.isEmpty()) {

                System.out.println(
                        "No questions are available. Your attempt will be abandoned."
                );

                attemptService.abandonAttempt(attemptId);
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

            // Start scheduler.
            scheduler = Executors.newScheduledThreadPool(2);
            final int activeAttemptId = attemptId;

            long initialSeconds =
                    attemptService.getRemainingSeconds(attemptId);

            if (initialSeconds <= 0) {

                resultService.autoSubmitIfTimeExpired(attemptId);

                System.out.println("Exam time has expired.");
                return;
            }

            long deadline = System.nanoTime() +
                    TimeUnit.SECONDS.toNanos(initialSeconds);

            AtomicLong remainingSeconds =
                    new AtomicLong(initialSeconds);

            // Countdown timer.
            countdown = scheduler.scheduleAtFixedRate(() -> {

                long remaining = Math.max(
                        0,
                        TimeUnit.NANOSECONDS.toSeconds(
                                deadline - System.nanoTime()
                        )
                );

                remainingSeconds.set(remaining);

            }, 0, 1, TimeUnit.SECONDS);

            // Heartbeat: update activity every 15 seconds.
            heartbeat = scheduler.scheduleAtFixedRate(() -> {

                try {

                    boolean updated =
                           attemptService.updateLastActivity(activeAttemptId);

                    if (!updated) {
                        System.out.println(
                                "\nAttempt is no longer active."
                        );
                    }

                } catch (Exception e) {

                    System.out.println(
                            "\nHeartbeat error: " + e.getMessage()
                    );
                }

            }, 15, 15, TimeUnit.SECONDS);

            // Display questions and collect answers.
            for (Question question : questions) {

                if (examFinished) {
                    break;
                }

                System.out.println(
                        "\n\n" + question.getQuestionText()
                );

                System.out.println("A. " + question.getOptionA());
                System.out.println("B. " + question.getOptionB());
                System.out.println("C. " + question.getOptionC());
                System.out.println("D. " + question.getOptionD());

                boolean answerSaved = false;

                while (!answerSaved) {

                    long remaining = remainingSeconds.get();

                    // Check timer expiry.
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
                            "\rTime Remaining: %02d:%02d | Enter answer (A/B/C/D) or X to exit: ",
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

                    // Explicit exit.
                    if ("X".equals(input)) {

                        boolean abandoned =
                                attemptService.abandonAttempt(attemptId);

                        if (abandoned) {
                            System.out.println(
                                    "\nYou exited the examination. Status: ABANDONED"
                            );
                        } else {
                            System.out.println(
                                    "\nUnable to abandon. The attempt may already be completed or inactive."
                            );
                        }

                        examFinished = true;
                        break;
                    }

                    // Validate answer.
                    if (input.length() != 1 ||
                            !"ABCD".contains(input)) {

                        System.out.println(
                                "\nInvalid choice! Enter A, B, C, D or X."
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
                                "\nAnswer could not be saved. Please try again."
                        );
                    }
                }
            }

            // Stop countdown and heartbeat.
            if (countdown != null) {
                countdown.cancel(false);
            }

            if (heartbeat != null) {
                heartbeat.cancel(false);
            }

            // Submit only if the attempt is still active.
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

                if ("SUBMITTED".equalsIgnoreCase(attempt.getStatus())) {

                    System.out.println(
                            "Exam Submitted Successfully!"
                    );

                } else if ("ABANDONED".equalsIgnoreCase(attempt.getStatus())) {

                    System.out.println(
                            "Examination was abandoned. Another attempt is not allowed."
                    );
                }

                System.out.println(
                        "========================================"
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "\nExamination Error: " + e.getMessage()
            );

            // If an unexpected error occurs, try to abandon
            // the still-active attempt.
            if (attemptId > 0) {

                try {

                    ExamAttempt attempt =
                            attemptService.getAttemptById(attemptId);

                    if (attempt != null &&
                            "IN_PROGRESS".equalsIgnoreCase(
                                    attempt.getStatus())) {

                        attemptService.abandonAttempt(attemptId);
                    }

                } catch (Exception abandonError) {

                    System.out.println(
                            "Could not update attempt status: "
                                    + abandonError.getMessage()
                    );
                }
            }

        } finally {

            if (countdown != null) {
                countdown.cancel(true);
            }

            if (heartbeat != null) {
                heartbeat.cancel(true);
            }

            if (scheduler != null) {
                scheduler.shutdownNow();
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
