# Intelligent Assessment and Skill Diagnosis Platform

A full-stack online examination and assessment platform developed using **Java, Spring Boot, React, and MySQL**. The application provides separate portals for students and administrators, secure examination management, automated evaluation, adaptive question selection, and topic-wise performance analytics.

## Project Overview

The Intelligent Assessment and Skill Diagnosis Platform is designed to make online examinations more structured, secure, and informative.

Students can take examinations, view results, track their examination history, and understand their performance across different topics.

Administrators can manage examinations, questions, schedules, and student performance reports through a dedicated administration portal.

The platform also incorporates a rule-based adaptive assessment mechanism that uses student performance to select questions according to topic-level accuracy and difficulty.

## Key Features

### Student Portal

- Student registration and login.
- Secure session-based authentication.
- Student dashboard with examination information.
- View available and scheduled examinations.
- Take examinations with a countdown timer.
- Submit answers and receive automatically calculated results.
- View examination history.
- Track submitted, ongoing, and abandoned attempts.
- View topic-wise performance analytics.
- Access individual examination results and performance reports.

### Administrator Portal

- Secure administrator authentication.
- Dedicated administrator dashboard.
- Create, update, and manage examinations.
- Configure examination schedules and availability.
- Add, update, and manage questions.
- Organize questions by topic and difficulty.
- Configure correct answers and marks.
- Monitor examination attempts.
- View student performance and examination reports.

## Adaptive Assessment System

The platform includes a **rule-based adaptive question selection mechanism**.

Instead of selecting questions entirely at random, the system uses available student performance information to guide question selection.

### Selection Process

1. The system identifies the student's previous performance in different topics.
2. Topic-wise accuracy is used to identify weaker areas.
3. Questions are selected based on topic performance and configured difficulty rules.
4. Difficulty thresholds guide the selection process.
5. Fallback selection helps maintain question availability when suitable questions are limited.

The objective is to provide a more personalized assessment experience and help identify areas where students need improvement.

**Note:** The adaptive mechanism is implemented using predefined rules and application logic. It is not a trained machine learning model.

## Security Implementation

Security is an important part of the application.

The backend uses Spring Security and additional application-level authorization checks.

### Implemented Security Features

- **BCrypt Password Hashing:** Passwords are hashed using BCrypt instead of being stored as plain text.
- **Session-Based Authentication:** Authenticated users access protected resources through server-managed sessions.
- **Role-Based Access Control (RBAC):** Student and administrator permissions are separated.
- **CSRF Protection:** Cross-Site Request Forgery protection is supported through Spring Security.
- **Student Data Ownership:** Students cannot access another student's examination attempts or results.
- **Protected Administrator APIs:** Student accounts cannot access administrator-only operations.
- **Correct Answer Protection:** Correct answers are not exposed through student-facing question responses.
- **Prepared SQL Statements:** Database queries use prepared statements to reduce SQL injection risks.
- **Error Sanitization:** Internal stack traces and sensitive database details are not exposed through application error responses.

## Examination Management

The examination module manages examination availability, scheduling, question assignment, answer submission, and result calculation.

### Examination Attempt Statuses

| Status | Description |
|---|---|
| IN_PROGRESS | The student has started the examination. |
| SUBMITTED | The examination has been submitted successfully. |
| ABANDONED | The examination was abandoned or closed without normal submission. |

The system supports multiple examination attempts.

Additional examination controls include:

- Examination countdown timer.
- Automatic submission when the examination duration expires.
- Examination end-time validation.
- Inactivity monitoring.
- Attempt ownership validation.
- Prevention of resuming an abandoned examination.
- Answer persistence during an active attempt.

## Topic-Wise Performance Analytics

The analytics module helps students understand their examination performance beyond the overall score.

It provides information such as:

- Topic-wise accuracy.
- Correct and incorrect answers.
- Areas of strength.
- Topics requiring improvement.
- Examination performance history.

Administrators can also review examination and student performance reports.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 26 |
| Backend Framework | Spring Boot 4.0.10 |
| Frontend | React 18 |
| Frontend Build Tool | Vite 5 |
| Database | MySQL |
| Database Access | JDBC |
| Security | Spring Security |
| Password Hashing | BCrypt |
| Build Tool | Apache Maven |
| Testing | JUnit 5 and Mockito |
| Version Control | Git and GitHub |
| Development Environment | Visual Studio Code |

## Application Architecture

The application follows a layered backend architecture.

```text
             React Frontend
                   |
                   |
             REST API Calls
                   |
                   v
          Spring Boot Backend
                   |
                   v
              Controller
                   |
                   v
                Service
                   |
                   v
                  DAO
                   |
                   v
                MySQL
```

### Backend Layers

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses. |
| Service | Contains application business logic. |
| DAO | Executes database operations using JDBC. |
| Model | Represents application data. |
| DTO | Transfers data between application layers. |
| Security | Handles authentication and authorization. |
| Exception | Manages application exceptions and error responses. |

The backend uses JDBC-based database access rather than JPA, Hibernate, or Spring Data JPA.

