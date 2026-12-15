
package com.exam.service;

import com.exam.dao.QuestionDAO;
import com.exam.dao.TopicAnalyticsDAO;
import com.exam.dto.TopicPerformanceResponse;
import com.exam.model.Exam;
import com.exam.model.Question;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class QuestionSelectionService {

    private static final int ADAPTIVE_QUESTION_COUNT = 20;
    private static final int WEAK_TOPIC_COUNT = 12;
    private static final int OTHER_TOPIC_COUNT = 8;

    private final QuestionDAO questionDAO;
    private final TopicAnalyticsDAO topicAnalyticsDAO;

    public QuestionSelectionService() {
        this(new QuestionDAO(), new TopicAnalyticsDAO());
    }

    public QuestionSelectionService(
            QuestionDAO questionDAO,
            TopicAnalyticsDAO topicAnalyticsDAO) {

        this.questionDAO = questionDAO;
        this.topicAnalyticsDAO = topicAnalyticsDAO;
    }

    public List<Integer> selectQuestionIds(
            int studentId,
            Exam exam) throws SQLException {

        List<Question> questions =
                questionDAO.getQuestionsByExamId(exam.getExamId());

        if (questions.isEmpty()) {
            return Collections.emptyList();
        }

        // Standard exams continue using every available question.
        if (!exam.isAdaptiveEnabled()) {
            return questions.stream()
                    .map(Question::getQuestionId)
                    .toList();
        }

        // Adaptive exams require at least 20 questions.
        if (questions.size() < ADAPTIVE_QUESTION_COUNT) {
            return Collections.emptyList();
        }

        List<TopicPerformanceResponse> performance =
                topicAnalyticsDAO.getStudentTopicPerformanceForExam(
                        studentId,
                        exam.getExamId()
                );

        Collections.shuffle(questions);

        // First attempt: no previous performance to personalize with.
        if (performance.isEmpty()) {
            return questions.stream()
                    .limit(ADAPTIVE_QUESTION_COUNT)
                    .map(Question::getQuestionId)
                    .toList();
        }

        Map<String, Double> accuracyByTopic = new HashMap<>();

        for (TopicPerformanceResponse result : performance) {
            accuracyByTopic.put(
                    normalizeTopic(result.topic()),
                    result.accuracy()
            );
        }

        List<Question> weakTopicQuestions = new ArrayList<>();
        List<Question> otherTopicQuestions = new ArrayList<>();

        for (Question question : questions) {

            Double accuracy = accuracyByTopic.get(
                    normalizeTopic(question.getTopic())
            );

            if (accuracy != null && accuracy < 70.0) {
                weakTopicQuestions.add(question);
            } else {
                otherTopicQuestions.add(question);
            }
        }

        List<Question> selected = new ArrayList<>();
        Set<Integer> selectedIds = new HashSet<>();

        // First target: 12 questions from weak topics.
        addQuestions(
                selected,
                selectedIds,
                selectByDifficulty(
                        weakTopicQuestions,
                        WEAK_TOPIC_COUNT,
                        accuracyByTopic
                ),
                WEAK_TOPIC_COUNT
        );

        // Second target: 8 questions from other topics.
        addQuestions(
                selected,
                selectedIds,
                selectByDifficulty(
                        otherTopicQuestions,
                        OTHER_TOPIC_COUNT,
                        accuracyByTopic
                ),
                OTHER_TOPIC_COUNT
        );

        // Fill any remaining places if either group was too small.
        if (selected.size() < ADAPTIVE_QUESTION_COUNT) {

            List<Question> remaining = questions.stream()
                    .filter(q -> !selectedIds.contains(q.getQuestionId()))
                    .toList();

            List<Question> additional = selectByDifficulty(
                    remaining,
                    ADAPTIVE_QUESTION_COUNT - selected.size(),
                    accuracyByTopic
            );

            addQuestions(
                    selected,
                    selectedIds,
                    additional,
                    ADAPTIVE_QUESTION_COUNT - selected.size()
            );
        }

        // Randomize the final display order.
        Collections.shuffle(selected);

        return selected.stream()
                .map(Question::getQuestionId)
                .toList();
    }

    private List<Question> selectByDifficulty(
            List<Question> pool,
            int required,
            Map<String, Double> accuracyByTopic) {

        List<Question> preferred = new ArrayList<>();
        List<Question> fallback = new ArrayList<>();

        for (Question question : pool) {

            String expectedDifficulty = getExpectedDifficulty(
                    accuracyByTopic.get(
                            normalizeTopic(question.getTopic())
                    )
            );

            if (expectedDifficulty.equalsIgnoreCase(
                    question.getDifficulty())) {

                preferred.add(question);
            } else {
                fallback.add(question);
            }
        }

        Collections.shuffle(preferred);
        Collections.shuffle(fallback);

        List<Question> result = new ArrayList<>();

        for (Question question : preferred) {
            if (result.size() >= required) {
                break;
            }
            result.add(question);
        }

        for (Question question : fallback) {
            if (result.size() >= required) {
                break;
            }
            result.add(question);
        }

        return result;
    }

    private void addQuestions(
            List<Question> selected,
            Set<Integer> selectedIds,
            List<Question> candidates,
            int limit) {

        for (Question question : candidates) {

            if (selected.size() >= ADAPTIVE_QUESTION_COUNT ||
                    limit <= 0) {
                break;
            }

            if (selectedIds.add(question.getQuestionId())) {
                selected.add(question);
                limit--;
            }
        }
    }

    private String getExpectedDifficulty(Double accuracy) {

        if (accuracy == null) {
            return "MEDIUM";
        }

        if (accuracy < 40.0) {
            return "EASY";
        }

        if (accuracy < 70.0) {
            return "MEDIUM";
        }

        return "HARD";
    }

    private String normalizeTopic(String topic) {

        if (topic == null || topic.isBlank()) {
            return "uncategorized";
        }

        return topic.trim().toLowerCase();
    }
}
