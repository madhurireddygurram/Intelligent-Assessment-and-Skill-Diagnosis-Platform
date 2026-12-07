# Online Examination & Assessment System

The **Online Examination & Assessment System** is a Java-based application designed to simplify online examination management. It provides separate modules for students and administrators, allowing students to attend MCQ-based examinations, receive automatically calculated scores, and track their performance. Administrators can create examinations, manage examination records, and monitor student results.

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

## Screenshots

### Student Dashboard

![Student Dashboard](Screenshots/Student-Dashboard.png)

### Available Examinations

![Available Exams](Screenshots/Available-Exams.png)

### Examination Result

![Examination Result](Screenshots/Exam-Result.png)

### Student Performance Report

![Student Performance Report](Screenshots/Student-Performance-Report.png)

### Admin Dashboard

![Admin Dashboard](Screenshots/Admin-Dashboard.png)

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
Online-Examination-System/
│
├── Screenshots/
│   ├── Admin-Dashboard.png
│   ├── Available-Exams.png
│   ├── Exam-Result.png
│   ├── Student-Dashboard.png
│   └── Student-Performance-Report.png
│
├── src/
│   └── main/
│       └── java/
│           └── com/exam/
│               ├── app/
│               ├── dao/
│               ├── model/
│               └── service/
│
├── pom.xml
└── README.md
```

- **app:** Application entry points and dashboards
- **dao:** Database access operations
- **model:** Application data models
- **service:** Examination and evaluation logic

## How to Run

### Prerequisites

- Java Development Kit (JDK)
- MySQL Server
- Apache Maven
- Visual Studio Code or another Java IDE

### Setup

**1. Clone the repository**

```bash
git clone https://github.com/madhurireddygurram/Online-Examination-System.git
```

**2. Open the project directory**

```bash
cd Online-Examination-System
```

**3. Create the required MySQL database and tables.**

**4. Configure your MySQL connection credentials** in the project's database connection class.

**5. Compile the project**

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