## Project Structure

```text
Intelligent-Assessment-and-Skill-Diagnosis-Platform/
|
+-- Screenshots/
|
+-- src/
|   +-- main/
|   |   +-- java/com/exam/
|   |   |   +-- controller/
|   |   |   +-- dao/
|   |   |   +-- db/
|   |   |   +-- dto/
|   |   |   +-- exception/
|   |   |   +-- model/
|   |   |   +-- security/
|   |   |   +-- service/
|   |   |
|   |   +-- resources/
|   |
|   +-- test/
|       +-- java/com/exam/service/
|
+-- frontend/
|   +-- src/
|       +-- components/
|       +-- context/
|       +-- hooks/
|       +-- pages/
|       +-- services/
|       +-- styles/
|
+-- pom.xml
+-- README.md
```

## API Overview

The backend provides REST APIs for the following operations:

| API Base Path | Functionality |
|---|---|
| `/api/auth` | Authentication, session management, and logout |
| `/api/students` | Student registration and student operations |
| `/api/admin` | Administrator operations |
| `/api/admin/dashboard` | Administrator dashboard |
| `/api/admin/reports` | Examination and performance reports |
| `/api/exams` | Examination management |
| `/api/questions` | Question management |
| `/api/attempts` | Examination attempts, answers, and submission |
| `/api/student/analytics` | Student topic-wise analytics |

## Database Design

The application uses MySQL with the database name `online_exam_system`.

| Table | Purpose |
|---|---|
| students | Student account information |
| admins | Administrator account information |
| exams | Examination details and schedules |
| questions | Questions, options, topics, and difficulty |
| exam_attempts | Examination attempt records |
| student_answers | Answers submitted by students |
| attempt_questions | Questions assigned to individual attempts |

The `attempt_questions` table stores the questions assigned to each examination attempt along with their display order.

## Installation and Setup

### Prerequisites

- JDK 26
- Apache Maven
- MySQL Server
- Node.js and npm
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/madhurireddygurram/Intelligent-Assessment-and-Skill-Diagnosis-Platform.git
```

### 2. Navigate to the Project

```bash
cd Intelligent-Assessment-and-Skill-Diagnosis-Platform
```

### 3. Create the Database

In MySQL, execute:

```sql
CREATE DATABASE online_exam_system;
```

Configure the required database tables before running the application. A standalone SQL initialization script is not currently included in the repository.

### 4. Configure Database Connectivity

Open:

`src/main/resources/application.properties`

Configure your MySQL credentials:

```properties
spring.application.name=online-examination-system

spring.datasource.url=jdbc:mysql://localhost:3306/online_exam_system
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

server.port=8080
```

Replace the username and password with your local MySQL credentials.

### 5. Run the Backend

From the project root:

```bash
mvn clean install
mvn spring-boot:run
```

Backend URL:

`http://localhost:8080`

### 6. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

`http://localhost:5173`

## Testing

The backend includes automated unit tests using **JUnit 5 and Mockito**.

The test suites cover:

- Administrator service operations.
- Student service operations.
- Examination management.
- Examination attempt lifecycle.
- Result calculation and submission.
- Inactivity detection.
- Question management.
- Adaptive question selection.

Run the backend tests:

```bash
mvn clean test
```

### Latest Verified Backend Test Results

| Test Suite | Tests Passed |
|---|---:|
| AdminServiceTest | 12 |
| AttemptInactivitySchedulerTest | 7 |
| ExamAttemptServiceTest | 28 |
| ExamResultServiceTest | 13 |
| ExamServiceTest | 22 |
| QuestionSelectionServiceTest | 9 |
| QuestionServiceTest | 12 |
| StudentServiceTest | 12 |
| **Total** | **115** |

**115 tests passed — 0 failures, 0 errors.**

The frontend production build was also successfully verified using:

```bash
cd frontend
npm run build
```

## Screenshots

### Landing Page

![Landing Page](Screenshots/Landing-Page.png)

### Student Dashboard

![Student Dashboard](Screenshots/Student-Dashboard.png)

### Available Examinations

![Available Examinations](Screenshots/Available-Exams.png)

### Examination Interface

![Examination Interface](Screenshots/Examination-Interface.png)

### Examination Result

![Examination Result](Screenshots/Exam-Result.png)

### Student Performance Report

![Student Performance Report](Screenshots/Student-Performance-Report.png)

### Administrator Dashboard

![Administrator Dashboard](Screenshots/Admin-Dashboard.png)

### Administrator Question Management

![Administrator Question Management](Screenshots/Admin-Question-Management.png)

## Author

**Madhuri Gurram**

B.Tech – Computer Science and Engineering

GitHub: [madhurireddygurram](https://github.com/madhurireddygurram)

**Project Repository:** [Intelligent Assessment and Skill Diagnosis Platform](https://github.com/madhurireddygurram/Intelligent-Assessment-and-Skill-Diagnosis-Platform)

---

*Built with Java, Spring Boot, React, JDBC, and MySQL.*
