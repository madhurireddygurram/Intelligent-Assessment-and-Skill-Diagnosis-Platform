
import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  ArrowRight,
  Award,
  BookOpen,
  CheckCircle2,
  Clock,
  FileText,
  History,
  PlayCircle,
  BarChart3,
  Target,
  TrendingUp,
  AlertCircle,
} from 'lucide-react';
import { StudentLayout } from '../../components/common/StudentLayout';
import { ErrorBanner, LoadingSpinner, EmptyState } from '../../components/common/Feedback';
import { StatCard, StatusBadge } from '../../components/common/StatCard';
import { useAuth } from '../../context/AuthContext';
import { examService } from '../../services/examService';
import { attemptService } from '../../services/attemptService';
import { studentAnalyticsService } from '../../services/studentAnalyticsService';
import { extractApiError } from '../../services/apiClient';
import { formatDateTime, formatDurationSeconds } from '../../hooks/useCountdown';
import './StudentPortal.css';

export function StudentDashboardPage() {
  const { user } = useAuth();

  const [exams, setExams] = useState([]);
  const [attempts, setAttempts] = useState([]);
  const [topicPerformance, setTopicPerformance] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [topicError, setTopicError] = useState('');

  const loadDashboard = useCallback(async () => {
    if (!user?.studentId) return;

    setLoading(true);
    setError('');
    setTopicError('');

    try {
      const [examList, attemptList] = await Promise.all([
        examService.getAllExams(),
        attemptService.getStudentAttempts(user.studentId),
      ]);

      setExams(Array.isArray(examList) ? examList : []);
      setAttempts(Array.isArray(attemptList) ? attemptList : []);

      // Load analytics separately so an analytics issue does not
      // prevent the existing dashboard from loading.
      try {
        const topicList =
          await studentAnalyticsService.getTopicPerformance();

        setTopicPerformance(
          Array.isArray(topicList) ? topicList : []
        );
      } catch (analyticsError) {
        setTopicPerformance([]);
        setTopicError(
          extractApiError(
            analyticsError,
            'Unable to load topic performance.'
          )
        );
      }
    } catch (err) {
      setError(
        extractApiError(err, 'Failed to load your student dashboard.')
      );
    } finally {
      setLoading(false);
    }
  }, [user?.studentId]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const examById = useMemo(() => {
    const map = new Map();
    exams.forEach((exam) => map.set(exam.examId, exam));
    return map;
  }, [exams]);

  const submittedCount = useMemo(
    () =>
      attempts.filter(
        (a) => String(a.status).toUpperCase() === 'SUBMITTED'
      ).length,
    [attempts]
  );

  const inProgressCount = useMemo(
    () =>
      attempts.filter(
        (a) => String(a.status).toUpperCase() === 'IN_PROGRESS'
      ).length,
    [attempts]
  );

  const strongTopics = useMemo(
    () =>
      topicPerformance.filter(
        (topic) => Number(topic.accuracy) >= 70
      ),
    [topicPerformance]
  );

  const improvementTopics = useMemo(
    () =>
      topicPerformance.filter(
        (topic) => Number(topic.accuracy) < 40
      ),
    [topicPerformance]
  );

  const getTopicLevel = (accuracy) => {
    if (accuracy >= 70) {
      return {
        label: 'Strong',
        color: '#059669',
        background: '#d1fae5',
      };
    }

    if (accuracy < 40) {
      return {
        label: 'Needs Improvement',
        color: '#dc2626',
        background: '#fee2e2',
      };
    }

    return {
      label: 'Developing',
      color: '#d97706',
      background: '#fef3c7',
    };
  };

  return (
    <StudentLayout
      title="Student Dashboard"
      subtitle="Overview of available examinations and your recent activity"
    >
      {/* Welcome Banner */}
      <section className="student-welcome-banner">
        <div>
          <span
            className="badge"
            style={{
              background: 'rgba(255,255,255,0.16)',
              color: '#ffffff',
              marginBottom: '10px',
            }}
          >
            Student ID #{user?.studentId}
          </span>

          <h2
            style={{
              color: '#ffffff',
              fontSize: '24px',
              fontWeight: 800,
              marginBottom: '6px',
            }}
          >
            Welcome back, {user?.name || 'Student'}!
          </h2>

          <p
            style={{
              color: '#e0e7ff',
              fontSize: '14.5px',
              maxWidth: '540px',
            }}
          >
            Browse published examinations, launch timed assessments,
            or review your attempt history.
          </p>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
          <Link
            to="/student/exams"
            className="btn"
            style={{ background: '#ffffff', color: '#3730a3' }}
          >
            <BookOpen size={16} />
            Browse Exams
          </Link>

          <Link
            to="/student/history"
            className="btn"
            style={{
              background: 'rgba(255,255,255,0.14)',
              color: '#ffffff',
              borderColor: 'rgba(255,255,255,0.28)',
            }}
          >
            <History size={16} />
            Exam History
          </Link>
        </div>
      </section>

      {error ? (
        <div style={{ marginBottom: '18px' }}>
          <ErrorBanner message={error} onRetry={loadDashboard} />
        </div>
      ) : null}

      {loading ? (
        <LoadingSpinner
          label="Loading your exams and attempt history..."
          fullHeight
        />
      ) : (
        <>
          {/* Summary KPIs */}
          <section className="stats-grid-4">
            <StatCard
              label="Available Exams"
              value={exams.length}
              icon={BookOpen}
              tone="primary"
              hint="Published assessments"
            />

            <StatCard
              label="Total Attempts"
              value={attempts.length}
              icon={FileText}
              tone="teal"
              hint="All recorded attempts"
            />

            <StatCard
              label="Submitted"
              value={submittedCount}
              icon={CheckCircle2}
              tone="emerald"
              hint="Completed assessments"
            />

            <StatCard
              label="In Progress"
              value={inProgressCount}
              icon={Clock}
              tone="amber"
              hint="Active timed sessions"
            />
          </section>

          {/* Topic-wise Performance Analytics */}
          <section style={{ marginBottom: '32px' }}>
            <div className="section-bar">
              <div>
                <h2
                  style={{
                    fontSize: '19px',
                    fontWeight: 700,
                    display: 'flex',
                    alignItems: 'center',
                    gap: '9px',
                  }}
                >
                  <BarChart3 size={21} color="#4f46e5" />
                  Topic-wise Performance
                </h2>

                <p
                  style={{
                    fontSize: '13.5px',
                    color: 'var(--color-ink-500)',
                  }}
                >
                  Understand your strengths and identify topics
                  that need more practice.
                </p>
              </div>
            </div>

            {topicError ? (
              <div style={{ marginBottom: '16px' }}>
                <ErrorBanner
                  message={topicError}
                  onRetry={loadDashboard}
                />
              </div>
            ) : null}

            {!topicError && topicPerformance.length === 0 ? (
              <EmptyState
                icon={Target}
                title="No Topic Analytics Yet"
                description="Submit an examination containing topic-tagged questions to see your topic-wise performance here."
              />
            ) : null}

            {topicPerformance.length > 0 ? (
              <>
                {/* Topic Summary */}
                <div
                  className="stats-grid-4"
                  style={{ marginBottom: '18px' }}
                >
                  <StatCard
                    label="Topics Evaluated"
                    value={topicPerformance.length}
                    icon={BookOpen}
                    tone="primary"
                    hint="Topics with submitted attempts"
                  />

                  <StatCard
                    label="Strong Topics"
                    value={strongTopics.length}
                    icon={TrendingUp}
                    tone="emerald"
                    hint="Accuracy of 70% or higher"
                  />

                  <StatCard
                    label="Needs Improvement"
                    value={improvementTopics.length}
                    icon={AlertCircle}
                    tone="amber"
                    hint="Accuracy below 40%"
                  />

                  <StatCard
                    label="Questions Evaluated"
                    value={topicPerformance.reduce(
                      (total, topic) =>
                        total + Number(topic.totalQuestions || 0),
                      0
                    )}
                    icon={Target}
                    tone="teal"
                    hint="Across submitted attempts"
                  />
                </div>

                {/* Individual Topic Performance */}
                <div className="card">
                  <div className="table-wrap">
                    <table className="data-table">
                      <thead>
                        <tr>
                          <th>Topic</th>
                          <th>Total</th>
                          <th>Correct</th>
                          <th>Incorrect</th>
                          <th>Unanswered</th>
                          <th>Accuracy</th>
                          <th>Performance</th>
                        </tr>
                      </thead>

                      <tbody>
                        {topicPerformance.map((topic, index) => {
                          const accuracy = Math.max(
                            0,
                            Math.min(100, Number(topic.accuracy) || 0)
                          );

                          const level = getTopicLevel(accuracy);

                          return (
                            <tr key={`${topic.topic}-${index}`}>
                              <td
                                style={{
                                  fontWeight: 700,
                                  color: 'var(--color-ink-900)',
                                }}
                              >
                                {topic.topic || 'Uncategorized'}
                              </td>

                              <td>{topic.totalQuestions}</td>
                              <td style={{ color: '#059669', fontWeight: 600 }}>
                                {topic.correctAnswers}
                              </td>
                              <td style={{ color: '#dc2626', fontWeight: 600 }}>
                                {topic.incorrectAnswers}
                              </td>
                              <td>{topic.unansweredQuestions}</td>

                              <td
                                style={{
                                  fontFamily: 'var(--font-mono)',
                                  fontWeight: 700,
                                }}
                              >
                                {accuracy.toFixed(2)}%
                              </td>

                              <td>
                                <span
                                  style={{
                                    display: 'inline-block',
                                    padding: '5px 9px',
                                    borderRadius: '20px',
                                    fontSize: '11px',
                                    fontWeight: 700,
                                    color: level.color,
                                    background: level.background,
                                    whiteSpace: 'nowrap',
                                  }}
                                >
                                  {level.label}
                                </span>
                              </td>
                            </tr>
                          );
                        })}
                      </tbody>
                    </table>
                  </div>

                  {/* Accuracy Progress Bars */}
                  <div
                    style={{
                      padding: '20px',
                      borderTop: '1px solid var(--color-border, #e5e7eb)',
                    }}
                  >
                    <h3
                      style={{
                        fontSize: '15px',
                        fontWeight: 700,
                        marginBottom: '16px',
                      }}
                    >
                      Topic Accuracy Overview
                    </h3>

                    <div
                      style={{
                        display: 'grid',
                        gap: '16px',
                      }}
                    >
                      {topicPerformance.map((topic, index) => {
                        const accuracy = Math.max(
                          0,
                          Math.min(100, Number(topic.accuracy) || 0)
                        );

                        const level = getTopicLevel(accuracy);

                        return (
                          <div key={`${topic.topic}-progress-${index}`}>
                            <div
                              style={{
                                display: 'flex',
                                justifyContent: 'space-between',
                                gap: '12px',
                                marginBottom: '7px',
                              }}
                            >
                              <span
                                style={{
                                  fontSize: '13px',
                                  fontWeight: 600,
                                }}
                              >
                                {topic.topic || 'Uncategorized'}
                              </span>

                              <span
                                style={{
                                  fontSize: '13px',
                                  fontWeight: 700,
                                  color: level.color,
                                }}
                              >
                                {accuracy.toFixed(2)}%
                              </span>
                            </div>

                            <div
                              style={{
                                height: '9px',
                                background: '#e5e7eb',
                                borderRadius: '20px',
                                overflow: 'hidden',
                              }}
                            >
                              <div
                                style={{
                                  width: `${accuracy}%`,
                                  height: '100%',
                                  background: level.color,
                                  borderRadius: '20px',
                                  transition: 'width 0.3s ease',
                                }}
                              />
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>

                <p
                  style={{
                    fontSize: '12px',
                    color: 'var(--color-ink-500)',
                    marginTop: '10px',
                  }}
                >
                  Performance guide: Strong = 70% or above;
                  Developing = 40%–69.99%; Needs Improvement = below 40%.
                  These are project-defined indicators.
                </p>
              </>
            ) : null}
          </section>

          {/* Available Examinations Preview */}
          <section style={{ marginBottom: '32px' }}>
            <div className="section-bar">
              <div>
                <h2 style={{ fontSize: '19px', fontWeight: 700 }}>
                  Available Examinations
                </h2>

                <p
                  style={{
                    fontSize: '13.5px',
                    color: 'var(--color-ink-500)',
                  }}
                >
                  Select an examination to review instructions and start
                  your attempt.
                </p>
              </div>

              <Link
                to="/student/exams"
                className="btn btn-secondary btn-sm"
              >
                View All Exams
                <ArrowRight size={15} />
              </Link>
            </div>

            {exams.length === 0 ? (
              <EmptyState
                icon={BookOpen}
                title="No Examinations Available"
                description="No examinations have been published by an administrator yet."
              />
            ) : (
              <div className="exams-card-grid">
                {exams.slice(0, 3).map((exam) => (
                  <article
                    key={exam.examId}
                    className="card exam-card card-hover"
                  >
                    <div>
                      <span
                        className="badge badge-primary"
                        style={{ marginBottom: '10px' }}
                      >
                        Exam #{exam.examId}
                      </span>

                      <h3
                        style={{
                          fontSize: '17px',
                          fontWeight: 700,
                          marginBottom: '6px',
                        }}
                      >
                        {exam.examName}
                      </h3>

                      <p
                        style={{
                          fontSize: '13.5px',
                          color: 'var(--color-ink-600)',
                        }}
                      >
                        {exam.description || 'Timed MCQ assessment.'}
                      </p>
                    </div>

                    <div className="exam-card-meta">
                      <span className="exam-card-meta-item">
                        <Clock size={15} color="#4f46e5" />
                        {exam.durationMinutes} mins
                      </span>

                      <span className="exam-card-meta-item">
                        <Award size={15} color="#0d9488" />
                        {exam.totalMarks} marks
                      </span>
                    </div>

                    <Link
                      to={`/student/exams/${exam.examId}/instructions`}
                      state={{ exam }}
                      className="btn btn-primary"
                      style={{ marginTop: 'auto' }}
                    >
                      <PlayCircle size={16} />
                      Start Exam
                    </Link>
                  </article>
                ))}
              </div>
            )}
          </section>

          {/* Recent Attempts */}
          <section>
            <div className="section-bar">
              <div>
                <h2 style={{ fontSize: '19px', fontWeight: 700 }}>
                  Recent Exam Attempts
                </h2>

                <p
                  style={{
                    fontSize: '13.5px',
                    color: 'var(--color-ink-500)',
                  }}
                >
                  Your latest attempts recorded by the backend.
                </p>
              </div>

              <Link
                to="/student/history"
                className="btn btn-secondary btn-sm"
              >
                Full History
                <ArrowRight size={15} />
              </Link>
            </div>

            {attempts.length === 0 ? (
              <EmptyState
                icon={History}
                title="No Attempts Yet"
                description="Once you start an examination, your attempts will appear here."
              />
            ) : (
              <div className="card">
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Attempt</th>
                        <th>Examination</th>
                        <th>Started At</th>
                        <th>Status</th>
                        <th>Remaining</th>
                        <th>Action</th>
                      </tr>
                    </thead>

                    <tbody>
                      {attempts.slice(0, 5).map((attempt) => {
                        const exam = examById.get(attempt.examId);

                        const isInProgress =
                          String(attempt.status).toUpperCase() ===
                            'IN_PROGRESS' &&
                          Number(attempt.remainingSeconds) > 0;

                        return (
                          <tr key={attempt.attemptId}>
                            <td
                              style={{
                                fontFamily: 'var(--font-mono)',
                                fontWeight: 600,
                              }}
                            >
                              #{attempt.attemptId}
                            </td>

                            <td
                              style={{
                                fontWeight: 600,
                                color: 'var(--color-ink-900)',
                              }}
                            >
                              {exam
                                ? exam.examName
                                : `Exam #${attempt.examId}`}
                            </td>

                            <td>{formatDateTime(attempt.startedAt)}</td>

                            <td>
                              <StatusBadge status={attempt.status} />
                            </td>

                            <td
                              style={{
                                fontFamily: 'var(--font-mono)',
                              }}
                            >
                              {isInProgress
                                ? formatDurationSeconds(
                                    attempt.remainingSeconds
                                  )
                                : '—'}
                            </td>

                            <td>
                              {isInProgress ? (
                                <Link
                                  to={`/student/attempts/${attempt.attemptId}`}
                                  className="btn btn-sm btn-primary"
                                >
                                  Resume
                                </Link>
                              ) : (
                                <Link
                                  to="/student/history"
                                  className="btn btn-sm btn-ghost"
                                >
                                  Details
                                </Link>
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
          </section>
        </>
      )}
    </StudentLayout>
  );
}
