package com.exam.app;

import com.exam.model.Student;

public class Main {

    public static void main(String[] args) {

        Student student = new Student(
                1,
                "Ravi",
                "ravi@gmail.com",
                "pass123"
        );

        System.out.println(student);

        System.out.println("\nUpdating student name...");

        student.setName("Rahul");

        System.out.println(student.getName());
    }
}