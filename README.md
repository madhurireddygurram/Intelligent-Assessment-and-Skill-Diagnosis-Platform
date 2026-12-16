# Intelligent Assessment and Skill Diagnosis Platform

A full-stack online examination and assessment platform developed using **Java, Spring Boot, React, and MySQL**. The application provides separate portals for students and administrators, secure examination management, automated evaluation, and topic-wise performance analytics.

It also features a **rule-based adaptive assessment mechanism** that selects questions based on students' previous examination performance.

## Project Overview

The platform aims to make online examinations more structured, secure, and performance-oriented.

Students can attend timed examinations, view results, track their examination history, and identify areas for improvement. Administrators can manage examinations, questions, students, and performance reports through a dedicated portal.

## Key Features

### Student Portal
- Student registration and secure login.
- View available examinations and instructions.
- Attend timed multiple-choice examinations.
- Navigate between questions and save answers.
- Automatic submission when examination time expires.
- View examination results and previous attempts.
- Filter examination history by attempt status.
- View topic-wise performance analytics.
- Attend adaptive assessments.

### Administrator Portal
- Secure administrator authentication.
- Dashboard with student and examination information.
- Create, update, and manage examinations.
- Schedule and activate/deactivate examinations.
- Create and manage questions.
- Assign topics and difficulty levels to questions.
- Enable adaptive assessment for examinations.
- View student information and examination results.
- Access performance and topic-wise reports.

## Adaptive Assessment System

The platform includes a rule-based adaptive question selection mechanism that adjusts question selection according to a student's previous performance.

### Selection Process

1. For the first attempt, the system randomly selects 20 questions because no previous performance data is available.
2. For subsequent attempts, it analyses previous topic-wise accuracy.
3. Topics with accuracy below 70% are identified as weaker areas.
4. The system attempts to select:
   - 12 questions from weaker topics.
   - 8 questions from other topics.
5. Question difficulty is selected based on performance:

| Topic Accuracy | Preferred Difficulty |
|---|---|
| Below 40% | Easy |
| 40% to below 70% | Medium |
| 70% and above | Hard |

6. If the preferred difficulty does not have enough questions, the system uses other available difficulty levels as fallbacks.
7. Selected question IDs and their display order are stored for each examination attempt.

**Note:** The adaptive mechanism uses predefined performance-based rules; it does not use a trained machine-learning model.

## Security Implementation

Security is implemented at the backend using Spring Security.

- **BCrypt password hashing:** Passwords are hashed before being stored.
- **Session-based authentication:** Authenticated users maintain a server-managed session.
- **Role-based access control:** Student and administrator permissions are handled separately.
- **Backend authorization:** Students cannot access administrator-protected operations.
- **Ownership validation:** Students cannot access another student's examination attempts.
- **CSRF protection:** Configured for session-based requests.
- **Answer protection:** Correct answers are not exposed through student-facing question responses.
- **Prepared statements:** Used for database operations.
- **Centralized exception handling:** Provides structured API error responses.

## Examination Management

The examination workflow includes:

1. Student login and examination selection.
2. Examination attempt creation.
3. Question assignment to the attempt.
4. Answer submission and saving.
5. Timer and activity monitoring.
6. Automatic submission when the permitted duration expires.
7. Inactivity detection and abandoned-attempt handling.
8. Result calculation and storage.
9. Result and examination history access.

### Examination Attempt Statuses

| Status | Description |
|---|---|
| IN_PROGRESS | Examination is active |
| SUBMITTED | Examination has been submitted |
| ABANDONED | Examination was abandoned |

Multiple examination attempts are supported.

The backend also uses database transactions and row-level locking during result processing.

## Topic-Wise Performance Analytics

The application evaluates student performance across individual question topics, such as Java Basics, OOP Concepts, Collections, Exception Handling, JDBC, and SQL Basics.

Performance is classified as follows:

| Accuracy | Classification |
|---|---|
| 70% and above | Strong |
| 40% to below 70% | Developing |
| Below 40% | Needs Improvement |

These insights help students identify areas requiring improvement and support adaptive question selection.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 26 | Backend development |
| Spring Boot 4.0.10 | Backend framework |
| Spring Security | Authentication and authorization |
| Spring JDBC | Database connectivity and operations |
| MySQL | Relational database |
| SQL | Database queries |
| React 18 | Frontend development |
| React Router | Frontend navigation |
| Axios | API communication |
| HTML5, CSS3, JavaScript | Frontend development |
| Maven | Backend build and dependency management |
| Vite | Frontend development and build |
| JUnit 5 | Unit testing |
| Mockito | Dependency mocking |
| Git and GitHub | Version control |

## Application Architecture

The backend follows a layered architecture.

```text
             REACT FRONTEND
                    |
                AXIOS / HTTP
                    |
            SPRING BOOT REST API
                    |
          -----------------------
          |          |          |
      CONTROLLER  SECURITY     DTO
          |
        SERVICE
          |
          DAO
          |
      SPRING JDBC
          |
         MYSQL
```

### Backend Layers

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| Service | Implements business logic |
| DAO | Performs database operations |
| Model | Represents application entities |
| DTO | Transfers request and response data |
| Security | Manages authentication and authorization |
| Exception | Handles application exceptions |

The backend uses JDBC-based database access rather than JPA or Hibernate.

## Project Structure

```text
Intelligent-Assessment-and-Skill-Diagnosis-Platform/
│
├── Screenshots/
│
├── src/
│   ├── main/
│   │   ├── java/com/exam/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── db/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── security/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │
│   └── test/
│       └
