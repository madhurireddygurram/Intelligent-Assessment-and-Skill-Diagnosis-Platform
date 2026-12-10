import { useNavigate } from 'react-router-dom';
import { AuthLayout } from '../../components/auth/AuthLayout';
import { LoginForm } from '../../components/auth/LoginForm';
import { useAuth } from '../../context/AuthContext';
import { authService } from '../../services/authService';

export function StudentLoginPage() {
  const { loginStudent } = useAuth();
  const navigate = useNavigate();

  const handleLogin = async (credentials) => {
    const student = await authService.loginStudent(credentials);
    loginStudent(student);
    navigate('/student/dashboard', { replace: true });
  };

  return (
    <AuthLayout
      role="student"
      badgeLabel="Student Portal"
      asideTitle="Welcome Back to Your Assessment Workspace"
      asideDescription="Sign in to access scheduled MCQ examinations, review instructions, and monitor your examination history."
      highlights={[
        'Browse available examinations and durations',
        'Live server-synchronized countdown timer',
        'Instant score evaluation upon submission',
      ]}
      title="Student Sign In"
      subtitle="Enter your registered student email and password to continue."
    >
      <LoginForm
        role="student"
        onSubmitCredentials={handleLogin}
        registerPath="/student/register"
        registerLabel="Register as a Student"
        otherPortalPath="/admin/login"
        otherPortalLabel="Looking for Administrator Login?"
        demoCredentials={{
          email: 'demo.student@examvault.dev',
          password: 'student123',
        }}
      />
    </AuthLayout>
  );
}

