
import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useState,
} from 'react';

import apiClient from '../services/apiClient';

const SESSION_KEY = 'examvault_session_v1';

const AuthContext = createContext(null);

function createSession(data) {
  if (!data || !data.authenticated || !data.user || !data.role) {
    return null;
  }

  const role = data.role.toLowerCase();

  if (role !== 'student' && role !== 'admin') {
    return null;
  }

  const user = {
    name: data.user.name,
    email: data.user.email,
  };

  if (role === 'student') {
    user.studentId = data.user.id;
  } else {
    user.adminId = data.user.id;
  }

  return { role, user };
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(null);
  const [isLoading, setIsLoading] = useState(true);

  // Verify the real backend session when the application loads.
  useEffect(() => {
    let active = true;

    async function verifySession() {
      try {
        // Obtain the CSRF cookie before making protected requests.
        await apiClient.get('/api/auth/csrf');

        // Ask the backend whether this browser has a valid session.
        const { data } = await apiClient.get('/api/auth/me');

        if (!active) return;

        const verifiedSession = createSession(data);

        setSession(verifiedSession);

        if (verifiedSession) {
          sessionStorage.setItem(
            SESSION_KEY,
            JSON.stringify(verifiedSession)
          );
        } else {
          sessionStorage.removeItem(SESSION_KEY);
        }
      } catch (error) {
        if (!active) return;

        setSession(null);
        sessionStorage.removeItem(SESSION_KEY);
      } finally {
        if (active) {
          setIsLoading(false);
        }
      }
    }

    verifySession();

    return () => {
      active = false;
    };
  }, []);

  const loginStudent = (studentData) => {
    const nextSession = {
      role: 'student',
      user: {
        studentId: studentData.studentId,
        name: studentData.name,
        email: studentData.email,
      },
    };

    sessionStorage.setItem(
      SESSION_KEY,
      JSON.stringify(nextSession)
    );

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

    sessionStorage.setItem(
      SESSION_KEY,
      JSON.stringify(nextSession)
    );

    setSession(nextSession);
  };

  const logout = async () => {
    try {
      await apiClient.post('/api/auth/logout');
    } catch (error) {
      console.error('Backend logout request failed.');
    } finally {
      sessionStorage.removeItem(SESSION_KEY);
      setSession(null);
    }
  };

  const value = useMemo(
    () => ({
      session,
      user: session?.user || null,
      role: session?.role || null,
      isAuthenticated: Boolean(session),
      isStudent: session?.role === 'student',
      isAdmin: session?.role === 'admin',
      isLoading,
      loginStudent,
      loginAdmin,
      logout,
    }),
    [session, isLoading]
  );

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);

  if (!ctx) {
    throw new Error(
      'useAuth must be used within an AuthProvider'
    );
  }

  return ctx;
}
