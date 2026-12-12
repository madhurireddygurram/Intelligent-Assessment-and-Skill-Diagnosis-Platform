
import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import {
  Award,
  BookOpen,
  CheckCircle2,
  History,
  Info,
  LayoutDashboard,
  XCircle,
} from 'lucide-react';

import { StudentLayout } from '../../components/common/StudentLayout';
import { ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { StatusBadge } from '../../components/common/StatCard';
import { attemptService } from '../../services/attemptService';
import { examService } from '../../services/examService';
import { extractApiError } from '../../services/apiClient';
import { formatDateTime } from '../../hooks/useCountdown';
import './StudentPortal.css';

function loadCachedResult(attemptId) {
  try {
    const raw = sessionStorage.getItem(`examvault_result_${attemptId}`);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function ExamResultPage() {
  const { attemptId } = useParams();
  const location = useLocation();

  const [resultData, setResultData] = useState(
    () => location.state?.resultData || loadCachedResult(attemptId)
  );

  const [attemptMeta, setAttemptMeta] = useState(null);
  const [examMeta, setExamMeta] = useState(null);
  const [loading, setLoading] = useState(!resultData);
  const [error, setError] = useState('');

  // Fetch saved attempt and exam details from the backend.
  const loadFallbackAttempt = useCallback(async () => {
    setLoading(true);
    setError('');

    try {
      const attempt = await attemptService.getAttemptById(attemptId);

      setAttemptMeta(attempt);

      let exam = null;

      if (attempt?.examId) {
        exam = await examService.getExamById(attempt.examId);
        setExamMeta(exam);
      }

      // Reconstruct the result using saved backend data.
      // This also supports automatic submissions and page refreshes.
      if (
        attempt?.status?.toUpperCase() === 'SUBMITTED' &&
        attempt.score != null
      ) {
        setResultData({
          attemptId: attempt.attemptId,
          examId: attempt.examId,
          examName: exam?.examName || `Exam #${attempt.examId}`,
          score: Number(attempt.score),
          totalMarks: Number(exam?.totalMarks ?? 0),
          status: attempt.status,
          submittedAt: attempt.submittedAt,
          message: 'Your examination was submitted and evaluated successfully.',
        });
      }
    } catch (err) {
      setError(
        extractApiError(err, 'Unable to load attempt details.')
      );
    } finally {
      setLoading(false);
    }
  }, [attemptId]);

  useEffect(() => {
    if (!resultData) {
      loadFallbackAttempt();
    }
  }, [resultData, loadFallbackAttempt]);

  const totalMarks = Number(
    resultData?.totalMarks ?? examMeta?.totalMarks ?? 0
  );

  const score =
    resultData?.score != null
      ? Number(resultData.score)
      : null;

  const percentage =
    score !== null && totalMarks > 0
      ? Number(((score / totalMarks) * 100).toFixed(2))
      : null;

  const passStatus =
    percentage !== null
      ? percentage >= 40
        ? 'PASS'
        : 'FAIL'
      : null;

  const isPass = passStatus === 'PASS';

  return (
    <StudentLayout
      title="Examination Result"
      subtitle={`Summary for Attempt #${attemptId}`}
    >
      <ErrorBanner
        message={error}
        onRetry={loadFallbackAttempt}
      />

      {loading ? (
        <LoadingSpinner
          label="Loading result details..."
          fullHeight
        />
      ) : resultData && score !== null ? (
        <div className="card result-hero-card animate-fade-up">
          <div
            style={{
              width: 68,
              height: 68,
              borderRadius: '50%',
              background: isPass
                ? 'var(--color-emerald-50)'
                : 'var(--color-rose-50)',
              color: isPass
                ? 'var(--color-emerald-600)'
                : 'var(--color-rose-600)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            {isPass ? (
              <CheckCircle2 size={36} />
            ) : (
              <XCircle size={36} />
            )}
          </div>

          <div>
            <div
              style={{
                display: 'flex',
                justifyContent: 'center',
                gap: '8px',
                marginBottom: '10px',
              }}
            >
              <StatusBadge status={passStatus} />
              <StatusBadge status={resultData.status || 'SUBMITTED'} />
            </div>

            <h2
              style={{
                fontSize: '26px',
                fontWeight: 800,
                marginBottom: '6px',
              }}
            >
              {resultData.examName || 'Examination Result'}
            </h2>

            <p
              style={{
                fontSize: '14.5px',
                color: 'var(--color-ink-600)',
              }}
            >
              {resultData.autoExpired
                ? 'Time expired - your examination was automatically submitted and evaluated.'
                : resultData.message ||
                  'Examination evaluated successfully on the server.'}
            </p>
          </div>

          <div className="result-metrics-grid">
            <div className="result-metric-box">
              <div
                style={{
                  fontSize: '12px',
                  fontWeight: 600,
                  color: 'var(--color-ink-500)',
                  marginBottom: '4px',
                }}
              >
                SCORE OBTAINED
              </div>

              <div
                style={{
                  fontFamily: 'var(--font-display)',
                  fontSize: '26px',
                  fontWeight: 800,
                }}
              >
                {score}{' '}
                <span
                  style={{
                    fontSize: '15px',
                    color: 'var(--color-ink-500)',
                  }}
                >
                  / {totalMarks}
                </span>
              </div>
            </div>

            <div className="result-metric-box">
              <div
                style={{
                  fontSize: '12px',
                  fontWeight: 600,
                  color: 'var(--color-ink-500)',
                  marginBottom: '4px',
                }}
              >
                PERCENTAGE
              </div>

              <div
                style={{
                  fontFamily: 'var(--font-display)',
                  fontSize: '26px',
                  fontWeight: 800,
                }}
              >
                {percentage !== null ? `${percentage}%` : '-'}
              </div>
            </div>

            <div className="result-metric-box">
              <div
                style={{
                  fontSize: '12px',
                  fontWeight: 600,
                  color: 'var(--color-ink-500)',
                  marginBottom: '4px',
                }}
              >
                RESULT (40% PASS)
              </div>

              <div
                style={{
                  fontFamily: 'var(--font-display)',
                  fontSize: '26px',
                  fontWeight: 800,
                  color: isPass
                    ? 'var(--color-emerald-700)'
                    : 'var(--color-rose-700)',
                }}
              >
                {passStatus || 'PENDING'}
              </div>
            </div>
          </div>

          <div style={{ width: '100%' }}>
            <div
              style={{
                height: '10px',
                borderRadius: 'var(--radius-full)',
                background: 'var(--color-surface-subtle)',
                overflow: 'hidden',
              }}
            >
              <div
                style={{
                  height: '100%',
                  width: `${Math.min(
                    100,
                    Math.max(0, percentage || 0)
                  )}%`,
                  background: isPass
                    ? 'var(--color-emerald-600)'
                    : 'var(--color-rose-600)',
                  transition: 'width 400ms ease',
                }}
              />
            </div>
          </div>

          <div
            style={{
              fontSize: '13px',
              color: 'var(--color-ink-500)',
            }}
          >
            Attempt #{resultData.attemptId} - Evaluated at{' '}
            {formatDateTime(resultData.submittedAt)}
          </div>

          <div
            style={{
              display: 'flex',
              flexWrap: 'wrap',
              gap: '10px',
              justifyContent: 'center',
            }}
          >
            <Link
              to="/student/dashboard"
              className="btn btn-primary"
            >
              <LayoutDashboard size={16} />
              Back to Dashboard
            </Link>

            <Link
              to="/student/exams"
              className="btn btn-secondary"
            >
              <BookOpen size={16} />
              Available Exams
            </Link>

            <Link
              to="/student/history"
              className="btn btn-ghost"
            >
              <History size={16} />
              Exam History
            </Link>
          </div>
        </div>
      ) : attemptMeta ? (
        <div className="card result-hero-card">
          <Award size={36} color="#4f46e5" />

          <div>
            <h2
              style={{
                fontSize: '22px',
                fontWeight: 800,
                marginBottom: '6px',
              }}
            >
              {examMeta?.examName || `Exam #${attemptMeta.examId}`}
            </h2>

            <p
              style={{
                fontSize: '14px',
                color: 'var(--color-ink-600)',
              }}
            >
              Attempt #{attemptMeta.attemptId} - Started{' '}
              {formatDateTime(attemptMeta.startedAt)}
            </p>
          </div>

          <StatusBadge status={attemptMeta.status} />

          <div
            className="alert alert-info"
            style={{
              textAlign: 'left',
              width: '100%',
            }}
          >
            <Info
              size={18}
              style={{
                flexShrink: 0,
                marginTop: '2px',
              }}
            />

            <span>
              {attemptMeta.status?.toUpperCase() === 'ABANDONED'
                ? 'This attempt was abandoned. It cannot be resumed. You can start a new attempt from the available exams page.'
                : attemptMeta.status?.toUpperCase() === 'IN_PROGRESS'
                  ? 'This examination is still in progress. Return to your examination dashboard to continue.'
                  : 'A saved score is not available for this attempt.'}
            </span>
          </div>

          <div
            style={{
              display: 'flex',
              gap: '10px',
              flexWrap: 'wrap',
              justifyContent: 'center',
            }}
          >
            <Link
              to="/student/history"
              className="btn btn-primary"
            >
              View Exam History
            </Link>

            <Link
              to="/student/exams"
              className="btn btn-secondary"
            >
              Available Exams
            </Link>

            <Link
              to="/student/dashboard"
              className="btn btn-ghost"
            >
              Back to Dashboard
            </Link>
          </div>
        </div>
      ) : null}
    </StudentLayout>
  );
}
