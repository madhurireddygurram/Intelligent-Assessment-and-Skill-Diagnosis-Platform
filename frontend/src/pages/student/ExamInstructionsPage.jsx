import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowLeft,
  Award,
  CheckCircle2,
  Clock,
  PlayCircle,
  ShieldAlert,
} from 'lucide-react';
import { StudentLayout } from '../../components/common/StudentLayout';
import { ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { useAuth } from '../../context/AuthContext';
import { examService } from '../../services/examService';
import { attemptService } from '../../services/attemptService';
import { extractApiError } from '../../services/apiClient';
import { formatDurationSeconds } from '../../hooks/useCountdown';
import './StudentPortal.css';

export function ExamInstructionsPage() {
  const { examId } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [exam, setExam] = useState(location.state?.exam || null);
  const [activeAttempt, setActiveAttempt] = useState(null);
  const [closedAttempt, setClosedAttempt] = useState(null);
  const [loading, setLoading] = useState(true);
  const [starting, setStarting] = useState(false);
  const [error, setError] = useState('');

  const loadDetails = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [examData, attempts] = await Promise.all([
        examService.getExamById(examId),
        user?.studentId ? attemptService.getStudentAttempts(user.studentId) : Promise.resolve([]),
      ]);
      setExam(examData);

      const examAttempts = Array.isArray(attempts)
        ? attempts.filter((a) => Number(a.examId) === Number(examId))
        : [];

      const ongoing = examAttempts.find(
        (a) =>
          String(a.status).toUpperCase() === 'IN_PROGRESS' &&
          Number(a.remainingSeconds) > 0
      );
      setActiveAttempt(ongoing || null);

      const finished = !ongoing
        ? examAttempts.find(
            (a) => String(a.status).toUpperCase() !== 'IN_PROGRESS'
          ) || examAttempts[0]
        : null;
      setClosedAttempt(finished || null);
    } catch (err) {
      setError(extractApiError(err, 'Unable to load examination details.'));
    } finally {
      setLoading(false);
    }
  }, [examId, user?.studentId]);

  useEffect(() => {
    loadDetails();
  }, [loadDetails]);

  const handleStartExam = async () => {
    if (!user?.studentId || !exam) return;
    setStarting(true);
    setError('');
    try {
      const attempt = await attemptService.startExam({
        studentId: user.studentId,
        examId: exam.examId,
      });
      navigate(`/student/attempts/${attempt.attemptId}`, {
        state: { exam, attempt },
      });
    } catch (err) {
      setError(extractApiError(err, 'Unable to start examination. Please try again.'));
      setStarting(false);
    }
  };

  return (
    <StudentLayout
      title="Examination Instructions"
      subtitle="Review all rules and timing details before starting"
    >
      <div style={{ marginBottom: '18px' }}>
        <Link to="/student/exams" className="btn btn-ghost btn-sm">
          <ArrowLeft size={16} />
          Back to Available Exams
        </Link>
      </div>

      <ErrorBanner message={error} onRetry={loadDetails} />

      {loading ? (
        <LoadingSpinner label="Loading examination details..." fullHeight />
      ) : exam ? (
        <div className="instructions-grid" style={{ marginTop: error ? '16px' : 0 }}>
          <div className="card card-padded" style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
            <div>
              <span className="badge badge-primary" style={{ marginBottom: '10px' }}>
                Exam #{exam.examId}
              </span>
              <h2 style={{ fontSize: '24px', fontWeight: 800, marginBottom: '8px' }}>
                {exam.examName}
              </h2>
              <p style={{ fontSize: '15px', color: 'var(--color-ink-600)' }}>
                {exam.description || 'Multiple-choice examination.'}
              </p>
            </div>

            <div style={{ borderTop: '1px solid var(--color-border)', paddingTop: '18px' }}>
              <h3 style={{ fontSize: '16px', fontWeight: 700, marginBottom: '14px' }}>
                General Instructions
              </h3>
              <ul className="instructions-list">
                <li>
                  <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                  <span>
                    All questions are Multiple Choice Questions (MCQs) with options{' '}
                    <strong>A, B, C, and D</strong>.
                  </span>
                </li>
                <li>
                  <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                  <span>
                    Selecting an option automatically saves your answer to the backend server. You can
                    change your selection anytime before submitting.
                  </span>
                </li>
                <li>
                  <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                  <span>
                    The countdown timer starts as soon as you begin and stays synchronized with the
                    server deadline of <strong>{exam.durationMinutes} minutes</strong>.
                  </span>
                </li>
                <li>
                  <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                  <span>
                    If the timer reaches zero, your attempt expires and the server automatically
                    evaluates and submits your saved responses.
                  </span>
                </li>
                <li>
                  <CheckCircle2 size={17} color="#4f46e5" style={{ flexShrink: 0, marginTop: '3px' }} />
                  <span>
                    Minimum score required to pass is <strong>40%</strong> of total marks.
                  </span>
                </li>
              </ul>
            </div>

            <div className="alert alert-warning">
              <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
              <span>
                Once you click <strong>Start Examination</strong>, a timed attempt record is created
                immediately on the server and the clock begins counting down.
              </span>
            </div>
          </div>

          <aside className="card card-padded" style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
            <h3 style={{ fontSize: '17px', fontWeight: 700 }}>Assessment Summary</h3>

            <div
              style={{
                display: 'flex',
                flexDirection: 'column',
                gap: '12px',
                padding: '14px',
                background: 'var(--color-surface-subtle)',
                borderRadius: 'var(--radius-md)',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '7px', fontSize: '13.5px', color: 'var(--color-ink-600)' }}>
                  <Clock size={16} color="#4f46e5" /> Duration
                </span>
                <strong>{exam.durationMinutes} mins</strong>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '7px', fontSize: '13.5px', color: 'var(--color-ink-600)' }}>
                  <Award size={16} color="#0d9488" /> Total Marks
                </span>
                <strong>{exam.totalMarks}</strong>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
                <span style={{ display: 'inline-flex', alignItems: 'center', gap: '7px', fontSize: '13.5px', color: 'var(--color-ink-600)' }}>
                  <ShieldAlert size={16} color="#d97706" /> Passing Score
                </span>
                <strong>40%</strong>
              </div>
            </div>

            {activeAttempt ? (
              <div className="alert alert-info" style={{ flexDirection: 'column', gap: '8px' }}>
                <div style={{ fontWeight: 600 }}>Active Attempt Found (#{activeAttempt.attemptId})</div>
                <div style={{ fontSize: '13px' }}>
                  Remaining time: <strong>{formatDurationSeconds(activeAttempt.remainingSeconds)}</strong>
                </div>
                <Link
                  to={`/student/attempts/${activeAttempt.attemptId}`}
                  state={{ exam, attempt: activeAttempt }}
                  className="btn btn-teal btn-sm"
                  style={{ alignSelf: 'flex-start' }}
                >
                  Resume Active Attempt
                </Link>
              </div>
            ) : closedAttempt ? (
              <div className="alert alert-warning" style={{ flexDirection: 'column', gap: '8px' }}>
                <div style={{ fontWeight: 600 }}>
                  Already Attempted (#{closedAttempt.attemptId})
                </div>
                <div style={{ fontSize: '13px' }}>
                  Status:{' '}
                  <strong>
                    {String(closedAttempt.status).toUpperCase() === 'ABANDONED'
                      ? 'Abandoned'
                      : String(closedAttempt.status).toUpperCase() === 'SUBMITTED'
                        ? 'Submitted'
                        : closedAttempt.status}
                  </strong>
                  . Multiple attempts are not allowed for this examination.
                </div>
                <Link
                  to="/student/history"
                  className="btn btn-secondary btn-sm"
                  style={{ alignSelf: 'flex-start' }}
                >
                  View Exam History
                </Link>
              </div>
            ) : (
              <button
                type="button"
                className="btn btn-primary btn-lg"
                style={{ width: '100%' }}
                onClick={handleStartExam}
                disabled={starting}
              >
                {starting ? (
                  <>
                    <span className="spinner" style={{ width: 18, height: 18, borderTopColor: '#ffffff' }} />
                    <span>Starting Attempt...</span>
                  </>
                ) : (
                  <>
                    <PlayCircle size={18} />
                    <span>Start Examination</span>
                  </>
                )}
              </button>
            )}
          </aside>
        </div>
      ) : null}
    </StudentLayout>
  );
}

