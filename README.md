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
Online-Examination-System/
â”‚
â”œâ”€â”€ Screenshots/
â”‚
â”œâ”€â”€ src/
â”‚   â”œâ”€â”€ main/
â”‚   â”‚   â”œâ”€â”€ java/com/exam/
â”‚   â”‚   â”‚   â”œâ”€â”€ controller/
â”‚   â”‚   â”‚   â”œâ”€â”€ dao/
â”‚   â”‚   â”‚   â”œâ”€â”€ db/
â”‚   â”‚   â”‚   â”œâ”€â”€ dto/
â”‚   â”‚   â”‚   â”œâ”€â”€ exception/
â”‚   â”‚   â”‚   â”œâ”€â”€ model/
â”‚   â”‚   â”‚   â”œâ”€â”€ security/
â”‚   â”‚   â”‚   â””â”€â”€ service/
â”‚   â”‚   â”‚
â”‚   â”‚   â””â”€â”€ resources/
â”‚   â”‚
â”‚   â””â”€â”€ test/
â”‚       â””â”€â”€ java/com/exam/service/
â”‚
â”œâ”€â”€ frontend/
â”‚   â””â”€â”€ src/
â”‚       â”œâ”€â”€ components/
â”‚       â”œâ”€â”€ context/
â”‚       â”œâ”€â”€ hooks/
â”‚       â”œâ”€â”€ pages/
â”‚       â”œâ”€â”€ services/
â”‚       â””â”€â”€ styles/
â”‚
â”œâ”€â”€ pom.xml
â””â”€â”€ README.md
```

## API Overview

The backend provides REST APIs for the following operations:

| API Base Path | Functionality |
|---|---|
| `/api/auth` | Authentication, session management and logout |
| `/api/students` | Student registration and student operations |
| `/api/admin` | Administrator operations |
| `/api/admin/dashboard` | Administrator dashboard |
| `/api/admin/reports` | Examination and performance reports |
| `/api/exams` | Examination management |
| `/api/questions` | Question management |
| `/api/attempts` | Examination attempts, answers and submission |
| `/api/student/analytics` | Student topic-wise analytics |

## Database Design

The application uses MySQL with the database name `online_exam_system`.

| Table | Purpose |
|---|---|
| students | Student account information |
| admins | Administrator account information |
| exams | Examination details and schedules |
| questions | Questions, options, topics and difficulty |
| exam_attempts | Examination attempt records |
| student_answers | Answers submitted by students |
| attempt_questions | Questions assigned to individual attempts |

The `attempt_questions` table stores the questions assigned to each attempt along with their display order.

## Installation and Setup

### Prerequisites

- JDK 26
- Apache Maven
- MySQL Server
- Node.js and npm
- Git

### 1. Clone the repository

```bash
git clone https://github.com/madhurireddygurram/Online-Examination-System.git
```

### 2. Navigate to the project

```bash
cd Online-Examination-System
```

### 3. Create the database

In MySQL, execute:

```sql
CREATE DATABASE online_exam_system;
```

Configure the required database tables before running the application. A standalone SQL initialization script is not currently included in the repository.

### 4. Configure database connectivity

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

### 5. Run the backend

From the project root:

```bash
mvn clean install
mvn spring-boot:run
```

Backend URL: `http://localhost:8080`

### 6. Run the frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

## Testing

The backend includes automated unit tests using **JUnit 5 and Mockito**.

The test suites cover:

- Administrator and student service operations.
- Examination creation and management.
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

**115 tests passed â€” 0 failures, 0 errors.**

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

B.Tech - Computer Science and Engineering

GitHub: [madhurireddygurram](https://github.com/madhurireddygurram)

**Project Repository:** [Online Examination & Assessment System](https://github.com/madhurireddygurram/Online-Examination-System)

---

*Built with Java, Spring Boot, React, JDBC, and MySQL.*

