# ExamVault — Online Examination & Assessment System

A full-stack **Online Examination and Assessment System** built with a **Java Spring Boot + MySQL** REST backend and a **React + Vite** frontend.

> **Note:** This documentation lives inside `frontend/README.md` to preserve the original repository root `README.md`.

---

## Features

### Public Landing & Authentication
- Modern landing page (`Home`, `About`, `Features`, `Footer`) with quick portal entry points.
- Separate **Student** and **Administrator** login and registration workflows.
- Specific validation and backend error messages (account not found, incorrect password, duplicate email, invalid format, server unavailable).
- Sandbox **Demo Credentials** widget on Student and Admin login pages with **Copy Email**, **Copy Password**, and **Use Demo Account** actions.

### Student Portal
- **Dashboard:** Personalized welcome banner, available examinations count, attempt summary cards, recent attempts, and resume links for active exams.
- **Available Exams:** Searchable catalog showing exam titles, descriptions, durations, and total marks.
- **Exam Instructions:** Pre-exam rules, duration/marks summary, 40% passing rule, and automatic detection of active `IN_PROGRESS` attempts.
- **Take Exam Workspace:** Distraction-free MCQ interface (options `A`–`D`), server-synced countdown timer, real-time answer saving, Previous/Next controls, question palette navigator, confirmation modal, and automatic backend expiry handling. Answer keys are never sent to students.
- **Exam Result:** Displays backend-evaluated score, total marks, percentage, and `PASS`/`FAIL` status (40% threshold).
- **Exam History:** Lists past attempts with status filtering (`All`, `Submitted`, `In Progress`) and resume links for active attempts.

### Administrator Portal
- **Dashboard:** Platform-wide KPIs (`totalStudents`, `totalExams`, `totalAttempts`, `submittedAttempts`, `inProgressAttempts`) plus an exam performance snapshot chart.
- **Examinations:** View all published examinations and create new examinations with duration and total marks.
- **Question Bank:** Select any exam, inspect its questions, track assigned question marks against exam total marks, and add new MCQ questions (`A`–`D`, correct option, marks).
- **Student Directory:** Searchable directory of registered students (`studentId`, `name`, `email`).
- **Reports & Analytics:** Summary cards, Exam-Wise Average & Highest Score bar chart, Pass/Fail donut chart, exam-wise performance summary table, and searchable/filterable student results table.

---

## Technology Stack

### Backend
- **Java 26**, **Spring Boot 4.0.10** (`spring-boot-starter-webmvc`, `spring-boot-starter-jdbc`, `spring-boot-starter-validation`)
- **MySQL** (`mysql-connector-j` 9.5.0) with JDBC DAOs
- **JUnit 5** & **Mockito** for unit testing
- **Apache Maven**

### Frontend (`frontend/`)
- **React 18** & **Vite 5**
- **React Router v6** (role-separated navigation guards)
- **Axios** (centralized API client & error normalization)
- **Lucide React** (iconography)
- **Custom CSS Design System** (`tokens.css`, `global.css`, `components.css`)

---

## Architecture & Project Structure

```text
OnlineExaminationSystem/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── API_DOCUMENTATION.md
│   │   ├── resources/application.properties
│   │   └── java/com/exam/
│   │       ├── OnlineExaminationApplication.java
│   │       ├── controller/        # REST controllers (/api/students, /api/admin, /api/exams, /api/questions, /api/attempts)
│   │       ├── dto/               # Request/Response records & validation annotations
│   │       ├── service/           # Business rules, evaluation & timer deadline checks
│   │       ├── dao/               # JDBC database queries
│   │       ├── model/             # Domain entities
│   │       ├── db/DBConnection.java
│   │       └── exception/GlobalExceptionHandler.java
│   └── test/java/com/exam/service/QuestionServiceTest.java
└── frontend/
    ├── index.html
    ├── package.json
    ├── vite.config.js             # Proxies /api -> http://localhost:8080
    ├── public/favicon.svg
    └── src/
        ├── assets/
        ├── components/
        │   ├── auth/              # AuthLayout, LoginForm, RegisterForm
        │   ├── charts/            # ExamPerformanceBarChart, PassFailDonutChart
        │   ├── common/            # Navbar, Footer, PortalLayout, StudentLayout, AdminLayout, Modal, RouteGuards, StatCard, Feedback
        │   └── exam/              # ExamTimer, QuestionCard, QuestionNavigator
        ├── context/AuthContext.jsx
        ├── hooks/useCountdown.js
        ├── pages/
        │   ├── LandingPage.jsx
        │   ├── auth/              # Student & Admin Login/Register pages
        │   ├── student/           # Dashboard, Exams, Instructions, TakeExam, Result, History
        │   └── admin/             # Dashboard, Exams, Questions, Students, Reports
        ├── services/              # apiClient, authService, examService, attemptService, adminService
        └── styles/                # tokens.css, global.css, components.css
```

