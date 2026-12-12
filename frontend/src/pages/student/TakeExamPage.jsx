
import { useCallback, useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  CheckCircle2,
  Clock,
  FileQuestion,
  Send,
} from 'lucide-react';
import { BrandLogo } from '../../components/common/BrandLogo';
import {
  EmptyState,
  ErrorBanner,
  LoadingSpinner,
} from '../../components/common/Feedback';
import { Modal } from '../../components/common/Modal';
import {
  ExamTimer,
  QuestionCard,
  QuestionNavigator,
} from '../../components/exam/ExamWorkspaceComponents';
import { useAuth } from '../../context/AuthContext';
import { useCountdown } from '../../hooks/useCountdown';
import { attemptService } from '../../services/attemptService';
import { examService } from '../../services/examService';
import { extractApiError } from '../../services/apiClient';
import '../../components/exam/ExamWorkspace.css';

function loadSavedAnswers(attemptId) {
  try {
    const raw = sessionStorage.getItem(`examvault_answers_${attemptId}`);
    return raw ? JSON.parse(raw) : {};
  } catch {
    return {};
  }
}

export function TakeExamPage() {
  const { attemptId } = useParams();
  const location = useLocation();
  const navigate = useNavigate();
  const { user } = useAuth();

  const [exam, setExam] = useState(location.state?.exam || null);
  const [attempt, setAttempt] = useState(location.state?.attempt || null);
  const [questions, setQuestions] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState(() => loadSavedAnswers(attemptId));
  const [saveStates, setSaveStates] = useState({});
  const [initialSeconds, setInitialSeconds] = useState(null);

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionError, setActionError] = useState('');
  const [closedNotice, setClosedNotice] = useState('');
  const [confirmOpen, setConfirmOpen] = useState(false);
  const [exitConfirmOpen, setExitConfirmOpen] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [exiting, setExiting] = useState(false);

  const clearSavedAnswers = useCallback(() => {
    try {
      sessionStorage.removeItem(`examvault_answers_${attemptId}`);
    } catch {
      // Ignore storage errors.
    }
  }, [attemptId]);

  const saveResultAndRedirect = useCallback(
    (submitPayload, examObj, autoExpired = false) => {
      const resultData = {
        attemptId: Number(attemptId),
        examId: examObj?.examId || attempt?.examId,
        examName: examObj?.examName || `Exam #${attempt?.examId || ''}`,
        totalMarks: examObj?.totalMarks || 0,
        score: submitPayload.score,
        status: submitPayload.status || 'SUBMITTED',
        message:
          submitPayload.message || 'Examination submitted successfully.',
        autoExpired,
        submittedAt:
          submitPayload.submittedAt || new Date().toISOString(),
      };

      try {
        sessionStorage.setItem(
          `examvault_result_${attemptId}`,
          JSON.stringify(resultData)
        );
        sessionStorage.removeItem(`examvault_answers_${attemptId}`);
      } catch {
        // Ignore storage quota errors.
      }

      navigate(`/student/attempts/${attemptId}/result`, {
        replace: true,
        state: { resultData },
      });
    },
    [attemptId, attempt?.examId, navigate]
  );

  // Recover the real result if the backend has already submitted the attempt.
  // This never resumes an abandoned attempt.
  const recoverSubmittedResult = useCallback(
    async (autoExpired = false) => {
      try {
        const latestAttempt =
          await attemptService.getAttemptById(attemptId);

        setAttempt(latestAttempt);

        const status = String(latestAttempt.status || '').toUpperCase();

        if (status !== 'SUBMITTED' || latestAttempt.score == null) {
          if (status === 'ABANDONED') {
            clearSavedAnswers();
            setClosedNotice(
              'This examination attempt was abandoned and cannot be resumed. You can start a new attempt.'
            );
          }

          return false;
        }

        let examData = exam;

        if (!examData || Number(examData.examId) !== Number(latestAttempt.examId)) {
          examData = await examService.getExamById(latestAttempt.examId);
          setExam(examData);
        }

        clearSavedAnswers();

        saveResultAndRedirect(
          {
            attemptId: latestAttempt.attemptId,
            score: latestAttempt.score,
            status: latestAttempt.status,
            submittedAt: latestAttempt.submittedAt,
            message: autoExpired
              ? 'Your examination time expired. Your saved answers were automatically submitted and evaluated.'
              : 'Your examination was already submitted and evaluated.',
          },
          examData,
          autoExpired
        );

        return true;
      } catch (err) {
        setActionError(
          extractApiError(
            err,
            'Unable to retrieve your examination result. Please check your exam history.'
          )
        );

        return false;
      }
    },
    [attemptId, exam, clearSavedAnswers, saveResultAndRedirect]
  );

  const loadWorkspace = useCallback(async () => {
    setLoading(true);
    setError('');
    setClosedNotice('');

    try {
      const attemptData = await attemptService.getAttemptById(attemptId);

      if (
        user?.studentId &&
        Number(attemptData.studentId) !== Number(user.studentId)
      ) {
        setError(
          'This examination attempt belongs to a different student account.'
        );
        setLoading(false);
        return;
      }

      setAttempt(attemptData);

      const examData = await examService.getExamById(attemptData.examId);
      setExam(examData);

      const upperStatus = String(attemptData.status || '').toUpperCase();

      if (upperStatus !== 'IN_PROGRESS') {
        clearSavedAnswers();

        if (
          upperStatus === 'SUBMITTED' &&
          attemptData.score != null
        ) {
          saveResultAndRedirect(
            {
              score: attemptData.score,
              status: attemptData.status,
              submittedAt: attemptData.submittedAt,
              message: 'Your examination has already been submitted.',
            },
            examData
          );
          setLoading(false);
          return;
        }

        setClosedNotice(
          upperStatus === 'ABANDONED'
            ? 'This examination attempt was abandoned and cannot be resumed. Start a new attempt to take this examination again.'
            : 'This examination attempt has already been submitted or closed.'
        );

        setLoading(false);
        return;
      }

      const [questionList, timeData] = await Promise.all([
        attemptService.getAttemptQuestions(attemptId),
        attemptService.getRemainingTime(attemptId),
      ]);

      setQuestions(Array.isArray(questionList) ? questionList : []);

      setInitialSeconds(
        Number(
          timeData?.remainingSeconds ??
            attemptData.remainingSeconds ??
            0
        )
      );
    } catch (err) {
      const msg = extractApiError(err, 'Unable to load examination.');
      const lower = msg.toLowerCase();

      if (
        lower.includes('expired') ||
        lower.includes('no longer active') ||
        lower.includes('abandoned') ||
        lower.includes('already been submitted')
      ) {
        setClosedNotice(msg);
      } else {
        setError(msg);
      }
    } finally {
      setLoading(false);
    }
  }, [
    attemptId,
    user?.studentId,
    clearSavedAnswers,
    saveResultAndRedirect,
  ]);

  useEffect(() => {
    loadWorkspace();
  }, [loadWorkspace]);

  const handleSubmitExam = useCallback(
    async ({ autoExpired = false } = {}) => {
      if (submitting || exiting) return;

      setSubmitting(true);
      setActionError('');
      setConfirmOpen(false);

      try {
        const submitPayload = await attemptService.submitExam(attemptId);

        // Fetch the server timestamp and final attempt status.
        try {
          const latestAttempt =
            await attemptService.getAttemptById(attemptId);

          submitPayload.submittedAt = latestAttempt.submittedAt;
          submitPayload.status = latestAttempt.status;
        } catch {
          // The successful submit response still contains the score.
        }

        saveResultAndRedirect(
          submitPayload,
          exam,
          autoExpired
        );
      } catch (err) {
        const msg = extractApiError(
          err,
          'Failed to submit examination.'
        );

        if (
          err?.response?.status === 409 ||
          msg.toLowerCase().includes('already been submitted') ||
          msg.toLowerCase().includes('no longer active')
        ) {
          const recovered =
            await recoverSubmittedResult(autoExpired);

          if (!recovered) {
            setClosedNotice((prev) =>
              prev ||
              (autoExpired
                ? 'Your examination is no longer active. Checking the saved result was unsuccessful. Please check your exam history.'
                : msg)
            );
          }
        } else {
          setActionError(msg);
        }

        setSubmitting(false);
      }
    },
    [
      attemptId,
      exam,
      saveResultAndRedirect,
      recoverSubmittedResult,
      submitting,
      exiting,
    ]
  );

  const handleConfirmExit = useCallback(async () => {
    if (submitting || exiting) return;

    setExiting(true);
    setExitConfirmOpen(false);
    setActionError('');

    try {
      await attemptService.exitExam(attemptId);
      clearSavedAnswers();
      navigate('/student/dashboard', { replace: true });
    } catch (err) {
      const msg = extractApiError(err, 'Unable to exit the examination.');

      if (err?.response?.status === 409) {
        const recovered = await recoverSubmittedResult(true);

        if (!recovered) {
          setClosedNotice(
            'This examination is no longer active. It cannot be resumed.'
          );
        }
      } else {
        setActionError(msg);
      }

      setExiting(false);
    }
  }, [
    attemptId,
    navigate,
    submitting,
    exiting,
    clearSavedAnswers,
    recoverSubmittedResult,
  ]);

  const handleSyncTime = useCallback(async () => {
    const data = await attemptService.getRemainingTime(attemptId);
    return Number(data?.remainingSeconds ?? 0);
  }, [attemptId]);

  const isTimerActive =
    !loading &&
    !error &&
    !closedNotice &&
    !submitting &&
    !exiting &&
    questions.length > 0 &&
    String(attempt?.status || '').toUpperCase() === 'IN_PROGRESS';

  // Heartbeat and tab-switch protection.
  // A hidden tab immediately triggers an attempt abandonment request.
  useEffect(() => {
    if (!isTimerActive) return undefined;

    let cancelled = false;
    let abandonmentStarted = false;
    let heartbeatInterval = null;

    const abandonBecausePageWasHidden = async () => {
      if (cancelled || abandonmentStarted) return;

      abandonmentStarted = true;

      if (heartbeatInterval) {
        clearInterval(heartbeatInterval);
      }

      clearSavedAnswers();
      setExiting(true);
      setActionError('');

      try {
        await attemptService.exitExam(attemptId);

        setAttempt((prev) =>
          prev ? { ...prev, status: 'ABANDONED' } : prev
        );

        setClosedNotice(
          'Your examination attempt was abandoned because you switched tabs, minimized the browser, or left the examination page. This attempt cannot be resumed. You can start a new attempt.'
        );
      } catch (err) {
        const msg = extractApiError(
          err,
          'Your examination was closed after leaving the examination page.'
        );

        if (err?.response?.status === 409) {
          const recovered = await recoverSubmittedResult(true);

          if (!recovered) {
            setAttempt((prev) =>
              prev ? { ...prev, status: 'CLOSED' } : prev
            );

            setClosedNotice(
              'Your examination is no longer active. It cannot be resumed.'
            );
          }
        } else {
          setAttempt((prev) =>
            prev ? { ...prev, status: 'CLOSED' } : prev
          );

          setClosedNotice(
            `${msg} Your attempt will be checked by the server and abandoned if it is still active. You cannot resume this attempt.`
          );
        }
      } finally {
        setExiting(false);
      }
    };

    const sendHeartbeat = async () => {
      if (
        cancelled ||
        abandonmentStarted ||
        document.visibilityState !== 'visible'
      ) {
        return;
      }

      try {
        await attemptService.sendHeartbeat(attemptId);
      } catch (err) {
        if (cancelled || abandonmentStarted) return;

        const status = err?.response?.status;

        if (status === 409 || status === 404) {
          cancelled = true;

          if (heartbeatInterval) {
            clearInterval(heartbeatInterval);
          }

          clearSavedAnswers();

          if (status === 409) {
            const recovered = await recoverSubmittedResult(true);

            if (recovered) return;
          }

          setAttempt((prev) =>
            prev ? { ...prev, status: 'CLOSED' } : prev
          );

          setClosedNotice(
            extractApiError(
              err,
              'This examination is no longer active.'
            )
          );

          return;
        }

        setActionError(
          extractApiError(
            err,
            'Unable to confirm your exam activity. Please check your connection.'
          )
        );
      }
    };

    const handleVisibilityChange = () => {
      if (document.visibilityState === 'hidden') {
        abandonBecausePageWasHidden();
      }
    };

    sendHeartbeat();

    heartbeatInterval = setInterval(sendHeartbeat, 15000);

    document.addEventListener(
      'visibilitychange',
      handleVisibilityChange
    );

    return () => {
      cancelled = true;

      if (heartbeatInterval) {
        clearInterval(heartbeatInterval);
      }

      document.removeEventListener(
        'visibilitychange',
        handleVisibilityChange
      );
    };
  }, [
    attemptId,
    isTimerActive,
    clearSavedAnswers,
    recoverSubmittedResult,
  ]);

  const { secondsLeft } = useCountdown({
    initialSeconds,
    active: isTimerActive,
    syncIntervalMs: 20000,
    onSync: handleSyncTime,
    onExpire: () => handleSubmitExam({ autoExpired: true }),
  });

  const handleSelectOption = async (questionId, option) => {
    if (!isTimerActive) return;

    setActionError('');

    setAnswers((prev) => {
      const next = { ...prev, [questionId]: option };

      try {
        sessionStorage.setItem(
          `examvault_answers_${attemptId}`,
          JSON.stringify(next)
        );
      } catch {
        // Ignore storage errors.
      }

      return next;
    });

    setSaveStates((prev) => ({
      ...prev,
      [questionId]: 'saving',
    }));

    try {
      await attemptService.submitAnswer({
        attemptId: Number(attemptId),
        questionId,
        selectedOption: option,
      });

      setSaveStates((prev) => ({
        ...prev,
        [questionId]: 'saved',
      }));
    } catch (err) {
      const msg = extractApiError(err, 'Unable to save answer.');

      setSaveStates((prev) => ({
        ...prev,
        [questionId]: 'error',
      }));

      if (
        err?.response?.status === 409 ||
        msg.toLowerCase().includes('expired') ||
        msg.toLowerCase().includes('not active') ||
        msg.toLowerCase().includes('abandoned')
      ) {
        if (err?.response?.status === 409) {
          const recovered = await recoverSubmittedResult(true);

          if (recovered) return;
        }

        setClosedNotice(msg);
      } else {
        setActionError(msg);
      }
    }
  };

  const currentQuestion = questions[currentIndex];

  const answeredCount = questions.filter(
    (q) => Boolean(answers[q.questionId])
  ).length;

  const unansweredCount = questions.length - answeredCount;

  const progressPercent =
    questions.length > 0
      ? Math.round(((currentIndex + 1) / questions.length) * 100)
      : 0;

  let hasCachedResult = false;

  try {
    hasCachedResult = Boolean(
      sessionStorage.getItem(`examvault_result_${attemptId}`)
    );
  } catch {
    hasCachedResult = false;
  }

  return (
    <div className="exam-workspace-shell">
      <header className="exam-workspace-topbar">
        <div className="exam-workspace-topbar-inner">
          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '14px',
              minWidth: 0,
            }}
          >
            <BrandLogo size="sm" />

            <div style={{ minWidth: 0 }}>
              <div
                style={{
                  fontSize: '15px',
                  fontWeight: 700,
                  color: 'var(--color-ink-900)',
                  whiteSpace: 'nowrap',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                }}
              >
                {exam?.examName ||
                  `Examination Attempt #${attemptId}`}
              </div>

              <div
                style={{
                  fontSize: '12px',
                  color: 'var(--color-ink-500)',
                }}
              >
                Attempt #{attemptId} • {user?.name}
              </div>
            </div>
          </div>

          <div
            style={{
              display: 'flex',
              alignItems: 'center',
              gap: '12px',
            }}
          >
            {isTimerActive ? (
              <ExamTimer secondsLeft={secondsLeft} />
            ) : null}

            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={() => setExitConfirmOpen(true)}
              disabled={exiting || submitting || !isTimerActive}
            >
              {exiting ? 'Exiting...' : 'Exit'}
            </button>
          </div>
        </div>

        {isTimerActive ? (
          <div className="exam-progress-track">
            <div
              className="exam-progress-fill"
              style={{ width: `${progressPercent}%` }}
            />
          </div>
        ) : null}
      </header>

      {loading ? (
        <div
          className="container"
          style={{ padding: '48px 16px' }}
        >
          <LoadingSpinner
            label="Preparing your examination workspace..."
            fullHeight
          />
        </div>
      ) : closedNotice ? (
        <div
          className="container"
          style={{ maxWidth: '620px', padding: '56px 16px' }}
        >
          <div
            className="card card-padded"
            style={{
              textAlign: 'center',
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              gap: '16px',
            }}
          >
            <div
              style={{
                width: 54,
                height: 54,
                borderRadius: 14,
                background: 'var(--color-amber-50)',
                color: 'var(--color-amber-600)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
              }}
            >
              <Clock size={26} />
            </div>

            <h1 style={{ fontSize: '22px', fontWeight: 800 }}>
              Examination Closed
            </h1>

            <p
              style={{
                fontSize: '15px',
                color: 'var(--color-ink-600)',
              }}
            >
              {closedNotice}
            </p>

            <div
              style={{
                display: 'flex',
                flexWrap: 'wrap',
                gap: '10px',
                justifyContent: 'center',
              }}
            >
              {hasCachedResult ? (
                <Link
                  to={`/student/attempts/${attemptId}/result`}
                  className="btn btn-primary"
                >
                  <CheckCircle2 size={16} />
                  View Exam Result
                </Link>
              ) : null}

              <Link
                to="/student/history"
                className="btn btn-secondary"
              >
                View Exam History
              </Link>

              <Link
                to="/student/dashboard"
                className="btn btn-ghost"
              >
                Back to Dashboard
              </Link>
            </div>
          </div>
        </div>
      ) : error ? (
        <div
          className="container"
          style={{ maxWidth: '680px', padding: '48px 16px' }}
        >
          <ErrorBanner message={error} onRetry={loadWorkspace} />

          <div style={{ marginTop: '16px' }}>
            <Link
              to="/student/dashboard"
              className="btn btn-secondary"
            >
              Back to Dashboard
            </Link>
          </div>
        </div>
      ) : questions.length === 0 ? (
        <div
          className="container"
          style={{ maxWidth: '640px', padding: '48px 16px' }}
        >
          <EmptyState
            icon={FileQuestion}
            title="No Questions Found"
            description="This examination does not have any questions yet. Please contact your administrator."
            action={
              <Link
                to="/student/exams"
                className="btn btn-secondary"
              >
                Back to Available Exams
              </Link>
            }
          />
        </div>
      ) : (
        <main className="exam-workspace-body animate-fade-up">
          <div>
            {actionError ? (
              <div style={{ marginBottom: '16px' }}>
                <ErrorBanner message={actionError} />
              </div>
            ) : null}

            <QuestionCard
              question={currentQuestion}
              index={currentIndex}
              total={questions.length}
              selectedOption={answers[currentQuestion.questionId]}
              saveState={saveStates[currentQuestion.questionId]}
              onSelectOption={handleSelectOption}
            />

            <div className="exam-nav-controls">
              <button
                type="button"
                className="btn btn-secondary"
                disabled={currentIndex === 0}
                onClick={() =>
                  setCurrentIndex((prev) =>
                    Math.max(0, prev - 1)
                  )
                }
              >
                <ArrowLeft size={16} />
                Previous
              </button>

              {currentIndex < questions.length - 1 ? (
                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={() =>
                    setCurrentIndex((prev) =>
                      Math.min(questions.length - 1, prev + 1)
                    )
                  }
                >
                  Next
                  <ArrowRight size={16} />
                </button>
              ) : (
                <button
                  type="button"
                  className="btn btn-teal"
                  onClick={() => setConfirmOpen(true)}
                  disabled={submitting}
                >
                  <Send size={16} />
                  Review &amp; Submit
                </button>
              )}
            </div>
          </div>

          <QuestionNavigator
            questions={questions}
            currentIndex={currentIndex}
            answers={answers}
            onJumpTo={setCurrentIndex}
            onRequestSubmit={() => setConfirmOpen(true)}
            submitting={submitting}
          />
        </main>
      )}

      <Modal
        isOpen={confirmOpen}
        onClose={() => !submitting && setConfirmOpen(false)}
        title="Confirm Examination Submission"
        footer={
          <>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setConfirmOpen(false)}
              disabled={submitting}
            >
              Continue Exam
            </button>

            <button
              type="button"
              className="btn btn-primary"
              onClick={() =>
                handleSubmitExam({ autoExpired: false })
              }
              disabled={submitting}
            >
              {submitting ? 'Submitting...' : 'Confirm & Submit'}
            </button>
          </>
        }
      >
        <div
          style={{
            display: 'flex',
            flexDirection: 'column',
            gap: '14px',
          }}
        >
          <p
            style={{
              fontSize: '14.5px',
              color: 'var(--color-ink-700)',
            }}
          >
            Are you sure you want to submit{' '}
            <strong>{exam?.examName}</strong>? Once submitted, your
            answers will be evaluated immediately and cannot be
            modified.
          </p>

          <div
            style={{
              display: 'grid',
              gridTemplateColumns: '1fr 1fr',
              gap: '10px',
              padding: '12px',
              borderRadius: 'var(--radius-md)',
              background: 'var(--color-surface-subtle)',
            }}
          >
            <div>
              <div
                style={{
                  fontSize: '12px',
                  color: 'var(--color-ink-500)',
                }}
              >
                Answered
              </div>

              <div
                style={{
                  fontSize: '20px',
                  fontWeight: 800,
                  color: 'var(--color-emerald-700)',
                }}
              >
                {answeredCount}
              </div>
            </div>

            <div>
              <div
                style={{
                  fontSize: '12px',
                  color: 'var(--color-ink-500)',
                }}
              >
                Unanswered
              </div>

              <div
                style={{
                  fontSize: '20px',
                  fontWeight: 800,
                  color:
                    unansweredCount > 0
                      ? 'var(--color-amber-700)'
                      : 'var(--color-ink-700)',
                }}
              >
                {unansweredCount}
              </div>
            </div>
          </div>

          {unansweredCount > 0 ? (
            <div className="alert alert-warning">
              <AlertTriangle
                size={17}
                style={{
                  flexShrink: 0,
                  marginTop: '2px',
                }}
              />

              <span>
                You still have <strong>{unansweredCount}</strong>{' '}
                unanswered{' '}
                {unansweredCount === 1
                  ? 'question'
                  : 'questions'}.
              </span>
            </div>
          ) : null}
        </div>
      </Modal>

      <Modal
        isOpen={exitConfirmOpen}
        onClose={() => !exiting && setExitConfirmOpen(false)}
        title="Exit Examination?"
        footer={
          <>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setExitConfirmOpen(false)}
              disabled={exiting}
            >
              Stay in Exam
            </button>

            <button
              type="button"
              className="btn btn-danger"
              onClick={handleConfirmExit}
              disabled={exiting}
            >
              {exiting ? 'Exiting...' : 'Exit & Abandon Attempt'}
            </button>
          </>
        }
      >
        <div className="alert alert-warning">
          <AlertTriangle
            size={18}
            style={{ flexShrink: 0, marginTop: '2px' }}
          />
          <span>
            If you exit now, your current attempt will be marked as{' '}
            <strong>ABANDONED</strong> and cannot be resumed. You can start a
            new attempt later from Available Exams.
          </span>
        </div>
      </Modal>
    </div>
  );
}
