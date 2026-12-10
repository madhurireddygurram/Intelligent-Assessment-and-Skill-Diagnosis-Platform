import { useNavigate } from 'react-router-dom';
import { AuthLayout } from '../../components/auth/AuthLayout';
import { LoginForm } from '../../components/auth/LoginForm';
import { useAuth } from '../../context/AuthContext';
import { authService } from '../../services/authService';

export function AdminLoginPage() {
  const { loginAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogin = async (credentials) => {
    const admin = await authService.loginAdmin(credentials);
    loginAdmin(admin);
    navigate('/admin/dashboard', { replace: true });
  };

  return (
    <AuthLayout
      role="admin"
      badgeLabel="Administrator Portal"
      asideTitle="Assessment Management & Analytics"
      asideDescription="Sign in to create examinations, manage MCQ question banks, inspect student rosters, and review performance reports."
      highlights={[
        'Real-time dashboard metrics across students & attempts',
        'Create exams and add MCQ questions directly',
        'Exam-wise average, high score, and pass/fail analytics',
      ]}
      title="Admin Sign In"
      subtitle="Enter your administrator email and password to access the control panel."
    >
      <LoginForm
        role="admin"
        onSubmitCredentials={handleLogin}
        registerPath="/admin/register"
        registerLabel="Register as an Admin"
        otherPortalPath="/student/login"
        otherPortalLabel="Looking for Student Login?"
        demoCredentials={{
          email: 'demo.admin@examvault.dev',
          password: 'admin123',
        }}
      />
    </AuthLayout>
  );
}