---

## REST API Functionality Overview

- **Students (`/api/students`):** `POST /register`, `POST /login`, `GET /`, `GET /{id}`
- **Admin Auth (`/api/admin`):** `POST /register`, `POST /login`
- **Admin Dashboard & Reports (`/api/admin`):** `GET /dashboard/summary`, `GET /reports/results`, `GET /reports/performance`
- **Exams (`/api/exams`):** `POST /`, `GET /`, `GET /{id}`
- **Questions (`/api/questions`):** `POST /`, `GET /exam/{examId}`
- **Examination Attempts (`/api/attempts`):** `POST /start`, `GET /{attemptId}`, `GET /{attemptId}/questions`, `POST /answers`, `GET /{attemptId}/time`, `POST /{attemptId}/submit`, `GET /student/{studentId}`
- **Health Check:** `GET /api/test`

---

## Windows PowerShell Setup & Run Instructions

### Prerequisites
- **Java JDK 26** (matching `pom.xml`)
- **Apache Maven 3.x**
- **MySQL Server** running on `localhost:3306` with database `online_exam_system` (configured in `src/main/resources/application.properties` and `DBConnection.java`)
- **Node.js 18+** & **npm**

### 1. Start MySQL
If using WampServer (detected as `wampmysqld`) or standard MySQL on Windows, verify the service is running in PowerShell:
```powershell
Get-Service *mysql*
```
If stopped, start WampServer or run (in an elevated PowerShell):
```powershell
Start-Service wampmysqld
```

### 2. Start the Spring Boot Backend (Port `8080`)
Open a PowerShell terminal in the repository root:
```powershell
cd c:\Users\Madhuri\OnlineExaminationSystem
mvn test
mvn spring-boot:run
```
Verify the backend is up:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/test"
```

### 3. Start the React + Vite Frontend (Port `5173`)
Open a second PowerShell terminal inside `frontend/`:
```powershell
cd c:\Users\Madhuri\OnlineExaminationSystem\frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser. Vite proxies all `/api/*` calls to `http://localhost:8080`.

To create a production bundle:
```powershell
npm run build
```

---

## Sandbox / Demo Credentials (Development Only)

These dedicated test accounts were created through the registration APIs for local evaluation and **must not** be used in production:

| Role | Email | Password |
|---|---|---|
| **Student** | `demo.student@examvault.dev` | `student123` |
| **Admin** | `demo.admin@examvault.dev` | `admin123` |

---

## Known Limitations & Security Notice

1. **Prototype Authentication (No JWT / Server Sessions):** Login endpoints return user profile objects (`studentId`/`adminId`, `name`, `email`) without JWT tokens or server-side session cookies. Frontend `StudentRoute` and `AdminRoute` guards only manage UI navigation and do **not** enforce backend authorization.
2. **Password Handling in Backend DAOs:** The existing `StudentDAO` and `AdminDAO` store and compare passwords directly in MySQL without hashing (e.g., BCrypt). **Do not deploy this application publicly** until password hashing, JWT/Spring Security, and role-based endpoint protection are implemented.
3. **No Backend CORS Configuration:** Cross-origin requests rely on Vite's `/api` dev proxy (`vite.config.js`). Serving the built `dist/` bundle from a different origin requires configuring CORS or a reverse proxy.
4. **Student Historical Scores:** `ExamAttemptResponse` returned by `GET /api/attempts/student/{studentId}` does not include `score`. Student History displays exact session scores only for exams submitted during the active browser session; full historical scores are available in Admin Reports.
5. **No Edit/Delete Operations & Mid-Exam Answer Reload:** The backend does not provide `PUT`/`DELETE` endpoints for exams, questions, or students, nor a `GET` endpoint to retrieve saved answers after a mid-exam browser refresh (UI continuity uses `sessionStorage` during the session).
6. **Question Key Visibility in Admin Bank:** `GET /api/questions/exam/{examId}` returns `QuestionResponse`, which omits `correctOption`.

