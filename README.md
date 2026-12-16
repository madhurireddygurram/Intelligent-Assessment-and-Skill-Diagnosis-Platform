# Intelligent Assessment and Skill Diagnosis Platform

A full-stack examination and assessment platform built with **Java, Spring Boot, React, and MySQL**. The application provides separate student and administrator portals, secure authentication, examination management, adaptive question selection, automated exam evaluation, and topic-wise performance analysis.

The platform is designed to make online examinations more structured, secure, and informative by combining examination workflows with performance-based assessment.

---

## Project Overview

The Intelligent Assessment and Skill Diagnosis Platform is a web-based application that allows administrators to manage examinations and students to participate in assessments through a dedicated portal.

The system supports the complete examination workflow, including:

- Student registration and authentication.
- Administrator authentication and examination management.
- Question creation and management.
- Scheduled and active examinations.
- Timed examination attempts.
- Automatic submission and evaluation.
- Examination history and result generation.
- Topic-wise performance analysis.

The application follows a layered backend architecture, with the React frontend communicating with the Spring Boot backend through REST APIs.

---

## Key Features

### 1. Student Portal

- Secure student login and session management.
- View available examinations.
- View examination schedules and details.
- Participate in timed examinations.
- Navigate through examination questions.
- Submit examination responses.
- View examination results and previous attempts.
- Access performance reports and topic-wise analysis.

### 2. Administrator Portal

- Secure administrator authentication.
- Access a dedicated administration dashboard.
- Manage examination records.
- Create, update, and manage questions.
- Configure examination details and schedules.
- Activate or deactivate examinations.
- View examination and student performance information.

### 3. Adaptive Assessment

The platform incorporates rule-based adaptive assessment functionality to support a more structured evaluation process.

- Uses assessment and performance-related information to support question selection.
- Organizes questions using topic information.
- Supports topic-wise assessment and performance analysis.

*The adaptive assessment functionality is implemented using application logic; it should not be confused with a trained machine-learning model.*

### 4. Examination Management

- Timed examination sessions.
- Examination availability based on active status and configured schedules.
- Automatic submission when the examination duration expires.
- Automatic submission when the examination end time is reached.
- Tracking of examination attempt status.
- Support for multiple attempts.
- Examination history with attempt-status filtering.

### 5. Examination Security

Security is an important part of the application.

- Spring Security-based authentication.
- Password hashing using BCrypt.
- Session-based authentication.
- Role-based access for students and administrators.
- Protected backend endpoints.
- Students cannot access administrator-only functionality.
- Students cannot access another student's examination data.
- Correct answers are not exposed through student-facing question responses.
- Examination attempts are not resumed after the student exits the examination.
- Browser-tab visibility changes are handled by the examination workflow.
- Inactive examination attempts are handled through scheduled backend processing.

### 6. Performance Analysis

- Examination result generation.
- Score calculation.
- Examination history.
- Topic-wise performance information.
- Student performance reports to help identify areas of strength and improvement.

---

## Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 26 |
| Backend Framework | Spring Boot 4.0.10 |
| Backend Architecture | Controller-Service-DAO |
| Database | MySQL |
| Database Connectivity | JDBC |
| Security | Spring Security |
| Password Security | BCrypt |
| Frontend | React 18 |
| Build Tool | Maven |
| Frontend Build Tool | Vite |
| HTTP Client | Axios |
| Routing | React Router |
| Testing | JUnit 5, Mockito |
| Version Control | Git and GitHub |
| Development Environment | Visual Studio Code |

---

## Application Architecture

The application follows a layered architecture that separates frontend presentation, backend request handling, business logic, database operations, and data storage.

```text
                 STUDENT / ADMINISTRATOR
                           |
                           v
                    REACT FRONTEND
                           |
                           v
                    REST API REQUESTS
                           |
                           v
                  SPRING BOOT BACKEND
                           |
             +-------------+-------------+
             |             |             |
             v             v             v
        CONTROLLER      SERVICE       SECURITY
             |             |             |
             +-------------+-------------+
                           |
                           v
                       DAO LAYER
                           |
                           v
                     JDBC CONNECTION
                           |
                           v
                       MYSQL DATABASE
```

### Backend Layers

**Controller Layer**

- Handles incoming HTTP requests.
- Exposes REST API endpoints.
- Connects frontend requests with backend services.

**Service Layer**

- Contains application business logic.
- Handles examination workflows.
- Manages authentication-related operations and result processing.
- Applies examination rules and validation.

**DAO Layer**

- Handles database operations.
- Executes SQL queries using JDBC.
- Separates database access from business logic.

**Security Layer**

- Configures Spring Security.
- Handles authentication and authorization.
- Manages user roles and protected resources.
- Supports secure session-based access.

---

## Project Structure

```text
Intelligent-Assessment-and-Skill-Diagnosis-Platform/
|
|-- src/
|   |-- main/
|   |   |-- java/
|   |   |   |-- com/
|   |   |       |-- exam/
|   |   |           |-- controller/
|   |   |           |-- service/
|   |   |           |-- dao/
|   |   |           |-- model/
|   |   |           |-- security/
|   |   |           |-- config/
|   |   |
|   |   |-- resources/
|   |       |-- application.properties
|   |
|   |-- test/
|       |-- java/
|           |-- com/
|               |-- exam/
|                   |-- service/
|
|-- frontend/
|   |-- src/
|   |   |-- components/
|   |   |-- pages/
|   |   |-- context/
|   |   |-- services/
|   |   |-- assets/
|   |
|   |-- public/
|   |-- package.json
|   |-- vite.config.js
|
|-- Screenshots/
|
|-- pom.xml
|-- README.md
```

