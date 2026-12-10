import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { AdminRoute, GuestRoute, StudentRoute } from './components/common/RouteGuards';
import { LandingPage } from './pages/LandingPage';
import { StudentLoginPage } from './pages/auth/StudentLoginPage';
import { StudentRegisterPage } from './pages/auth/StudentRegisterPage';
import { AdminLoginPage } from './pages/auth/AdminLoginPage';
import { AdminRegisterPage } from './pages/auth/AdminRegisterPage';
import { StudentDashboardPage } from './pages/student/StudentDashboardPage';
import { StudentExamsPage } from './pages/student/StudentExamsPage';
import { ExamInstructionsPage } from './pages/student/ExamInstructionsPage';
import { TakeExamPage } from './pages/student/TakeExamPage';
import { ExamResultPage } from './pages/student/ExamResultPage';
import { StudentHistoryPage } from './pages/student/StudentHistoryPage';
import { AdminDashboardPage } from './pages/admin/AdminDashboardPage';
import { AdminExamsPage } from './pages/admin/AdminExamsPage';
import { AdminQuestionsPage } from './pages/admin/AdminQuestionsPage';
import { AdminStudentsPage } from './pages/admin/AdminStudentsPage';
import { AdminReportsPage } from './pages/admin/AdminReportsPage';

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<LandingPage />} />

          {/* Guest Auth Routes */}
          <Route element={<GuestRoute />}>
            <Route path="/student/login" element={<StudentLoginPage />} />
            <Route path="/student/register" element={<StudentRegisterPage />} />
            <Route path="/admin/login" element={<AdminLoginPage />} />
            <Route path="/admin/register" element={<AdminRegisterPage />} />
          </Route>

          {/* Student Portal Routes */}
          <Route element={<StudentRoute />}>
            <Route path="/student/dashboard" element={<StudentDashboardPage />} />
            <Route path="/student/exams" element={<StudentExamsPage />} />
            <Route path="/student/exams/:examId/instructions" element={<ExamInstructionsPage />} />
            <Route path="/student/attempts/:attemptId" element={<TakeExamPage />} />
            <Route path="/student/attempts/:attemptId/result" element={<ExamResultPage />} />
            <Route path="/student/history" element={<StudentHistoryPage />} />
          </Route>

          {/* Admin Portal Routes */}
          <Route element={<AdminRoute />}>
            <Route path="/admin/dashboard" element={<AdminDashboardPage />} />
            <Route path="/admin/exams" element={<AdminExamsPage />} />
            <Route path="/admin/exams/:examId/questions" element={<AdminQuestionsPage />} />
            <Route path="/admin/questions" element={<AdminQuestionsPage />} />
            <Route path="/admin/students" element={<AdminStudentsPage />} />
            <Route path="/admin/reports" element={<AdminReportsPage />} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;

