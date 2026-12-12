
import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

function LoadingSession() {
  return (
    <div className="flex min-h-screen items-center justify-center">
      <p>Checking your login session...</p>
    </div>
  );
}

export function StudentRoute() {
  const {
    isAuthenticated,
    isStudent,
    isLoading,
  } = useAuth();

  if (isLoading) {
    return <LoadingSession />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/student/login" replace />;
  }

  if (!isStudent) {
    return <Navigate to="/admin/dashboard" replace />;
  }

  return <Outlet />;
}

export function AdminRoute() {
  const {
    isAuthenticated,
    isAdmin,
    isLoading,
  } = useAuth();

  if (isLoading) {
    return <LoadingSession />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/admin/login" replace />;
  }

  if (!isAdmin) {
    return <Navigate to="/student/dashboard" replace />;
  }

  return <Outlet />;
}

export function GuestRoute() {
  const {
    isAuthenticated,
    isStudent,
    isAdmin,
    isLoading,
  } = useAuth();

  if (isLoading) {
    return <LoadingSession />;
  }

  if (isAuthenticated && isStudent) {
    return <Navigate to="/student/dashboard" replace />;
  }

  if (isAuthenticated && isAdmin) {
    return <Navigate to="/admin/dashboard" replace />;
  }

  return <Outlet />;
}
