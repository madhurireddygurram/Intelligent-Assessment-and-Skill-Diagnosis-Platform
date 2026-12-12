import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, History, Info } from 'lucide-react';
import { StudentLayout } from '../../components/common/StudentLayout';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { StatusBadge } from '../../components/common/StatCard';
import { useAuth } from '../../context/AuthContext';
import { attemptService } from '../../services/attemptService';
import { examService } from '../../services/examService';
import { extractApiError } from '../../services/apiClient';
import { formatDateTime, formatDurationSeconds } from '../../hooks/useCountdown';
import './StudentPortal.css';

function getSessionResult(attemptId) {
  try {
    const raw = sessionStorage.getItem(`examvault_result_${attemptId}`);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function StudentHistoryPage() {
  const { user } = useAuth();
  const [attempts, setAttempts] = useState([]);
  const [exams, setExams] = useState([]);
  const [filter, setFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadHistory = useCallback(async () => {
    if (!user?.studentId) return;
    setLoading(true);
    setError('');
    try {
      const [attemptList, examList] = await Promise.all([
        attemptService.getStudentAttempts(user.studentId),
        examService.getAllExams(),
      ]);
      setAttempts(Array.isArray(attemptList) ? attemptList : []);
      setExams(Array.isArray(examList) ? examList : []);
    } catch (err) {
      setError(extractApiError(err, 'Unable to load examination history.'));
    } finally {
      setLoading(false);
    }
  }, [user?.studentId]);

  useEffect(() => {
    loadHistory();
  }, [loadHistory]);

  const examById = useMemo(() => {
    const map = new Map();
    exams.forEach((e) => map.set(e.examId, e));
    return map;
  }, [exams]);

  const filteredAttempts = useMemo(() => {
    if (filter === 'ALL') return attempts;
    return attempts.filter((a) => String(a.status).toUpperCase() === filter);
  }, [attempts, filter]);

  return (
    <StudentLayout
      title="Examination History"
      subtitle="Attempts recorded for your student account"
    >
      <div className="alert alert-info" style={{ marginBottom: '20px' }}>
        <Info size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
        <span>
          Your past examination attempts and statuses are listed below. Scores are shown for
          assessments submitted during your current session.
        </span>
      </div>

      <div className="section-bar" style={{ marginBottom: '18px' }}>
        <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
          {[
            { key: 'ALL', label: `All (${attempts.length})` },
            {
              key: 'SUBMITTED',
              label: `Submitted (${
                attempts.filter((a) => String(a.status).toUpperCase() === 'SUBMITTED').length
              })`,
            },
            {
              key: 'IN_PROGRESS',
              label: `In Progress (${
                attempts.filter((a) => String(a.status).toUpperCase() === 'IN_PROGRESS').length
              })`,
            },
            {
              key: 'ABANDONED',
              label: `Abandoned (${
                attempts.filter((a) => String(a.status).toUpperCase() === 'ABANDONED').length
              })`,
            },
          ].map((tab) => (
            <button
              key={tab.key}
              type="button"
              className={`btn btn-sm ${filter === tab.key ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => setFilter(tab.key)}
            >
              {tab.label}
            </button>
          ))}
        </div>

        <Link to="/student/exams" className="btn btn-secondary btn-sm">
          <BookOpen size={15} />
          Browse Available Exams
        </Link>
      </div>

      <ErrorBanner message={error} onRetry={loadHistory} />

      {loading ? (
        <LoadingSpinner label="Loading examination history..." fullHeight />
      ) : filteredAttempts.length === 0 ? (
        <EmptyState
          icon={History}
          title="No Examination Attempts Found"
          description={
            attempts.length === 0
              ? 'You have not started any examinations yet.'
              : 'No attempts match the selected status filter.'
          }
          action={
            attempts.length === 0 ? (
              <Link to="/student/exams" className="btn btn-primary">
                Explore Available Exams
              </Link>
            ) : null
          }
        />
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Attempt ID</th>
                  <th>Examination</th>
                  <th>Total Marks</th>
                  <th>Started At</th>
                  <th>Status</th>
                  <th>Remaining Time</th>
                  <th>Session Result</th>
                </tr>
              </thead>
              <tbody>
                {filteredAttempts.map((attempt) => {
                  const exam = examById.get(attempt.examId);
                  const statusUpper = String(attempt.status).toUpperCase();
                  const isInProgress =
                    statusUpper === 'IN_PROGRESS' && Number(attempt.remainingSeconds) > 0;
                  const cachedResult = getSessionResult(attempt.attemptId);

                  return (
                    <tr key={attempt.attemptId}>
                      <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                        #{attempt.attemptId}
                      </td>
                      <td style={{ fontWeight: 600, color: 'var(--color-ink-900)' }}>
                        {exam ? exam.examName : `Exam #${attempt.examId}`}
                      </td>
                      <td>{exam ? exam.totalMarks : '—'}</td>
                      <td>{formatDateTime(attempt.startedAt)}</td>
                      <td>
                        <StatusBadge status={attempt.status} />
                      </td>
                      <td style={{ fontFamily: 'var(--font-mono)' }}>
                        {isInProgress ? formatDurationSeconds(attempt.remainingSeconds) : '—'}
                      </td>
                      <td>
                        {isInProgress ? (
                          <Link
                            to={`/student/attempts/${attempt.attemptId}`}
                            className="btn btn-sm btn-primary"
                          >
                            Resume Exam
                          </Link>
                        ) : cachedResult ? (
                          <Link
                            to={`/student/attempts/${attempt.attemptId}/result`}
                            state={{ resultData: cachedResult }}
                            className="btn btn-sm btn-teal"
                          >
                            View Score ({cachedResult.score}/{cachedResult.totalMarks})
                          </Link>
                        ) : (
                          <span style={{ fontSize: '12.5px', color: 'var(--color-ink-500)' }}>
                            {statusUpper === 'SUBMITTED'
                              ? 'Evaluated on server'
                              : statusUpper === 'ABANDONED'
                                ? 'Abandoned (Cannot resume)'
                                : 'Time elapsed'}
                          </span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </StudentLayout>
  );
}

