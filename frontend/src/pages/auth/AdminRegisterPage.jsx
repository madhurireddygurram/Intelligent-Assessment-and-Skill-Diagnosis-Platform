import { AuthLayout } from '../../components/auth/AuthLayout';
import { RegisterForm } from '../../components/auth/RegisterForm';
import { authService } from '../../services/authService';

export function AdminRegisterPage() {
  const handleRegister = async (payload) => {
    return authService.registerAdmin(payload);
  };

  return (
    <AuthLayout
      role="admin"
      badgeLabel="Admin Registration"
      asideTitle="Create an Administrator Account"
      asideDescription="Provision an administrator account to author examinations, curate MCQ question banks, and evaluate performance reports."
      highlights={[
        'Full examination and question authoring access',
        'Registered student directory inspection',
        'Detailed examination reports & pass/fail statistics',
      ]}
      title="Admin Registration"
      subtitle="Complete the details below to register a new administrator account."
    >
      <RegisterForm
        role="admin"
        onSubmitRegistration={handleRegister}
        loginPath="/admin/login"
        loginLabel="Admin Portal"
        otherPortalPath="/student/register"
        otherPortalLabel="Register as a Student instead"
      />
    </AuthLayout>
  );
}

