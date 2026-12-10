import { AuthLayout } from '../../components/auth/AuthLayout';
import { RegisterForm } from '../../components/auth/RegisterForm';
import { authService } from '../../services/authService';

export function StudentRegisterPage() {
  const handleRegister = async (payload) => {
    return authService.registerStudent(payload);
  };

  return (
    <AuthLayout
      role="student"
      badgeLabel="Student Registration"
      asideTitle="Create Your Student Examination Account"
      asideDescription="Register once to attend available MCQ assessments, save responses in real time, and track your exam attempts."
      highlights={[
        'Quick registration validated by the backend',
        'Immediate access to all published examinations',
        'Personal examination attempt history tracking',
      ]}
      title="Student Registration"
      subtitle="Complete the details below to register a new student account."
    >
      <RegisterForm
        role="student"
        onSubmitRegistration={handleRegister}
        loginPath="/student/login"
        loginLabel="Student Portal"
        otherPortalPath="/admin/register"
        otherPortalLabel="Register as an Administrator instead"
      />
    </AuthLayout>
  );
}

