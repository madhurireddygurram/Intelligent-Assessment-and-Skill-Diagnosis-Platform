import { createContext, useContext, useMemo, useState } from 'react';

const SESSION_KEY = 'examvault_session_v1';

const AuthContext = createContext(null);

function loadStoredSession() {
  try {
    const raw = sessionStorage.getItem(SESSION_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed || !parsed.role || !parsed.user) return null;
    return parsed;
  } catch {
    return null;
  }
}

/**
 * Prototype frontend session context.
 * Note: Stores only non-sensitive profile details returned by the backend (never passwords).
 * Frontend route guards organize navigation only and do not provide backend authorization.
 */
export function AuthProvider({ children }) {
  const [session, setSession] = useState(loadStoredSession);

  const loginStudent = (studentData) => {
    const nextSession = {
      role: 'student',
      user: {
        studentId: studentData.studentId,
        name: studentData.name,
        email: studentData.email,
      },
    };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(nextSession));
    setSession(nextSession);
  };

  const loginAdmin = (adminData) => {
    const nextSession = {
      role: 'admin',
      user: {
        adminId: adminData.adminId,
        name: adminData.name,
        email: adminData.email,
      },
    };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(nextSession));
    setSession(nextSession);
  };

  const logout = () => {
    sessionStorage.removeItem(SESSION_KEY);
    setSession(null);
  };

  const value = useMemo(
    () => ({
      session,
      user: session?.user || null,
      role: session?.role || null,
      isAuthenticated: Boolean(session),
      isStudent: session?.role === 'student',
      isAdmin: session?.role === 'admin',
      loginStudent,
      loginAdmin,
      logout,
    }),
    [session]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
}