---

## Security Implementation

The application uses Spring Security to protect backend resources and manage authenticated sessions.

### Authentication

- User credentials are verified by the backend.
- Passwords are stored using BCrypt hashing rather than plain text.
- Authentication is managed through server-side security sessions.
- The authenticated user's identity and role are used to authorize protected operations.

### Authorization

The application separates student and administrator access.

| Functionality | Student | Administrator |
|---|---|---|
| Student portal | Yes | No |
| Administrator portal | No | Yes |
| View available examinations | Yes | As permitted |
| Attempt examinations | Yes | No |
| Manage questions | No | Yes |
| Manage examinations | No | Yes |
| View own examination results | Yes | As permitted |
| Access another student's private attempt | No | As permitted by administrative functionality |

### Examination Data Protection

- Correct answers are excluded from student-facing question responses.
- Students are restricted from accessing another student's examination attempts.
- Backend authorization checks protect examination-related resources.

---

## Examination Attempt Management

The platform maintains examination attempt information and tracks the state of each attempt.

The supported attempt statuses include:

| Status | Description |
|---|---|
| `IN_PROGRESS` | The examination attempt is currently active. |
| `SUBMITTED` | The examination has been submitted. |
| `ABANDONED` | The examination attempt was ended without normal submission. |

The examination workflow also includes:

- Automatic submission when the examination duration expires.
- Automatic submission when the examination schedule ends.
- Inactivity monitoring through a scheduled backend process.
- Handling of examination exit and browser-tab visibility changes.
- Prevention of resuming an ended examination attempt.

---

## Database Design

The application uses MySQL as its relational database.

The database manages information related to users, examinations, questions, attempts, student responses, and examination results.

Core database entities include:

- **Users:** Stores user account and authentication-related information.
- **Examinations:** Stores examination details, availability, and scheduling information.
- **Questions:** Stores question content, answer options, marks, correct-answer information, and topic details.
- **Exam Attempts:** Tracks individual student examination attempts and their statuses.
- **Student Answers:** Stores student responses associated with examination attempts and questions.
- **Examination Results:** Stores examination evaluation and result information.

Database operations are implemented through JDBC and the DAO layer.

---

## API Overview

The Spring Boot backend exposes REST APIs for the frontend.

The API functionality is organized around the following application modules:

| Module | Responsibility |
|---|---|
| Authentication | Login, logout, and authenticated-user information |
| Students | Student-related operations |
| Administrators | Administrator functionality |
| Examinations | Examination management and availability |
| Questions | Question management and retrieval |
| Examination Attempts | Starting, tracking, and submitting attempts |
| Student Answers | Saving examination responses |
| Results | Result generation and retrieval |
| Performance | Performance and topic-wise analysis |

The frontend communicates with these APIs using Axios.

---

## Testing

Backend testing is implemented using **JUnit 5 and Mockito**.

The project includes tests covering important service-layer functionality, including:

- Administrator service operations.
- Examination attempt management.
- Examination result processing.
- Attempt inactivity scheduling.

**Latest recorded backend test result:**

| Metric | Result |
|---|---:|
| Tests executed | 115 |
| Failures | 0 |
| Errors | 0 |

The frontend production build was also verified successfully using Vite.

---

## Installation and Setup

### Prerequisites

Install the following before running the application:

- Java Development Kit (JDK) 26
- Apache Maven
- MySQL Server
- Node.js and npm
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/madhurireddygurram/Intelligent-Assessment-and-Skill-Diagnosis-Platform.git
```

```bash
cd Intelligent-Assessment-and-Skill-Diagnosis-Platform
```

### 2. Configure the Database

Create the MySQL database:

```sql
CREATE DATABASE online_exam_system;
```

Configure the database connection in:

```text
src/main/resources/application.properties
```

Update the database URL, username, and password according to your local MySQL configuration.

### 3. Run the Backend

From the project root directory:

```bash
mvn clean install
```

Start the Spring Boot application:

```bash
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

### 4. Run the Frontend

Open a separate terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm run dev
```

Open the local frontend URL displayed by Vite, usually:

```text
http://localhost:5173
```

---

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

---

## Future Enhancements

- More advanced adaptive question-selection strategies.
- Expanded topic-wise skill diagnosis.
- Additional examination analytics and reporting.
- Enhanced assessment and learning recommendations.
- Further improvements to examination security and monitoring.

---

## Author

**Madhuri Gurram**

B.Tech – Computer Science and Engineering

Sri Indu College of Engineering and Technology

GitHub: [madhurireddygurram](https://github.com/madhurireddygurram)

Project Repository: [Intelligent Assessment and Skill Diagnosis Platform](https://github.com/madhurireddygurram/Intelligent-Assessment-and-Skill-Diagnosis-Platform)

---

*Developed as a full-stack academic project using Java, Spring Boot, React, and MySQL.*
