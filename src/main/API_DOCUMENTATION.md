
# Online Examination System - API Documentation

## 1. Project Overview

Backend: Java Spring Boot
Database: MySQL
API Style: REST API
Port: 8080
Base URL: http://localhost:8080

## 2. Student APIs

### Register Student
POST /api/students/register

Request:
{
  "name": "Student Name",
  "email": "student@gmail.com",
  "password": "student123"
}

### Student Login
POST /api/students/login

Request:
{
  "email": "student@gmail.com",
  "password": "student123"
}

### Get All Students
GET /api/students

### Get Student By ID
GET /api/students/{id}

## 3. Admin APIs

### Admin Registration
POST /api/admin/register

Request:
{
  "name": "Admin Name",
  "email": "admin@gmail.com",
  "password": "admin123"
}

### Admin Login
POST /api/admin/login

Request:
{
  "email": "admin@gmail.com",
  "password": "admin123"
}

### Admin Dashboard
GET /api/admin/dashboard/summary

### Admin Results
GET /api/admin/reports/results

### Exam Performance
GET /api/admin/reports/performance

## 4. Exam APIs

### Create Exam
POST /api/exams

Request:
{
  "examName": "Java Test",
  "description": "Java Programming",
  "durationMinutes": 30,
  "totalMarks": 20
}

### Get All Exams
GET /api/exams

### Get Exam By ID
GET /api/exams/{id}

## 5. Question APIs

### Add Question
POST /api/questions

Request:
{
  "examId": 1,
  "questionText": "What is Java?",
  "optionA": "Programming Language",
  "optionB": "Database",
  "optionC": "Operating System",
  "optionD": "Browser",
  "correctOption": "A",
  "marks": 2
}

### Get Questions By Exam
GET /api/questions/exam/{examId}

## 6. Examination APIs

### Start Exam
POST /api/attempts/start

Request:
{
  "studentId": 1,
  "examId": 1
}

### Get Attempt Details
GET /api/attempts/{attemptId}

### Get Exam Questions
GET /api/attempts/{attemptId}/questions

### Submit Answer
POST /api/attempts/answers

Request:
{
  "attemptId": 1,
  "questionId": 1,
  "selectedOption": "A"
}

### Get Remaining Time
GET /api/attempts/{attemptId}/time

### Submit Exam
POST /api/attempts/{attemptId}/submit

### Get Student Exam History
GET /api/attempts/student/{studentId}

## 7. Important Notes

- All request and response data use JSON.
- Content-Type: application/json
- Backend runs on port 8080.
- Student questions must not expose correct answers.
- Students can view their own examination history.
- Admin can manage exams, questions, students and reports.
- Login currently returns student/admin details.
- Authentication and role-based authorization still need to be implemented before public deployment.
