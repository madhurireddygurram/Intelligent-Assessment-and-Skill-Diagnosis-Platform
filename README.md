
# Online Examination & Assessment System

A Java-based console application that allows students to attend online examinations, submit answers, and view their performance. Administrators can manage exams and monitor student results.

## Features

### Student Module
- View available examinations
- Attend MCQ-based examinations
- Automatic answer evaluation and scoring
- View examination history
- View performance reports

### Admin Module
- View registered students
- View available examinations
- Create new examinations
- View student examination results
- View exam-wise performance summaries

## Technologies Used
- Java 26
- MySQL
- JDBC
- Maven
- SQL

## How to Run

1. Clone or download this repository.
2. Configure MySQL database credentials in the database connection class.
3. Create the required database and tables.
4. Open the project in VS Code.
5. Run:

```bash
mvn clean compile
```

6. Start the application:

```bash
mvn exec:java "-Dexec.mainClass=com.exam.app.StudentDashboard"
```

## Project Type
Console-based Java application using JDBC and MySQL.
