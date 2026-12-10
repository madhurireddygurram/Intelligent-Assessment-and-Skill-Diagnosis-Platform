import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  ArrowRight,
  BarChart3,
  BookOpenCheck,
  CheckCircle2,
  Clock,
  ListChecks,
  Users,
} from 'lucide-react';
import { AdminLayout } from '../../components/common/AdminLayout';
import { ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { StatCard } from '../../components/common/StatCard';
import { ExamPerformanceBarChart } from '../../components/charts/ReportCharts';
import { useAuth } from '../../context/AuthContext';
import { adminService } from '../../services/adminService';
import { extractApiError } from '../../services/apiClient';
import './AdminPortal.css';

export function AdminDashboardPage() {
  const { user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [performance, setPerformance] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [summaryData, perfData] = await Promise.all([
        adminService.getDashboardSummary(),
        adminService.getExamPerformance(),
      ]);
      setSummary(summaryData);
      setPerformance(Array.isArray(perfData) ? perfData : []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load administrator dashboard summary.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const submissionRatio = useMemo(() => {
    if (!summary || !summary.totalAttempts) return 0;
    return Math.round((summary.submittedAttempts / summary.totalAttempts) * 100);
  }, [summary]);

  return (
    <AdminLayout
      title="Administrator Dashboard"
      subtitle="Platform-wide metrics and examination operations"
    >
      <section className="admin-hero-banner">
        <div>
          <span
            className="badge"
            style={{
              background: 'rgba(255,255,255,0.18)',
              color: '#ffffff',
              marginBottom: '10px',
            }}
          >
            Admin ID #{user?.adminId}
          </span>
          <h2 style={{ color: '#ffffff', fontSize: '24px', fontWeight: 800, marginBottom: '6px' }}>
            Welcome, {user?.name || 'Administrator'}
          </h2>
          <p style={{ color: '#ccfbf1', fontSize: '14.5px', maxWidth: '560px' }}>
            Create examinations, author MCQ questions, review registered students, and monitor
            evaluation reports across the platform.
          </p>
        </div>

        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
          <Link
            to="/admin/exams"
            className="btn"
            style={{ background: '#ffffff', color: '#115e59' }}
          >
            <BookOpenCheck size={16} />
            Manage Exams
          </Link>
          <Link
            to="/admin/reports"
            className="btn"
            style={{
              background: 'rgba(255,255,255,0.15)',
              color: '#ffffff',
              borderColor: 'rgba(255,255,255,0.3)',
            }}
          >
            <BarChart3 size={16} />
            View Reports
          </Link>
        </div>
      </section>

      <ErrorBanner message={error} onRetry={loadDashboard} />

      {loading ? (
        <LoadingSpinner label="Loading platform summary..." fullHeight />
      ) : summary ? (
        <>
          <section className="admin-stats-grid-5">
            <StatCard
              label="Total Students"
              value={summary.totalStudents}
              icon={Users}
              tone="primary"
              hint="Registered accounts"
            />
            <StatCard
              label="Total Exams"
              value={summary.totalExams}
              icon={BookOpenCheck}
              tone="teal"
              hint="Published exams"
            />
            <StatCard
              label="Total Attempts"
              value={summary.totalAttempts}
              icon={Activity}
              tone="primary"
              hint="All student attempts"
            />
            <StatCard
              label="Submitted Attempts"
              value={summary.submittedAttempts}
              icon={CheckCircle2}
              tone="emerald"
              hint={`${submissionRatio}% completion rate`}
            />
            <StatCard
              label="In-Progress"
              value={summary.inProgressAttempts}
              icon={Clock}
              tone="amber"
              hint="Currently active"
            />
          </section>

          <section className="admin-two-col">
            <div className="card card-padded">
              <div
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  marginBottom: '18px',
                  gap: '12px',
                }}
              >
                <div>
                  <h2 style={{ fontSize: '18px', fontWeight: 700 }}>Exam Performance Snapshot</h2>
                  <p style={{ fontSize: '13px', color: 'var(--color-ink-500)' }}>
                    Average and highest scores across published examinations
                  </p>
                </div>
                <Link to="/admin/reports" className="btn btn-secondary btn-sm">
                  Full Reports
                  <ArrowRight size={14} />
                </Link>
              </div>
              <ExamPerformanceBarChart items={performance.slice(0, 5)} />
            </div>

            <div className="card card-padded" style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <h2 style={{ fontSize: '18px', fontWeight: 700, marginBottom: '4px' }}>
                Quick Management
              </h2>
              {[
                {
                  to: '/admin/exams',
                  icon: BookOpenCheck,
                  title: 'Examinations',
                  desc: 'View published exams or create a new examination.',
                },
                {
                  to: '/admin/questions',
                  icon: ListChecks,
                  title: 'Question Bank',
                  desc: 'Inspect questions by exam and add new MCQs.',
                },
                {
                  to: '/admin/students',
                  icon: Users,
                  title: 'Student Directory',
                  desc: 'Browse all registered students and account IDs.',
                },
                {
                  to: '/admin/reports',
                  icon: BarChart3,
                  title: 'Results & Analytics',
                  desc: 'Inspect all student scores, pass/fail ratios, and averages.',
                },
              ].map((item) => {
                const Icon = item.icon;
                return (
                  <Link
                    key={item.to}
                    to={item.to}
                    className="card card-hover"
                    style={{
                      padding: '14px 16px',
                      display: 'flex',
                      alignItems: 'center',
                      gap: '14px',
                      boxShadow: 'none',
                    }}
                  >
                    <div
                      style={{
                        width: 40,
                        height: 40,
                        borderRadius: 10,
                        background: 'var(--color-teal-50)',
                        color: 'var(--color-teal-600)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        flexShrink: 0,
                      }}
                    >
                      <Icon size={19} />
                    </div>
                    <div style={{ flex: 1 }}>
                      <div style={{ fontSize: '14.5px', fontWeight: 700, color: 'var(--color-ink-900)' }}>
                        {item.title}
                      </div>
                      <div style={{ fontSize: '12.5px', color: 'var(--color-ink-500)' }}>{item.desc}</div>
                    </div>
                    <ArrowRight size={16} color="#94a3b8" />
                  </Link>
                );
              })}
            </div>
          </section>
        </>
      ) : null}
    </AdminLayout>
  );
}

