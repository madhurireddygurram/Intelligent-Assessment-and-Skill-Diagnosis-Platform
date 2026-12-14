
package com.exam.app;

import com.exam.model.Question;
import com.exam.service.QuestionService;

import java.sql.SQLException;

public class QuestionCreationTest {

    public static void main(String[] args) {

        QuestionService questionService = new QuestionService();

        Question question = new Question(
                0,
                1,
                "Which keyword is used to inherit a class in Java?",
                "Java Inheritance",
                "implements",
                "extends",
                "inherits",
                "super",
                'B',
                2
        );

        try {
            boolean added = questionService.addQuestion(question);

            if (added) {
                System.out.println("Question Added Successfully!");
                System.out.println("Question ID: " + question.getQuestionId());
            } else {
                System.out.println("Question Addition Failed!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error!");
            e.printStackTrace();
        }
    }
}
