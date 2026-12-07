# Online Examination & Assessment System

A Java-based console application designed to simplify online examinations through automated evaluation, student performance tracking, and administrative exam management.

## Overview

The Online Examination & Assessment System provides separate modules for students and administrators. Students can attend multiple-choice examinations, receive automatically calculated scores, and track their performance. Administrators can manage examinations and monitor student results.

## Features

### Student Module
- View all available examinations
- Attend MCQ-based examinations
- Submit answers interactively
- Automatic answer evaluation and score calculation
- View examination history
- View individual performance reports

### Admin Module
- View total registered students
- View student details
- View total available examinations
- View all examinations
- Create new examinations
- View all student examination results
- View exam-wise performance summaries

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| MySQL | Database management |
| JDBC | Database connectivity |
| Maven | Project and dependency management |
| SQL | Data storage and retrieval |

## Project Structure

```text
src/
 └── main/
     └── java/
         └── com/exam/
             ├── app/
             ├── dao/
             ├── model/
             └── service/
```

- **app:** Application entry points and dashboards
- **dao:** Database access operations
- **model:** Application data models
- **service:** Examination and evaluation logic

## How to Run

### Prerequisites
- Java Development Kit
- MySQL Server
- Apache Maven
- Visual Studio Code or another Java IDE

### Setup

1. Clone the repository:

```bash
git clone https://github.com/madhurireddygurram/Online-Examination-System.git
```

2. Open the project directory:

```bash
cd Online-Examination-System
```

3. Create the required MySQL database and tables.

4. Configure your MySQL connection credentials in the project's database connection class.

5. Compile the project:

```bash
mvn clean compile
```

### Run Student Dashboard

```bash
mvn exec:java "-Dexec.mainClass=com.exam.app.StudentDashboard"
```

### Run Admin Dashboard

```bash
mvn exec:java "-Dexec.mainClass=com.exam.app.AdminDashboard"
```

## Future Enhancements

- Multiple questions per examination
- Examination timer and automatic submission
- Secure user authentication and password hashing
- Admin and student login integration
- Improved user interface
- Detailed examination analytics

## Author

**Madhuri Reddy**

GitHub: [madhurireddygurram](https://github.com/madhurireddygurram)

---

*Developed as a Java application demonstrating object-oriented programming, JDBC integration, database management, and application development.*
