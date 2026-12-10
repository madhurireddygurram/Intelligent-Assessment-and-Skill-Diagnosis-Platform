import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';

/**
 * Prototype route guard for Student pages.
 * Note: Frontend guards organize navigation only and do not provide backend authorization.
 */
export function StudentRoute() {
  const { isAuthenticated, isStudent } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/student/login" replace />;
  }

  if (!isStudent) {
    return <Navigate to="/admin/dashboard" replace />;
  }

  return <Outlet />;
}

/**
 * Prototype route guard for Admin pages.
 * Note: Frontend guards organize navigation only and do not provide backend authorization.
 */
export function AdminRoute() {
  const { isAuthenticated, isAdmin } = useAuth();

  if (!isAuthenticated) {
    return <Navigate to="/admin/login" replace />;
  }

  if (!isAdmin) {
    return <Navigate to="/student/dashboard" replace />;
  }

  return <Outlet />;
}

export function GuestRoute() {
  const { isAuthenticated, isStudent, isAdmin } = useAuth();

  if (isAuthenticated && isStudent) {
    return <Navigate to="/student/dashboard" replace />;
  }

  if (isAuthenticated && isAdmin) {
    return <Navigate to="/admin/dashboard" replace />;
  }

  return <Outlet />;
}

