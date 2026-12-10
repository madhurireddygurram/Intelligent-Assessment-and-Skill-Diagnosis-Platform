import { useCallback, useEffect, useMemo, useState } from 'react';
import { Mail, Search, Users } from 'lucide-react';
import { AdminLayout } from '../../components/common/AdminLayout';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { adminService } from '../../services/adminService';
import { extractApiError } from '../../services/apiClient';
import './AdminPortal.css';

export function AdminStudentsPage() {
  const [students, setStudents] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadStudents = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const list = await adminService.getAllStudents();
      setStudents(Array.isArray(list) ? list : []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load registered students.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadStudents();
  }, [loadStudents]);

  const filteredStudents = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return students;
    return students.filter(
      (s) =>
        String(s.studentId).includes(q) ||
        s.name?.toLowerCase().includes(q) ||
        s.email?.toLowerCase().includes(q)
    );
  }, [students, search]);

  return (
    <AdminLayout
      title="Registered Students"
      subtitle="Directory of student accounts fetched from the backend"
    >
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: '14px',
          marginBottom: '20px',
        }}
      >
        <div style={{ position: 'relative', minWidth: '260px', maxWidth: '380px', width: '100%' }}>
          <Search
            size={16}
            style={{
              position: 'absolute',
              left: 12,
              top: '50%',
              transform: 'translateY(-50%)',
              color: 'var(--color-ink-400)',
              pointerEvents: 'none',
            }}
          />
          <input
            type="search"
            className="form-control"
            style={{ paddingLeft: '38px' }}
            placeholder="Search by student ID, name, or email..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            aria-label="Search students"
          />
        </div>
        <span style={{ fontSize: '13.5px', fontWeight: 500, color: 'var(--color-ink-500)' }}>
          Showing {filteredStudents.length} of {students.length} students
        </span>
      </div>

      <ErrorBanner message={error} onRetry={loadStudents} />

      {loading ? (
        <LoadingSpinner label="Loading registered students..." fullHeight />
      ) : filteredStudents.length === 0 ? (
        <EmptyState
          icon={Users}
          title={students.length === 0 ? 'No Registered Students' : 'No Matching Students'}
          description={
            students.length === 0
              ? 'No student accounts have been registered yet.'
              : 'No student matched your search criteria.'
          }
          action={
            search ? (
              <button type="button" className="btn btn-secondary" onClick={() => setSearch('')}>
                Clear Search
              </button>
            ) : null
          }
        />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Student ID</th>
                  <th>Student Name</th>
                  <th>Email Address</th>
                </tr>
              </thead>
              <tbody>
                {filteredStudents.map((student) => (
                  <tr key={student.studentId}>
                    <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                      #{student.studentId}
                    </td>
                    <td style={{ fontWeight: 600, color: 'var(--color-ink-900)' }}>
                      {student.name}
                    </td>
                    <td>
                      <span style={{ display: 'inline-flex', alignItems: 'center', gap: '7px' }}>
                        <Mail size={14} color="#64748b" />
                        {student.email}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </AdminLayout>
  );
}

