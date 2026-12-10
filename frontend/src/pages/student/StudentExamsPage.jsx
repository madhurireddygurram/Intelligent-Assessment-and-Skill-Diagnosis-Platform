import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Award, BookOpen, Clock, PlayCircle, Search } from 'lucide-react';
import { StudentLayout } from '../../components/common/StudentLayout';
import { EmptyState, ErrorBanner, LoadingSpinner } from '../../components/common/Feedback';
import { examService } from '../../services/examService';
import { extractApiError } from '../../services/apiClient';
import './StudentPortal.css';

export function StudentExamsPage() {
  const [exams, setExams] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadExams = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const list = await examService.getAllExams();
      setExams(Array.isArray(list) ? list : []);
    } catch (err) {
      setError(extractApiError(err, 'Failed to load available examinations.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadExams();
  }, [loadExams]);

  const filteredExams = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return exams;
    return exams.filter(
      (exam) =>
        exam.examName?.toLowerCase().includes(q) ||
        exam.description?.toLowerCase().includes(q)
    );
  }, [exams, search]);

  return (
    <StudentLayout
      title="Available Examinations"
      subtitle="Choose an assessment to view instructions and begin"
    >
      <div className="section-bar" style={{ marginBottom: '22px' }}>
        <div className="search-box">
          <Search size={16} className="search-box-icon" />
          <input
            type="search"
            className="form-control"
            placeholder="Search examinations by title or topic..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            aria-label="Search examinations"
          />
        </div>
        <span style={{ fontSize: '13.5px', color: 'var(--color-ink-500)', fontWeight: 500 }}>
          Showing {filteredExams.length} of {exams.length} examinations
        </span>
      </div>

      <ErrorBanner message={error} onRetry={loadExams} />

      {loading ? (
        <LoadingSpinner label="Fetching available examinations..." fullHeight />
      ) : filteredExams.length === 0 ? (
        <EmptyState
          icon={BookOpen}
          title={exams.length === 0 ? 'No Examinations Available' : 'No Matching Examinations'}
          description={
            exams.length === 0
              ? 'There are currently no examinations published in the system.'
              : 'Try adjusting your search query.'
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
        <div className="exams-card-grid">
          {filteredExams.map((exam) => (
            <article key={exam.examId} className="card exam-card card-hover">
              <div>
                <div
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    marginBottom: '10px',
                  }}
                >
                  <span className="badge badge-primary">Exam #{exam.examId}</span>
                  <span className="badge badge-neutral">{exam.durationMinutes} min</span>
                </div>
                <h2 style={{ fontSize: '18px', fontWeight: 700, marginBottom: '8px' }}>
                  {exam.examName}
                </h2>
                <p style={{ fontSize: '14px', color: 'var(--color-ink-600)', lineHeight: 1.55 }}>
                  {exam.description || 'No additional description provided.'}
                </p>
              </div>

              <div className="exam-card-meta">
                <span className="exam-card-meta-item">
                  <Clock size={15} color="#4f46e5" />
                  Duration: {exam.durationMinutes} mins
                </span>
                <span className="exam-card-meta-item">
                  <Award size={15} color="#0d9488" />
                  Total Marks: {exam.totalMarks}
                </span>
              </div>

              <Link
                to={`/student/exams/${exam.examId}/instructions`}
                state={{ exam }}
                className="btn btn-primary"
                style={{ marginTop: 'auto' }}
              >
                <PlayCircle size={17} />
                Start Exam
              </Link>
            </article>
          ))}
        </div>
      )}
    </StudentLayout>
  );
}

