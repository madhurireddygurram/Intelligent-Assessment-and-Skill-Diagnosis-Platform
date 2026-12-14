
import { useCallback, useEffect, useMemo, useState } from 'react';
import {
  Award,
  BarChart3,
  CheckCircle2,
  FileSpreadsheet,
  Search,
  TrendingUp,
  BookOpenCheck,
} from 'lucide-react';
import { AdminLayout } from '../../components/common/AdminLayout';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { StatCard, StatusBadge } from '../../components/common/StatCard';
import {
  ExamPerformanceBarChart,
  PassFailDonutChart,
} from '../../components/charts/ReportCharts';
import { adminService } from '../../services/adminService';
import { extractApiError } from '../../services/apiClient';
import './AdminPortal.css';

export function AdminReportsPage() {
  const [results, setResults] = useState([]);
  const [performance, setPerformance] = useState([]);
  const [topicPerformance, setTopicPerformance] = useState([]);
  const [search, setSearch] = useState('');
  const [resultFilter, setResultFilter] = useState('ALL');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadReports = useCallback(async () => {
    setLoading(true);
    setError('');

    try {
      const [resultsList, perfList, topicList] = await Promise.all([
        adminService.getAllResults(),
        adminService.getExamPerformance(),
        adminService.getTopicPerformance(),
      ]);

      setResults(Array.isArray(resultsList) ? resultsList : []);
      setPerformance(Array.isArray(perfList) ? perfList : []);
      setTopicPerformance(Array.isArray(topicList) ? topicList : []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load examination reports.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadReports();
  }, [loadReports]);

  const totals = useMemo(() => {
    const passed = performance.reduce((s, p) => s + (Number(p.passedStudents) || 0), 0);
    const failed = performance.reduce((s, p) => s + (Number(p.failedStudents) || 0), 0);
    const submittedCount = passed + failed;
    const passRate = submittedCount > 0 ? ((passed / submittedCount) * 100).toFixed(1) : '0.0';

    const highestOverall = performance.reduce(
      (max, p) => Math.max(max, Number(p.highestScore) || 0),
      0
    );

    const examsWithAttempts = performance.filter((p) => Number(p.totalAttempts) > 0);

    const avgScoreAcrossExams =
      examsWithAttempts.length > 0
        ? (
            examsWithAttempts.reduce((s, p) => s + (Number(p.averageScore) || 0), 0) /
            examsWithAttempts.length
          ).toFixed(2)
        : '0.00';

    return {
      passed,
      failed,
      submittedCount,
      passRate,
      highestOverall,
      avgScoreAcrossExams,
    };
  }, [performance]);

  const filteredResults = useMemo(() => {
    const q = search.trim().toLowerCase();

    return results.filter((row) => {
      const matchesFilter =
        resultFilter === 'ALL' || String(row.result).toUpperCase() === resultFilter;

      if (!matchesFilter) return false;
      if (!q) return true;

      return (
        row.studentName?.toLowerCase().includes(q) ||
        row.studentEmail?.toLowerCase().includes(q) ||
        row.examName?.toLowerCase().includes(q) ||
        String(row.attemptId).includes(q)
      );
    });
  }, [results, resultFilter, search]);

  return (
    <AdminLayout
      title="Reports & Analytics"
      subtitle="Student examination results and exam-wise performance metrics"
    >
      <ErrorBanner message={error} onRetry={loadReports} />

      {loading ? (
        <LoadingSpinner label="Generating reports and analytics..." fullHeight />
      ) : (
        <>
          {/* Summary Cards */}
          <section className="admin-stats-grid-4">
            <StatCard
              label="Total Recorded Attempts"
              value={results.length}
              icon={FileSpreadsheet}
              tone="primary"
              hint={`${totals.submittedCount} submitted`}
            />

            <StatCard
              label="Overall Pass Rate"
              value={`${totals.passRate}%`}
              icon={CheckCircle2}
              tone="emerald"
              hint={`${totals.passed} passed / ${totals.failed} failed`}
            />

            <StatCard
              label="Mean Exam Avg Score"
              value={totals.avgScoreAcrossExams}
              icon={TrendingUp}
              tone="teal"
              hint="Across attempted exams"
            />

            <StatCard
              label="Highest Score Recorded"
              value={totals.highestOverall}
              icon={Award}
              tone="amber"
              hint="Top single attempt score"
            />
          </section>

          {/* Visual Charts */}
          <section className="charts-grid">
            <div className="card card-padded">
              <div style={{ marginBottom: '16px' }}>
                <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
                  Exam-Wise Average &amp; Highest Scores
                </h2>

                <p style={{ fontSize: '13px', color: 'var(--color-ink-500)' }}>
                  Compared against each examination&apos;s maximum marks
                </p>
              </div>

              <ExamPerformanceBarChart items={performance} />
            </div>

            <div className="card card-padded">
              <div style={{ marginBottom: '16px' }}>
                <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
                  Pass / Fail Distribution
                </h2>

                <p style={{ fontSize: '13px', color: 'var(--color-ink-500)' }}>
                  Submitted attempts evaluated at 40% threshold
                </p>
              </div>

              <PassFailDonutChart passed={totals.passed} failed={totals.failed} />
            </div>
          </section>

          {/* Topic-wise Performance */}
          <section style={{ marginBottom: '28px' }}>
            <div style={{ marginBottom: '14px' }}>
              <h2
                style={{
                  fontSize: '18px',
                  fontWeight: 700,
                  display: 'flex',
                  alignItems: 'center',
                  gap: '9px',
                }}
              >
                <BookOpenCheck size={21} />
                Topic-wise Performance
              </h2>

              <p style={{ fontSize: '13px', color: 'var(--color-ink-500)' }}>
                Aggregated student accuracy and question-level performance across submitted attempts
              </p>
            </div>

            {topicPerformance.length === 0 ? (
              <EmptyState
                icon={BookOpenCheck}
                title="No Topic Performance Data"
                description="Topic analytics will appear after students submit examinations containing topic-tagged questions."
              />
            ) : (
              <div className="card">
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Topic</th>
                        <th>Total Questions</th>
                        <th>Answered</th>
                        <th>Correct</th>
                        <th>Incorrect</th>
                        <th>Unanswered</th>
                        <th>Accuracy</th>
                      </tr>
                    </thead>

                    <tbody>
                      {topicPerformance.map((item) => {
                        const accuracy = Number(item.accuracy) || 0;

                        return (
                          <tr key={item.topic}>
                            <td
                              style={{
                                fontWeight: 700,
                                color: 'var(--color-ink-900)',
                              }}
                            >
                              {item.topic}
                            </td>

                            <td>{item.totalQuestions}</td>

                            <td>{item.answeredQuestions}</td>

                            <td>
                              <span className="badge badge-success">
                                {item.correctAnswers}
                              </span>
                            </td>

                            <td>
                              <span className="badge badge-danger">
                                {item.incorrectAnswers}
                              </span>
                            </td>

                            <td>{item.unansweredQuestions}</td>

                            <td style={{ minWidth: '130px' }}>
                              <div
                                style={{
                                  display: 'flex',
                                  alignItems: 'center',
                                  gap: '9px',
                                }}
                              >
                                <div
                                  style={{
                                    flex: 1,
                                    height: '7px',
                                    background: 'var(--color-surface-200)',
                                    borderRadius: '10px',
                                    overflow: 'hidden',
                                  }}
                                >
                                  <div
                                    style={{
                                      width: `${Math.min(100, Math.max(0, accuracy))}%`,
                                      height: '100%',
                                      background:
                                        accuracy >= 70
                                          ? 'var(--color-success-500, #16a34a)'
                                          : accuracy >= 40
                                            ? 'var(--color-warning-500, #d97706)'
                                            : 'var(--color-danger-500, #dc2626)',
                                      borderRadius: '10px',
                                    }}
                                  />
                                </div>

                                <span
                                  style={{
                                    fontFamily: 'var(--font-mono)',
                                    fontWeight: 700,
                                    whiteSpace: 'nowrap',
                                  }}
                                >
                                  {accuracy.toFixed(2)}%
                                </span>
                              </div>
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

          {/* Exam Performance Summary Table */}
          <section style={{ marginBottom: '28px' }}>
            <div style={{ marginBottom: '14px' }}>
              <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
                Exam-Wise Performance Summary
              </h2>

              <p style={{ fontSize: '13px', color: 'var(--color-ink-500)' }}>
                Aggregated scores, attempts, and pass/fail counts across each examination
              </p>
            </div>

            {performance.length === 0 ? (
              <EmptyState
                icon={BarChart3}
                title="No Examination Performance Data"
                description="Create examinations and collect student submissions to see performance summaries."
              />
            ) : (
              <div className="card">
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Exam ID</th>
                        <th>Examination</th>
                        <th>Total Marks</th>
                        <th>Submitted</th>
                        <th>Average Score</th>
                        <th>Highest Score</th>
                        <th>Passed</th>
                        <th>Failed</th>
                        <th>Pass Rate</th>
                      </tr>
                    </thead>

                    <tbody>
                      {performance.map((item) => {
                        const passRate =
                          item.totalAttempts > 0
                            ? `${Math.round(
                                (item.passedStudents / item.totalAttempts) * 100
                              )}%`
                            : '—';

                        return (
                          <tr key={item.examId}>
                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                              #{item.examId}
                            </td>

                            <td style={{ fontWeight: 700, color: 'var(--color-ink-900)' }}>
                              {item.examName}
                            </td>

                            <td>{item.totalMarks}</td>
                            <td>{item.totalAttempts}</td>

                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                              {Number(item.averageScore).toFixed(2)}
                            </td>

                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                              {item.highestScore}
                            </td>

                            <td>
                              <span className="badge badge-success">
                                {item.passedStudents}
                              </span>
                            </td>

                            <td>
                              <span className="badge badge-danger">
                                {item.failedStudents}
                              </span>
                            </td>

                            <td style={{ fontWeight: 600 }}>{passRate}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </section>

          {/* Student Results Table */}
          <section>
            <div
              style={{
                display: 'flex',
                flexWrap: 'wrap',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: '14px',
                marginBottom: '14px',
              }}
            >
              <div>
                <h2 style={{ fontSize: '18px', fontWeight: 700 }}>
                  All Student Results
                </h2>

                <p style={{ fontSize: '13px', color: 'var(--color-ink-500)' }}>
                  Individual student attempt scores and pass/fail outcomes
                </p>
              </div>

              <div
                style={{
                  display: 'flex',
                  flexWrap: 'wrap',
                  gap: '10px',
                  alignItems: 'center',
                }}
              >
                <div style={{ position: 'relative', minWidth: '240px' }}>
                  <Search
                    size={15}
                    style={{
                      position: 'absolute',
                      left: 11,
                      top: '50%',
                      transform: 'translateY(-50%)',
                      color: 'var(--color-ink-400)',
                      pointerEvents: 'none',
                    }}
                  />

                  <input
                    type="search"
                    className="form-control"
                    style={{ paddingLeft: '34px' }}
                    placeholder="Filter student or exam..."
                    value={search}
                    onChange={(e) => setSearch(e.target.value)}
                    aria-label="Filter results"
                  />
                </div>

                <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                  {['ALL', 'PASS', 'FAIL', 'IN_PROGRESS'].map((key) => (
                    <button
                      key={key}
                      type="button"
                      className={`btn btn-sm ${
                        resultFilter === key ? 'btn-teal' : 'btn-secondary'
                      }`}
                      onClick={() => setResultFilter(key)}
                    >
                      {key === 'IN_PROGRESS' ? 'In Progress' : key}
                    </button>
                  ))}
                </div>
              </div>
            </div>

            {filteredResults.length === 0 ? (
              <EmptyState
                icon={FileSpreadsheet}
                title="No Results Found"
                description={
                  results.length === 0
                    ? 'No student examination attempts have been recorded yet.'
                    : 'No records match your current search or filter.'
                }
              />
            ) : (
              <div className="card">
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Attempt</th>
                        <th>Student</th>
                        <th>Examination</th>
                        <th>Score</th>
                        <th>Percentage</th>
                        <th>Attempt Status</th>
                        <th>Result</th>
                      </tr>
                    </thead>

                    <tbody>
                      {filteredResults.map((row) => {
                        const isSubmitted =
                          String(row.status).toUpperCase() === 'SUBMITTED';

                        return (
                          <tr key={row.attemptId}>
                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                              #{row.attemptId}
                            </td>

                            <td>
                              <div style={{ fontWeight: 600, color: 'var(--color-ink-900)' }}>
                                {row.studentName}{' '}
                                <span
                                  style={{
                                    fontSize: '12px',
                                    color: 'var(--color-ink-400)',
                                  }}
                                >
                                  (#{row.studentId})
                                </span>
                              </div>

                              <div
                                style={{
                                  fontSize: '12.5px',
                                  color: 'var(--color-ink-500)',
                                }}
                              >
                                {row.studentEmail}
                              </div>
                            </td>

                            <td style={{ fontWeight: 600 }}>{row.examName}</td>

                            <td style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>
                              {isSubmitted ? `${row.score} / ${row.totalMarks}` : '—'}
                            </td>

                            <td style={{ fontFamily: 'var(--font-mono)' }}>
                              {row.percentage != null
                                ? `${Number(row.percentage).toFixed(1)}%`
                                : '—'}
                            </td>

                            <td>
                              <StatusBadge status={row.status} />
                            </td>

                            <td>
                              <StatusBadge status={row.result} />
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
    </AdminLayout>
  );
}
